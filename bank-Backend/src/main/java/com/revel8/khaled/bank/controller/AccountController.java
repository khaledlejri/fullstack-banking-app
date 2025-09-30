package com.revel8.khaled.bank.controller;

import com.revel8.khaled.bank.dto.*;
import com.revel8.khaled.bank.model.Account;
import com.revel8.khaled.bank.model.Transfer;
import com.revel8.khaled.bank.service.AccountService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/accounts")
@Validated
@Slf4j
public class AccountController {

    private final AccountService svc;

    public AccountController(AccountService svc) {
        this.svc = svc;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDto createAccount(@Valid @RequestBody CreateAccountRequest req) {
        log.debug("HTTP createAccount name={} initial={}", req.accountName(), req.initialBalance());
        Account a = svc.createAccount(req);
        return toDto(a);
    }

    @GetMapping
    public List<AccountDto> getAll() {
        log.debug("HTTP getAllAccounts");
        return svc.getAllAccounts().stream().map(this::toDto).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public AccountDto getById(@PathVariable UUID id) {
        log.debug("HTTP getById id={}", id);
        return toDto(svc.getAccount(id));
    }

    @PostMapping("/{id}/deposit")
    public AccountDto deposit(@PathVariable UUID id, @Valid @RequestBody DepositRequest req) {
        log.debug("HTTP deposit id={} amount={}", id, req.amount());
        Account a = svc.deposit(id, req.amount());
        return toDto(a);
    }

    @PostMapping("/{id}/withdraw")
    public AccountDto withdraw(@PathVariable UUID id, @Valid @RequestBody WithdrawRequest req) {
        log.debug("HTTP withdraw id={} amount={}", id, req.amount());
        Account a = svc.withdraw(id, req.amount());
        return toDto(a);
    }

    @PostMapping("/transfer")
    public Transfer transfer(@Valid @RequestBody TransferRequest req) {
        log.debug("HTTP transfer from={} to={} amount={}", req.fromAccountId(), req.toAccountId(), req.amount());
        return svc.transfer(req);
    }

    @GetMapping("/{id}/transfers")
    public List<Transfer> getTransfers(@PathVariable UUID id) {
        log.debug("HTTP getTransfers id={}", id);
        return svc.getLastOutgoingTransfers(id);
    }

    private AccountDto toDto(Account a) {
        return new AccountDto(a.getAccountId(), a.getAccountName(), a.getBalance(), a.getCreatedAt());
    }
}