package com.revel8.khaled.bank.repository;

import com.revel8.khaled.bank.model.Account;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AccountRepository {
    private final Map<UUID, Account> accounts = new ConcurrentHashMap<>();

    public Account save(String name, BigDecimal initialBalance) {
        UUID id = UUID.randomUUID();
        Account account = new Account(id, name, initialBalance);
        accounts.put(id, account);
        return account;
    }

    public Account get(UUID id) {
        return accounts.get(id);
    }

    public List<Account> getAll() {
        return new ArrayList<>(accounts.values());
    }
}
