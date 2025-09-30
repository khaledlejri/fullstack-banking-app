package com.revel8.khaled.bank.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Getter
@Setter
public class Account {
    private final UUID accountId;
    private String accountName;
    private BigDecimal balance;
    private final Instant createdAt;

    private final Transfer[] transferHistory = new Transfer[50];
    private volatile int transferIndex = 0;
    private volatile int transferCount = 0;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public Account(UUID accountId, String accountName, BigDecimal initialBalance) {
        this.accountId = accountId;
        this.accountName = accountName;
        this.balance = initialBalance != null ? initialBalance : BigDecimal.ZERO;
        this.createdAt = Instant.now();
    }

    /**
     * Add outgoing transfer into circular buffer with read-write lock for better concurrency
     */
    public void addOutgoingTransfer(Transfer t) {
        lock.writeLock().lock();
        try {
            transferHistory[transferIndex] = t;
            transferIndex = (transferIndex + 1) % transferHistory.length;
            if (transferCount < transferHistory.length) {
                transferCount++;
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Return last up to 50 outgoing transfers in reverse chronological order
     */
    public List<Transfer> getLastOutgoingTransfers() {
        lock.readLock().lock();
        try {
            List<Transfer> list = new ArrayList<>(transferCount); // Pre-allocate
            int idx = transferIndex - 1;
            if (idx < 0) idx += transferHistory.length;
            for (int i = 0; i < transferCount; i++) {
                Transfer t = transferHistory[idx];
                if (t != null) list.add(t);
                idx--;
                if (idx < 0) idx += transferHistory.length;
            }
            return list;
        } finally {
            lock.readLock().unlock();
        }
    }
}
