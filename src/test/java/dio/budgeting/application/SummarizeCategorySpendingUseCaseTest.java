package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SummarizeCategorySpendingUseCaseTest {

    static class InMemoryTransactionRepository implements TransactionRepository {
        private final List<Transaction> transactions = new ArrayList<>();

        @Override
        public Transaction save(Transaction transaction) {
            transactions.add(transaction);
            return transaction;
        }

        @Override
        public List<Transaction> findAllByCategory(Category category) {
            return transactions.stream()
                    .filter(t -> t.getCategory() == category)
                    .toList();
        }

        @Override
        public List<Transaction> findAllByCategoryAndCreatedAtBetween(Category category, Instant start, Instant endExclusive) {
            return transactions.stream()
                    .filter(t -> t.getCategory() == category)
                    .filter(t -> !t.getCreatedAt().isBefore(start) && t.getCreatedAt().isBefore(endExclusive))
                    .toList();
        }
    }

    private Transaction transaction(String description, long amountInCents, Category category, String createdAt) {
        return new Transaction(new TransactionId(), description, amountInCents, category, Instant.parse(createdAt));
    }

    @Test
    void shouldSummarizeOnlyTransactionsFromCategoryAndMonth() {
        var repository = new InMemoryTransactionRepository();
        repository.save(transaction("Mercado", 5_000, Category.GROCERIES, "2026-12-10T15:00:00Z"));
        repository.save(transaction("Padaria", 2_550, Category.GROCERIES, "2026-12-20T15:00:00Z"));
        repository.save(transaction("Farmácia", 9_999, Category.PHARMA, "2026-12-10T15:00:00Z"));
        repository.save(transaction("Mercado de novembro", 7_000, Category.GROCERIES, "2026-11-10T15:00:00Z"));

        var useCase = new SummarizeCategorySpendingUseCase(repository);
        var summary = useCase.execute(Category.GROCERIES, 2026, 12);

        assertEquals("GROCERIES", summary.category());
        assertEquals(2, summary.transactionCount());
        assertEquals(7_550, summary.totalAmountInCents());
        assertEquals(75.50, summary.totalValue(), 0.001);
    }

    @Test
    void shouldReturnZeroWhenThereAreNoTransactions() {
        var useCase = new SummarizeCategorySpendingUseCase(new InMemoryTransactionRepository());

        var summary = useCase.execute(Category.AUTO, 2026, 12);

        assertEquals(0, summary.transactionCount());
        assertEquals(0, summary.totalAmountInCents());
        assertEquals(0.0, summary.totalValue(), 0.001);
    }

    @Test
    void shouldRejectInvalidMonth() {
        var useCase = new SummarizeCategorySpendingUseCase(new InMemoryTransactionRepository());

        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(Category.GROCERIES, 2026, 13));
    }
}
