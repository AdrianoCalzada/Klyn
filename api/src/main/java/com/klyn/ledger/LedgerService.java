package com.klyn.ledger;

import com.klyn.identity.IdentityService;
import com.klyn.shared.ApiException;
import com.klyn.shared.Money;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LedgerService {
  private final IdentityService identity;
  private final AccountRepository accounts;
  private final CategoryRepository categories;
  private final TransactionRepository transactions;

  public LedgerService(IdentityService identity, AccountRepository accounts, CategoryRepository categories, TransactionRepository transactions) {
    this.identity = identity;
    this.accounts = accounts;
    this.categories = categories;
    this.transactions = transactions;
  }

  @Transactional
  public Account createAccount(UUID userId, String name, String type, String openingBalance) {
    UUID householdId = identity.requireHouseholdId(userId);
    if (name == null || name.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_NAME", "name is required");
    String normalizedType = normalizeAccountType(type);
    BigDecimal opening = openingBalance == null || openingBalance.isBlank()
        ? BigDecimal.ZERO.setScale(Money.SCALE, Money.ROUNDING)
        : Money.requireNonNegative(Money.parse(openingBalance));
    return accounts.save(new Account(UUID.randomUUID(), householdId, name.trim(), normalizedType, "BRL", opening, Instant.now()));
  }

  @Transactional(readOnly = true)
  public java.util.List<Account> listAccounts(UUID userId) {
    return accounts.findByHouseholdIdOrderByCreatedAtAsc(identity.requireHouseholdId(userId));
  }

  @Transactional(readOnly = true)
  public java.util.List<Category> listCategories(UUID userId) {
    return categories.findAvailable(identity.requireHouseholdId(userId));
  }

  @Transactional
  public Transaction createTransaction(UUID userId, String type, String amount, String occurredOn, String description,
      String merchant, UUID accountId, UUID categoryId) {
    UUID householdId = identity.requireHouseholdId(userId);
    String normalizedType = normalizeTransactionType(type);
    BigDecimal normalizedAmount = Money.requirePositive(Money.parse(amount));
    LocalDate date = parseDate(occurredOn);
    if (description == null || description.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DESCRIPTION", "description is required");

    UUID resolvedAccount = null;
    if (accountId != null) {
      resolvedAccount = accounts.findByIdAndHouseholdId(accountId, householdId)
          .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "account not found")).getId();
    }

    UUID resolvedCategory = null;
    if (categoryId != null) {
      resolvedCategory = categories.findAvailableById(categoryId, householdId)
          .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "category not found")).getId();
    }

    return transactions.save(new Transaction(UUID.randomUUID(), householdId, resolvedAccount, resolvedCategory,
        normalizedType, normalizedAmount, "BRL", date, description.trim(), blankToNull(merchant), Instant.now()));
  }

  @Transactional(readOnly = true)
  public java.util.List<Transaction> listTransactions(UUID userId) {
    return transactions.findByHouseholdIdOrderByOccurredOnDescCreatedAtDesc(identity.requireHouseholdId(userId));
  }

  private static String normalizeAccountType(String type) {
    if (type == null) throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_ACCOUNT_TYPE", "type is required");
    return switch (type) {
      case "CHECKING", "SAVINGS", "CASH", "WALLET" -> type;
      default -> throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_ACCOUNT_TYPE", "unsupported account type");
    };
  }

  private static String normalizeTransactionType(String type) {
    if (type == null) throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_TRANSACTION_TYPE", "type is required");
    return switch (type) {
      case "INCOME", "EXPENSE" -> type;
      default -> throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_TRANSACTION_TYPE", "unsupported transaction type");
    };
  }

  private static LocalDate parseDate(String value) {
    try {
      if (value == null || value.isBlank()) throw new IllegalArgumentException("missing");
      return LocalDate.parse(value);
    } catch (Exception e) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE", "occurredOn must be YYYY-MM-DD");
    }
  }

  private static String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}
