package dio.budgeting.application.output;

import dio.budgeting.domain.Category;

import java.math.BigDecimal;

public record CategorySummaryOutput(String category,
                                    int year,
                                    int month,
                                    long transactionCount,
                                    long totalAmountInCents,
                                    double totalValue) {

    public static CategorySummaryOutput of(Category category, int year, int month,
                                           long transactionCount, long totalAmountInCents) {
        double totalValue = BigDecimal.valueOf(totalAmountInCents)
                .movePointLeft(2)
                .doubleValue();
        return new CategorySummaryOutput(category.name(), year, month,
                transactionCount, totalAmountInCents, totalValue);
    }
}
