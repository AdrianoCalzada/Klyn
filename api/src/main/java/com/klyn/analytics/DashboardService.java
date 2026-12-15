package com.klyn.analytics;

import com.klyn.identity.IdentityService;
import com.klyn.ledger.Account;
import com.klyn.ledger.AccountRepository;
import com.klyn.ledger.Category;
import com.klyn.ledger.CategoryRepository;
import com.klyn.ledger.Transaction;
import com.klyn.ledger.TransactionRepository;
import com.klyn.shared.ApiException;
import com.klyn.shared.Money;
import com.klyn.shared.SaoPaulo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
  private final IdentityService identity;
  private final TransactionRepository transactions;
  private final CategoryRepository categories;
  private final AccountRepository accounts;

  public DashboardService(IdentityService identity, TransactionRepository transactions, CategoryRepository categories,
      AccountRepository accounts) {
    this.identity = identity;
    this.transactions = transactions;
    this.categories = categories;
    this.accounts = accounts;
  }

  @Transactional(readOnly = true)
  public DashboardResponse monthly(UUID userId, String monthParam) {
    UUID householdId = identity.requireHouseholdId(userId);
    YearMonth month = parseMonth(monthParam);
    LocalDate from = month.atDay(1);
    LocalDate to = month.atEndOfMonth();
    List<Transaction> monthTransactions = transactions.findMonth(householdId, from, to);

    BigDecimal income = BigDecimal.ZERO;
    BigDecimal expense = BigDecimal.ZERO;
    Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
    Map<UUID, String> names = new LinkedHashMap<>();
    for (Category c : categories.findAvailable(householdId)) names.put(c.getId(), c.getName());
    Map<UUID, String> accountNames = accounts.findByHouseholdIdOrderByCreatedAtAsc(householdId).stream()
        .collect(Collectors.toMap(Account::getId, Account::getName));

    for (Transaction t : monthTransactions) {
      if ("INCOME".equals(t.getType())) income = income.add(t.getAmount());
      if ("EXPENSE".equals(t.getType())) {
        expense = expense.add(t.getAmount());
        String key = t.getCategoryId() == null ? "Sem categoria" : names.getOrDefault(t.getCategoryId(), "Sem categoria");
        categoryTotals.merge(key, t.getAmount(), BigDecimal::add);
      }
    }

    List<CategoryTotal> breakdown = new ArrayList<>();
    categoryTotals.entrySet().stream()
        .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder()).thenComparing(Map.Entry.comparingByKey()))
        .forEach(e -> breakdown.add(new CategoryTotal(e.getKey(), Money.toStringValue(e.getValue()))));

    List<TransactionItem> items = monthTransactions.stream().map(t -> new TransactionItem(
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
        t.getCategoryId() == null ? "Sem categoria" : names.getOrDefault(t.getCategoryId(), "Sem categoria")
    )).toList();

    return new DashboardResponse(month.toString(), Money.toStringValue(income), Money.toStringValue(expense),
        Money.toStringValue(income.subtract(expense)), breakdown, items);
  }

  public static YearMonth defaultMonth() {
    return SaoPaulo.currentMonth();
  }

  private static YearMonth parseMonth(String monthParam) {
    if (monthParam == null || monthParam.isBlank()) return defaultMonth();
    try {
      return YearMonth.parse(monthParam);
    } catch (Exception e) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_MONTH", "month must be YYYY-MM");
    }
  }

  public record DashboardResponse(String month, String incomeTotal, String expenseTotal, String netBalance,
      List<CategoryTotal> categoryBreakdown, List<TransactionItem> transactions) {}
  public record CategoryTotal(String category, String amount) {}
  public record TransactionItem(String id, String type, String amount, String currency, String occurredOn,
      String description, String merchant, String accountId, String accountName, String categoryId, String categoryName) {}
}
