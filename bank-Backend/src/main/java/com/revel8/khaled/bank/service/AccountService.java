package com.revel8.khaled.bank.service;

import com.revel8.khaled.bank.dto.CreateAccountRequest;
import com.revel8.khaled.bank.dto.TransferRequest;
import com.revel8.khaled.bank.exception.AccountNotFoundException;
import com.revel8.khaled.bank.exception.InsufficientFundsException;
import com.revel8.khaled.bank.model.Account;
import com.revel8.khaled.bank.model.Transfer;
import com.revel8.khaled.bank.repository.AccountRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class AccountService {
    private final AccountRepository repo;

    public AccountService(AccountRepository repo) {
        this.repo = repo;
    }

    public Account createAccount(CreateAccountRequest req) {
        BigDecimal initial = req.initialBalance() != null ? req.initialBalance() : BigDecimal.ZERO;
        Account account = repo.save(req.accountName(), initial);
        log.info("Created account id={} name={} initialBalance={}", account.getAccountId(), account.getAccountName(), account.getBalance());
        return account;
    }

    public List<Account> getAllAccounts() {
        return new ArrayList<>(repo.getAll());
    }

    public Account getAccount(UUID id) {
        Account a = repo.get(id);
        if (a == null) {
            log.warn("Account not found id={}", id);
            throw new AccountNotFoundException(id);
        }
        return a;
    }

    public Account deposit(UUID accountId, BigDecimal amount) {
        Account a = getAccount(accountId);
        synchronized (a) {
            a.setBalance(a.getBalance().add(amount));
        }
        log.info("Deposited amount={} to account id={} newBalance={}", amount, accountId, a.getBalance());
        return a;
    }

    public Account withdraw(UUID accountId, BigDecimal amount) {
        Account a = getAccount(accountId);
        synchronized (a) {
            if (a.getBalance().compareTo(amount) < 0) {
                log.warn("Insufficient funds on withdraw id={} attempted={} balance={}", accountId, amount, a.getBalance());
                throw new InsufficientFundsException(accountId, amount, a.getBalance());
            }
            a.setBalance(a.getBalance().subtract(amount));
        }
        log.info("Withdrew amount={} from account id={} newBalance={}", amount, accountId, a.getBalance());
        return a;
    }

    /**
     * Transfer funds atomically. Locks both accounts in id order to avoid deadlock.
     * Records outgoing transfer in source account's circular buffer.
     */
    public Transfer transfer(TransferRequest req) {
        if (req.fromAccountId().equals(req.toAccountId())) {
            throw new IllegalArgumentException("From and To account must be different");
        }

        Account from = getAccount(req.fromAccountId());
        Account to = getAccount(req.toAccountId());
        BigDecimal amount = req.amount();

        // lock order by accountId to avoid deadlocks
        Account firstLock = from.getAccountId().compareTo(to.getAccountId()) < 0 ? from : to;
        Account secondLock = from.getAccountId().compareTo(to.getAccountId()) < 0 ? to : from;

        synchronized (firstLock) {
            synchronized (secondLock) {
                if (from.getBalance().compareTo(amount) < 0) {
                    log.warn("Insufficient funds on transfer from={} to={} amount={} balance={}", from.getAccountId(), to.getAccountId(), amount, from.getBalance());
                    throw new InsufficientFundsException(from.getAccountId(), amount, from.getBalance());
                }
                from.setBalance(from.getBalance().subtract(amount));
                to.setBalance(to.getBalance().add(amount));

                UUID transferId = UUID.randomUUID();
                Transfer t = new Transfer(transferId, from.getAccountId(), to.getAccountId(), amount);

                // only store outgoing transfers on the source account
                from.addOutgoingTransfer(t);

                log.info("Transfer id={} from={} to={} amount={}", transferId, from.getAccountId(), to.getAccountId(), amount);
                return t;
            }
        }
    }

    public List<Transfer> getLastOutgoingTransfers(UUID accountId) {
        Account a = getAccount(accountId);
        return a.getLastOutgoingTransfers();
    }
}