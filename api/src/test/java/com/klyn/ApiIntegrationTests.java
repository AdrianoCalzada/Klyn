package com.klyn;

import static org.assertj.core.api.Assertions.assertThat;

import com.klyn.shared.SaoPaulo;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiIntegrationTests {
  @Autowired
  TestRestTemplate rest;
  @Autowired
  JdbcTemplate jdbc;

  @BeforeEach
  void clean() {
    jdbc.execute("delete from transactions");
    jdbc.execute("delete from accounts");
    jdbc.execute("delete from household_members");
    jdbc.execute("delete from households");
    jdbc.execute("delete from users");
  }

  @Test
  void fullFlow_createsAccountExpenseAndDashboardTotals() {
    TestRestTemplate authed = login();

    ResponseEntity<Map<String, Object>> account = authed.exchange("/api/accounts", HttpMethod.POST,
        json(Map.of("name", "Conta principal", "type", "CHECKING", "openingBalance", "1000.00")),
        new ParameterizedTypeReference<>() {});
    assertThat(account.getStatusCode().is2xxSuccessful()).isTrue();
    assertThat(account.getBody().get("openingBalance")).isEqualTo("1000.0000");
    String accountId = (String) account.getBody().get("id");

    ResponseEntity<List<Map<String, Object>>> categories = authed.exchange("/api/categories", HttpMethod.GET, null,
        new ParameterizedTypeReference<>() {});
    assertThat(categories.getBody()).isNotEmpty();
    String food = categories.getBody().stream().filter(c -> "Alimentação".equals(c.get("name"))).findFirst().orElseThrow().get("id").toString();

    ResponseEntity<Map<String, Object>> tx = authed.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "89.90", "occurredOn", "2026-05-10",
            "description", "Mercado", "merchant", "Mercado Central", "accountId", accountId, "categoryId", food)),
        new ParameterizedTypeReference<>() {});
    assertThat(tx.getStatusCode().is2xxSuccessful()).isTrue();
    assertThat(tx.getBody().get("amount")).isEqualTo("89.9000");
    assertThat(tx.getBody().get("categoryName")).isEqualTo("Alimentação");

    ResponseEntity<Map<String, Object>> dashboard = authed.exchange("/api/dashboard?month=2026-05", HttpMethod.GET, null,
        new ParameterizedTypeReference<>() {});
    assertThat(dashboard.getStatusCode().is2xxSuccessful()).isTrue();
    Map<String, Object> body = dashboard.getBody();
    assertThat(body.get("month")).isEqualTo("2026-05");
    assertThat(body.get("incomeTotal")).isEqualTo("0.0000");
    assertThat(body.get("expenseTotal")).isEqualTo("89.9000");
    assertThat(body.get("netBalance")).isEqualTo("-89.9000");
    List<Map<String, Object>> breakdown = (List<Map<String, Object>>) body.get("categoryBreakdown");
    assertThat(breakdown).extracting(m -> m.get("category")).containsExactly("Alimentação");
    List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("transactions");
    assertThat(items).hasSize(1);
    assertThat(items.get(0).get("description")).isEqualTo("Mercado");
    assertThat(items.get(0).get("accountId")).isEqualTo(accountId);
    assertThat(items.get(0).get("accountName")).isEqualTo("Conta principal");
  }

  @Test
  void dashboard_usesSaoPauloMonthBoundariesAndShowsSemCategoria() {
    TestRestTemplate authed = login();

    // 2026-05-01T02:00:00Z is 2026-04-30 23:00 in America/Sao_Paulo (UTC-3), so it belongs to April.
    String saoPauloDate = SaoPaulo.localDateOf(Instant.parse("2026-05-01T02:00:00Z")).toString();
    assertThat(saoPauloDate).isEqualTo("2026-04-30");
    authed.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "10.00", "occurredOn", saoPauloDate, "description", "Limite abril")),
        new ParameterizedTypeReference<Map<String, Object>>() {});
    authed.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "20.00", "occurredOn", "2026-05-01", "description", "Começo maio")),
        new ParameterizedTypeReference<Map<String, Object>>() {});
    authed.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "INCOME", "amount", "500.00", "occurredOn", "2026-05-15", "description", "Salário")),
        new ParameterizedTypeReference<Map<String, Object>>() {});

    Map<String, Object> may = authed.exchange("/api/dashboard?month=2026-05", HttpMethod.GET, null,
        new ParameterizedTypeReference<Map<String, Object>>() {}).getBody();
    assertThat(may.get("expenseTotal")).isEqualTo("20.0000");
    assertThat(may.get("incomeTotal")).isEqualTo("500.0000");
    assertThat(may.get("netBalance")).isEqualTo("480.0000");
    List<Map<String, Object>> breakdown = (List<Map<String, Object>>) may.get("categoryBreakdown");
    assertThat(breakdown).extracting(m -> m.get("category")).containsOnly("Sem categoria");

    Map<String, Object> april = authed.exchange("/api/dashboard?month=2026-04", HttpMethod.GET, null,
        new ParameterizedTypeReference<Map<String, Object>>() {}).getBody();
    assertThat(april.get("expenseTotal")).isEqualTo("10.0000");
  }

  @Test
  void dashboard_rejectsInvalidMonthAndRequiresAuthentication() {
    TestRestTemplate authed = login();
    ResponseEntity<Map<String, Object>> badMonth = authed.exchange("/api/dashboard?month=2026-13", HttpMethod.GET, null,
        new ParameterizedTypeReference<>() {});
    assertThat(badMonth.getStatusCode().value()).isEqualTo(400);
    assertThat(badMonth.getBody().get("code")).isEqualTo("INVALID_MONTH");

    ResponseEntity<String> unauthenticated = rest.getForEntity("/api/dashboard?month=2026-05", String.class);
    assertThat(unauthenticated.getStatusCode().value()).isIn(401, 403);
  }

  @Test
  void dashboard_emptyMonthReturnsZeros() {
    TestRestTemplate authed = login();
    Map<String, Object> body = authed.exchange("/api/dashboard?month=2030-01", HttpMethod.GET, null,
        new ParameterizedTypeReference<Map<String, Object>>() {}).getBody();
    assertThat(body.get("incomeTotal")).isEqualTo("0.0000");
    assertThat(body.get("expenseTotal")).isEqualTo("0.0000");
    assertThat(body.get("netBalance")).isEqualTo("0.0000");
    assertThat((List<?>) body.get("transactions")).isEmpty();
  }

  @Test
  void clientSuppliedHouseholdOrUserIdsAreIgnored() {
    TestRestTemplate userA = loginAs("owner@klyn.local", "Owner");
    TestRestTemplate userB = loginAs("other@klyn.local", "Other");
    Map<String, Object> sessionA = userA.exchange("/api/me", HttpMethod.GET, null,
        new ParameterizedTypeReference<Map<String, Object>>() {}).getBody();

    ResponseEntity<Map<String, Object>> account = userB.exchange("/api/accounts", HttpMethod.POST,
        json(Map.of("name", "Conta B", "type", "CHECKING", "openingBalance", "10.00",
            "householdId", sessionA.get("householdId"), "userId", sessionA.get("id"))),
        new ParameterizedTypeReference<Map<String, Object>>() {});
    assertThat(account.getStatusCode().is2xxSuccessful()).isTrue();

    List<Map<String, Object>> accountsA = userA.exchange("/api/accounts", HttpMethod.GET, null,
        new ParameterizedTypeReference<List<Map<String, Object>>>() {}).getBody();
    List<Map<String, Object>> accountsB = userB.exchange("/api/accounts", HttpMethod.GET, null,
        new ParameterizedTypeReference<List<Map<String, Object>>>() {}).getBody();
    assertThat(accountsA).isEmpty();
    assertThat(accountsB).hasSize(1);
    assertThat(accountsB.get(0).get("name")).isEqualTo("Conta B");
  }

  @Test
  void dataIsScopedToHousehold() {
    TestRestTemplate userA = loginAs("a@klyn.local", "A");
    TestRestTemplate userB = loginAs("b@klyn.local", "B");

    ResponseEntity<Map<String, Object>> accountA = userA.exchange("/api/accounts", HttpMethod.POST,
        json(Map.of("name", "Conta A", "type", "CHECKING", "openingBalance", "1.00")),
        new ParameterizedTypeReference<Map<String, Object>>() {});
    userA.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "50.00", "occurredOn", "2026-06-01", "description", "Só A")),
        new ParameterizedTypeReference<Map<String, Object>>() {});

    List<Map<String, Object>> accountsB = userB.exchange("/api/accounts", HttpMethod.GET, null,
        new ParameterizedTypeReference<List<Map<String, Object>>>() {}).getBody();
    List<Map<String, Object>> txB = userB.exchange("/api/transactions", HttpMethod.GET, null,
        new ParameterizedTypeReference<List<Map<String, Object>>>() {}).getBody();
    assertThat(accountsB).isEmpty();
    assertThat(txB).isEmpty();

    ResponseEntity<Map<String, Object>> crossAccount = userB.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "10.00", "occurredOn", "2026-06-01",
            "description", "Conta alheia", "accountId", accountA.getBody().get("id"))),
        new ParameterizedTypeReference<>() {});
    assertThat(crossAccount.getStatusCode().value()).isEqualTo(404);
  }

  @Test
  void invalidInputReturnsBadRequest() {
    TestRestTemplate authed = login();
    ResponseEntity<Map<String, Object>> longDescription = authed.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "10.00", "occurredOn", "2026-06-01",
            "description", "x".repeat(256))),
        new ParameterizedTypeReference<>() {});
    assertThat(longDescription.getStatusCode().value()).isEqualTo(400);

    ResponseEntity<Map<String, Object>> card = authed.exchange("/api/accounts", HttpMethod.POST,
        json(Map.of("name", "Cartão", "type", "CREDIT_CARD", "openingBalance", "0")),
        new ParameterizedTypeReference<>() {});
    assertThat(card.getStatusCode().value()).isEqualTo(400);

    ResponseEntity<Map<String, Object>> commaDecimal = authed.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "1,50", "occurredOn", "2026-06-01", "description", "Vírgula")),
        new ParameterizedTypeReference<>() {});
    assertThat(commaDecimal.getStatusCode().value()).isEqualTo(400);
    assertThat(commaDecimal.getBody().get("code")).isEqualTo("INVALID_AMOUNT");

    ResponseEntity<Map<String, Object>> negative = authed.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "-10.00", "occurredOn", "2026-06-01", "description", "Negativo")),
        new ParameterizedTypeReference<>() {});
    assertThat(negative.getStatusCode().value()).isEqualTo(400);

    ResponseEntity<Map<String, Object>> tooLarge = authed.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "1000000000000000", "occurredOn", "2026-06-01", "description", "Enorme")),
        new ParameterizedTypeReference<>() {});
    assertThat(tooLarge.getStatusCode().value()).isEqualTo(400);

    ResponseEntity<Map<String, Object>> badDate = authed.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "10.00", "occurredOn", "01/06/2026", "description", "Data")),
        new ParameterizedTypeReference<>() {});
    assertThat(badDate.getStatusCode().value()).isEqualTo(400);

    ResponseEntity<Map<String, Object>> badAccountId = authed.exchange("/api/transactions", HttpMethod.POST,
        json(Map.of("type", "EXPENSE", "amount", "10.00", "occurredOn", "2026-06-01", "description", "Conta",
            "accountId", "not-a-uuid")),
        new ParameterizedTypeReference<>() {});
    assertThat(badAccountId.getStatusCode().value()).isEqualTo(400);

    ResponseEntity<Map<String, Object>> negativeOpening = authed.exchange("/api/accounts", HttpMethod.POST,
        json(Map.of("name", "Conta", "type", "CHECKING", "openingBalance", "-1.00")),
        new ParameterizedTypeReference<>() {});
    assertThat(negativeOpening.getStatusCode().value()).isEqualTo(400);
  }

  @Test
  void unauthenticatedRequestsAreRejected() {
    ResponseEntity<String> res = rest.getForEntity("/api/accounts", String.class);
    assertThat(res.getStatusCode().value()).isIn(401, 403);
  }

  private TestRestTemplate login() {
    return loginAs("dev@klyn.local", "Pessoa Klyn");
  }

  private TestRestTemplate loginAs(String email, String name) {
    ResponseEntity<Map<String, Object>> login = rest.exchange("/api/dev/login?email={email}&name={name}", HttpMethod.POST,
        null, new ParameterizedTypeReference<>() {}, email, name);
    assertThat(login.getStatusCode().is2xxSuccessful()).as("dev login should succeed").isTrue();
    String cookie = login.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
    assertThat(cookie).as("session cookie").isNotBlank();
    String session = cookie.split(";", 2)[0];
    TestRestTemplate authed = rest.withBasicAuth("", "");
    authed.getRestTemplate().getInterceptors().add((request, body, execution) -> {
      request.getHeaders().add(HttpHeaders.COOKIE, session);
      return execution.execute(request, body);
    });
    return authed;
  }

  private HttpEntity<Map<String, Object>> json(Map<String, Object> body) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    return new HttpEntity<>(body, headers);
  }
}
