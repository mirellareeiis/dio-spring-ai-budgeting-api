package dio.budgeting.domain;

import lombok.Getter;

import java.time.Instant;
import java.util.Objects;

@Getter
public class Transaction {
    private TransactionId id;
    private String description;
    private long amount;
    private Category category;
    private Instant createdAt;

    public Transaction(TransactionId id, String description, long amount, Category category, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "O id é obrigatório");
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("A descrição é obrigatória");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero");
        }
        this.description = description.trim();
        this.amount = amount;
        this.category = Objects.requireNonNull(category, "A categoria é obrigatória");
        this.createdAt = Objects.requireNonNull(createdAt, "A data de criação é obrigatória");
    }

    public Transaction(String description, long amount, Category category) {
        this(new TransactionId(), description, amount, category, Instant.now());
    }
}
