package com.klyn.ledger;

import com.klyn.identity.CurrentUser;
import com.klyn.shared.ApiException;
import com.klyn.shared.Money;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LedgerController {
  private final LedgerService ledger;
  private final AccountRepository accounts;
  private final CategoryRepository categories;
  private final CurrentUser currentUser;

  public LedgerController(LedgerService ledger, AccountRepository accounts, CategoryRepository categories, CurrentUser currentUser) {
    this.ledger = ledger;
    this.accounts = accounts;
    this.categories = categories;
    this.currentUser = currentUser;
  }

  @GetMapping("/accounts")
  public List<AccountView> listAccounts() {
    return ledger.listAccounts(currentUser.id()).stream().map(LedgerController::accountView).toList();
  }

  @PostMapping("/accounts")
  public AccountView createAccount(@RequestBody @Valid CreateAccountRequest request) {
    return accountView(ledger.createAccount(currentUser.id(), request.name(), request.type(), request.openingBalance()));
  }

  @GetMapping("/categories")
  public List<CategoryView> listCategories() {
    return ledger.listCategories(currentUser.id()).stream().map(c -> new CategoryView(
        c.getId().toString(),
        c.getName(),
        c.getKind())).toList();
  }

  @GetMapping("/transactions")
  public List<TransactionView> listTransactions() {
    UUID householdId = currentUser.householdId();
    Map<UUID, String> accountNames = accountNames(householdId);
    Map<UUID, String> categoryNames = categoryNames(householdId);
    return ledger.listTransactions(currentUser.id()).stream()
        .map(t -> transactionView(t, accountNames, categoryNames)).toList();
  }

  @PostMapping("/transactions")
  public TransactionView createTransaction(@RequestBody @Valid CreateTransactionRequest request) {
    Transaction t = ledger.createTransaction(currentUser.id(), request.type(), request.amount(), request.occurredOn(),
        request.description(), request.merchant(), parseUuidOrNull(request.accountId(), "accountId"),
        parseUuidOrNull(request.categoryId(), "categoryId"));
    UUID householdId = t.getHouseholdId();
    return transactionView(t, accountNames(householdId), categoryNames(householdId));
  }

  private Map<UUID, String> accountNames(UUID householdId) {
    return accounts.findByHouseholdIdOrderByCreatedAtAsc(householdId).stream()
        .collect(Collectors.toMap(Account::getId, Account::getName));
  }

  private Map<UUID, String> categoryNames(UUID householdId) {
    return categories.findAvailable(householdId).stream()
        .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
  }

  private static AccountView accountView(Account a) {
    return new AccountView(
        a.getId().toString(),
        a.getName(),
        a.getType(),
        a.getCurrency(),
        Money.toStringValue(a.getOpeningBalance()));
  }

  private static TransactionView transactionView(Transaction t, Map<UUID, String> accountNames, Map<UUID, String> categoryNames) {
    return new TransactionView(
        t.getId().toString(),
        t.getType(),
        Money.toStringValue(t.getAmount()),
        t.getCurrency(),
        t.getOccurredOn().toString(),
        t.getDescription(),
        t.getMerchant(),
        t.getAccountId() == null ? null : t.getAccountId().toString(),
        t.getAccountId() == null ? null : accountNames.get(t.getAccountId()),
        t.getCategoryId() == null ? null : t.getCategoryId().toString(),
        t.getCategoryId() == null ? "Sem categoria" : categoryNames.getOrDefault(t.getCategoryId(), "Sem categoria"));
  }

  private static UUID parseUuidOrNull(String value, String field) {
    if (value == null || value.isBlank()) return null;
    try {
      return UUID.fromString(value);
    } catch (IllegalArgumentException e) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_" + field.toUpperCase(), field + " must be a UUID");
    }
  }

  public record CreateAccountRequest(
      @NotBlank @Size(max = 120) String name,
      @NotBlank @Pattern(regexp = "CHECKING|SAVINGS|CASH|WALLET") String type,
      String openingBalance) {}

  public record CreateTransactionRequest(
      @NotBlank @Pattern(regexp = "INCOME|EXPENSE") String type,
      @NotBlank String amount,
      @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}") String occurredOn,
      @NotBlank @Size(max = 255) String description,
      @Size(max = 255) String merchant,
      String accountId,
      String categoryId) {}

  public record AccountView(String id, String name, String type, String currency, String openingBalance) {}
  public record CategoryView(String id, String name, String kind) {}
  public record TransactionView(String id, String type, String amount, String currency, String occurredOn,
      String description, String merchant, String accountId, String accountName, String categoryId,
      String categoryName) {}
}
