package com.revel8.khaled.bank.repository;

import com.revel8.khaled.bank.model.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AccountRepositoryTest {

    private AccountRepository repository;

    @BeforeEach
    void setUp() {
        repository = new AccountRepository();
    }

    @Test
    void save_ShouldCreateAccountWithGeneratedId() {
        // Given
        String accountName = "Test Account";
        BigDecimal initialBalance = new BigDecimal("100.00");

        // When
        Account account = repository.save(accountName, initialBalance);

        // Then
        assertNotNull(account);
        assertNotNull(account.getAccountId());
        assertEquals(accountName, account.getAccountName());
        assertEquals(initialBalance, account.getBalance());
        assertNotNull(account.getCreatedAt());
    }

    @Test
    void save_ShouldHandleNullInitialBalance() {
        // Given
        String accountName = "Test Account";

        // When
        Account account = repository.save(accountName, null);

        // Then
        assertNotNull(account);
        assertEquals(BigDecimal.ZERO, account.getBalance());
    }

    @Test
    void get_ShouldReturnAccountWhenExists() {
        // Given
        Account savedAccount = repository.save("Test Account", new BigDecimal("50.00"));
        UUID accountId = savedAccount.getAccountId();

        // When
        Account retrievedAccount = repository.get(accountId);

        // Then
        assertNotNull(retrievedAccount);
        assertEquals(savedAccount.getAccountId(), retrievedAccount.getAccountId());
        assertEquals(savedAccount.getAccountName(), retrievedAccount.getAccountName());
        assertEquals(savedAccount.getBalance(), retrievedAccount.getBalance());
    }

    @Test
    void get_ShouldReturnNullWhenAccountDoesNotExist() {
        // Given
        UUID nonExistentId = UUID.randomUUID();

        // When
        Account account = repository.get(nonExistentId);

        // Then
        assertNull(account);
    }

    @Test
    void getAll_ShouldReturnAllAccounts() {
        // Given
        Account account1 = repository.save("Account 1", new BigDecimal("100.00"));
        Account account2 = repository.save("Account 2", new BigDecimal("200.00"));
        Account account3 = repository.save("Account 3", new BigDecimal("300.00"));

        // When
        List<Account> allAccounts = repository.getAll();

        // Then
        assertEquals(3, allAccounts.size());
        assertTrue(allAccounts.contains(account1));
        assertTrue(allAccounts.contains(account2));
        assertTrue(allAccounts.contains(account3));
    }

    @Test
    void getAll_ShouldReturnEmptyListWhenNoAccounts() {
        // When
        List<Account> allAccounts = repository.getAll();

        // Then
        assertNotNull(allAccounts);
        assertTrue(allAccounts.isEmpty());
    }

    @Test
    void save_ShouldGenerateUniqueIds() {
        // Given
        String accountName = "Test Account";

        // When
        Account account1 = repository.save(accountName, new BigDecimal("100.00"));
        Account account2 = repository.save(accountName, new BigDecimal("200.00"));

        // Then
        assertNotEquals(account1.getAccountId(), account2.getAccountId());
    }
}
