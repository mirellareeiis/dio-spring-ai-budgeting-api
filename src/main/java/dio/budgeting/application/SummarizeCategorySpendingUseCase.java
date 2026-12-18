package dio.budgeting.application;

import dio.budgeting.application.output.CategorySummaryOutput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

@Service
public class SummarizeCategorySpendingUseCase {
    private final TransactionRepository transactionRepository;

    public SummarizeCategorySpendingUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "summarize-category-spending",
            description = "Resume os gastos de uma categoria em um mês e ano específicos, retornando a quantidade de transações e o total gasto")
    public CategorySummaryOutput execute(
            @ToolParam(description = "Categoria de uma transação") Category category,
            @ToolParam(description = "Ano do resumo, por exemplo 2026") int year,
            @ToolParam(description = "Mês do resumo, de 1 a 12") int month) {
        Objects.requireNonNull(category, "A categoria é obrigatória");
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("O mês deve estar entre 1 e 12");
        }
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("O ano deve estar entre 2000 e 2100");
        }

        ZoneId zone = ZoneId.of("America/Sao_Paulo");
        LocalDate firstDay = LocalDate.of(year, month, 1);
        var start = firstDay.atStartOfDay(zone).toInstant();
        var endExclusive = firstDay.plusMonths(1).atStartOfDay(zone).toInstant();

        List<Transaction> transactions = transactionRepository
                .findAllByCategoryAndCreatedAtBetween(category, start, endExclusive);

        long totalAmountInCents = transactions.stream()
                .mapToLong(Transaction::getAmount)
                .sum();

        return CategorySummaryOutput.of(category, year, month, transactions.size(), totalAmountInCents);
    }
}
