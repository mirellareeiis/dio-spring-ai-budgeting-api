package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PersistTransactionValidationTest {

    @Test
    void shouldRejectBlankDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction("   ", 1_000, Category.GROCERIES));
    }

    @Test
    void shouldRejectNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction("Mercado", 0, Category.GROCERIES));
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction("Mercado", -500, Category.GROCERIES));
    }

    @Test
    void shouldRejectMissingCategory() {
        assertThrows(NullPointerException.class,
                () -> new Transaction("Mercado", 1_000, null));
    }

    @Test
    void shouldTrimDescriptionAndKeepValidData() {
        var transaction = new Transaction("  Mercado  ", 5_000, Category.GROCERIES);

        assertEquals("Mercado", transaction.getDescription());
        assertEquals(5_000, transaction.getAmount());
        assertEquals(Category.GROCERIES, transaction.getCategory());
    }

    @Test
    void persistUseCaseShouldNotSaveInvalidInput() {
        var repository = new SummarizeCategorySpendingUseCaseTest.InMemoryTransactionRepository();
        var useCase = new PersistTransactionUseCase(repository);

        assertThrows(IllegalArgumentException.class,
                () -> useCase.execute(new PersistTransactionInput("", 1_000, Category.GROCERIES)));
        assertEquals(0, repository.findAllByCategory(Category.GROCERIES).size());
    }
}
