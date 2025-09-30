package com.revel8.khaled.bank.service;

import com.revel8.khaled.bank.dto.CreateAccountRequest;
import com.revel8.khaled.bank.dto.TransferRequest;
import com.revel8.khaled.bank.exception.AccountNotFoundException;
import com.revel8.khaled.bank.exception.InsufficientFundsException;
import com.revel8.khaled.bank.model.Account;
import com.revel8.khaled.bank.model.Transfer;
import com.revel8.khaled.bank.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository repository;

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService(repository);
    }

    @Test
    void createAccount_ShouldCreateAccountWithValidRequest() {
        // Given
        CreateAccountRequest request = new CreateAccountRequest("Test Account", new BigDecimal("100.00"));
        Account mockAccount = new Account(UUID.randomUUID(), "Test Account", new BigDecimal("100.00"));
        when(repository.save(anyString(), any(BigDecimal.class))).thenReturn(mockAccount);

        // When
        Account result = accountService.createAccount(request);

        // Then
        assertNotNull(result);
        verify(repository).save("Test Account", new BigDecimal("100.00"));
    }

    @Test
    void createAccount_ShouldHandleNullInitialBalance() {
        // Given
        CreateAccountRequest request = new CreateAccountRequest("Test Account", null);
        Account mockAccount = new Account(UUID.randomUUID(), "Test Account", BigDecimal.ZERO);
        when(repository.save(anyString(), any(BigDecimal.class))).thenReturn(mockAccount);

        // When
        Account result = accountService.createAccount(request);

        // Then
        assertNotNull(result);
        verify(repository).save("Test Account", BigDecimal.ZERO);
    }

    @Test
    void getAccount_ShouldReturnAccountWhenExists() {
        // Given
        UUID accountId = UUID.randomUUID();
        Account mockAccount = new Account(accountId, "Test Account", new BigDecimal("100.00"));
        when(repository.get(accountId)).thenReturn(mockAccount);

        // When
        Account result = accountService.getAccount(accountId);

        // Then
        assertNotNull(result);
        assertEquals(accountId, result.getAccountId());
    }

    @Test
    void getAccount_ShouldThrowExceptionWhenAccountNotFound() {
        // Given
        UUID accountId = UUID.randomUUID();
        when(repository.get(accountId)).thenReturn(null);

        // When & Then
        assertThrows(AccountNotFoundException.class, () -> accountService.getAccount(accountId));
    }

    @Test
    void deposit_ShouldIncreaseBalance() {
        // Given
        UUID accountId = UUID.randomUUID();
        Account account = new Account(accountId, "Test Account", new BigDecimal("100.00"));
        when(repository.get(accountId)).thenReturn(account);
        BigDecimal depositAmount = new BigDecimal("50.00");

        // When
        Account result = accountService.deposit(accountId, depositAmount);

        // Then
        assertEquals(new BigDecimal("150.00"), result.getBalance());
    }

    @Test
    void withdraw_ShouldDecreaseBalanceWhenSufficientFunds() {
        // Given
        UUID accountId = UUID.randomUUID();
        Account account = new Account(accountId, "Test Account", new BigDecimal("100.00"));
        when(repository.get(accountId)).thenReturn(account);
        BigDecimal withdrawAmount = new BigDecimal("30.00");

        // When
        Account result = accountService.withdraw(accountId, withdrawAmount);

        // Then
        assertEquals(new BigDecimal("70.00"), result.getBalance());
    }

    @Test
    void withdraw_ShouldThrowExceptionWhenInsufficientFunds() {
        // Given
        UUID accountId = UUID.randomUUID();
        Account account = new Account(accountId, "Test Account", new BigDecimal("100.00"));
        when(repository.get(accountId)).thenReturn(account);
        BigDecimal withdrawAmount = new BigDecimal("150.00");

        // When & Then
        assertThrows(InsufficientFundsException.class, () -> accountService.withdraw(accountId, withdrawAmount));
    }

    @Test
    void transfer_ShouldTransferFundsBetweenAccounts() {
        // Given
        UUID fromAccountId = UUID.randomUUID();
        UUID toAccountId = UUID.randomUUID();
        Account fromAccount = new Account(fromAccountId, "From Account", new BigDecimal("100.00"));
        Account toAccount = new Account(toAccountId, "To Account", new BigDecimal("50.00"));
        
        when(repository.get(fromAccountId)).thenReturn(fromAccount);
        when(repository.get(toAccountId)).thenReturn(toAccount);
        
        TransferRequest request = new TransferRequest(fromAccountId, toAccountId, new BigDecimal("30.00"));

        // When
        Transfer result = accountService.transfer(request);

        // Then
        assertNotNull(result);
        assertEquals(fromAccountId, result.fromAccountId());
        assertEquals(toAccountId, result.toAccountId());
        assertEquals(new BigDecimal("30.00"), result.amount());
        assertEquals(new BigDecimal("70.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("80.00"), toAccount.getBalance());
    }

    @Test
    void transfer_ShouldThrowExceptionWhenSameAccount() {
        // Given
        UUID accountId = UUID.randomUUID();
        TransferRequest request = new TransferRequest(accountId, accountId, new BigDecimal("30.00"));

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(request));
    }

    @Test
    void transfer_ShouldThrowExceptionWhenInsufficientFunds() {
        // Given
        UUID fromAccountId = UUID.randomUUID();
        UUID toAccountId = UUID.randomUUID();
        Account fromAccount = new Account(fromAccountId, "From Account", new BigDecimal("100.00"));
        Account toAccount = new Account(toAccountId, "To Account", new BigDecimal("50.00"));
        
        when(repository.get(fromAccountId)).thenReturn(fromAccount);
        when(repository.get(toAccountId)).thenReturn(toAccount);
        
        TransferRequest request = new TransferRequest(fromAccountId, toAccountId, new BigDecimal("150.00"));

        // When & Then
        assertThrows(InsufficientFundsException.class, () -> accountService.transfer(request));
    }

    @Test
    void getLastOutgoingTransfers_ShouldReturnTransfersFromAccount() {
        // Given
        UUID accountId = UUID.randomUUID();
        Account account = new Account(accountId, "Test Account", new BigDecimal("100.00"));
        when(repository.get(accountId)).thenReturn(account);

        // When
        List<Transfer> transfers = accountService.getLastOutgoingTransfers(accountId);

        // Then
        assertNotNull(transfers);
        assertTrue(transfers.isEmpty()); // No transfers yet
    }
}
