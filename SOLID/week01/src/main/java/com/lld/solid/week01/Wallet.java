package com.lld.solid.week01;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Wallet {
    
    private final String walletId;

    private final Currency currency;

    private Money balance;

    private final List<Transaction> transactions; 

    private final FeePolicy feePolicy;

    private final Clock clock;

    public Wallet(
        String id,
        Currency currency,
        FeePolicy policy,
        Clock clock
    ){
        Objects.requireNonNull(id, "walletId must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        Objects.requireNonNull(policy, "feePolicy must not be null");
        Objects.requireNonNull(clock, "clock must not be null");
        if(id.isBlank())
            throw new IllegalArgumentException("walletId must not be blank");


        this.walletId = id;
        this.currency = currency;
        this.feePolicy = policy;
        this.clock = clock;
        this.balance = Money.zero(currency);
        this.transactions = new ArrayList<>();
    }

    public Money deposit(Money amount){
        validateTransactionAmount(amount);

        Money newBalance = balance.add(amount);
        Transaction t = new Transaction(
            UUID.randomUUID().toString(),
            TransactionType.DEPOSIT,
            amount,
            Money.zero(amount.currency()),
            newBalance,
            Instant.now(clock)
        );

        balance = newBalance;
        transactions.add(t);
        return newBalance;
    }

    public Money withdraw(Money amount){
        validateTransactionAmount(amount);

        Money fees = feePolicy.calculateFee(amount);
        Money newBalance = balance.subtract(amount.add(fees));

        Transaction t = new Transaction(
            UUID.randomUUID().toString(),
            TransactionType.WITHDRAWAL,
            amount,
            fees,
            newBalance,
            Instant.now(clock)
        );

        balance = newBalance;
        transactions.add(t);
        return newBalance;
    }

    private void validateTransactionAmount(Money amount){
        Objects.requireNonNull(amount, "amount must not be null");
        if(!amount.currency().equals(currency)){
            throw new IllegalArgumentException("currency mismatch: " + currency + " vs " + amount.currency());
        }
        if(amount.amount().signum() <= 0){
            throw new IllegalArgumentException("amount must be > 0");
        }
    }

    public Money getBalance(){
        return this.balance;
    }

    public List<Transaction> getTransactions(){
        return List.copyOf(this.transactions);
    }

    public Optional<Transaction> findTransactionById(String transactionId){
        Objects.requireNonNull(transactionId, "transactionId must not be null");
        if(transactionId.isBlank()){
            throw new IllegalArgumentException("transactionId must not be blank");
        }
        for(Transaction t : transactions){
            if(t.transactionId().equals(transactionId)){
                return Optional.of(t);
            }
        }

        return Optional.empty();
    }

    @Override 
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof Wallet other)) return false;

        return Objects.equals(walletId, other.walletId);
    }

    @Override 
    public int hashCode(){
        return Objects.hashCode(walletId);
    }
}
