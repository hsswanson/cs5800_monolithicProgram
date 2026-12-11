package imageEditor.symja;

import java.util.Objects;

public class SymjaFormulaTranslator
        implements FormulaTranslator {

    private final SymjaEvaluator symjaEvaluator;

    public SymjaFormulaTranslator(
            SymjaEvaluator symjaEvaluator) {

        this.symjaEvaluator = Objects.requireNonNull(
                symjaEvaluator,
                "Symja evaluator cannot be null."
        );
    }

    @Override
    public TranslatedExpression translate(
            String expression) {

        if (!isValid(expression)) {
            throw new IllegalArgumentException(
                    "Invalid Symja expression: "
                            + expression
            );
        }

        return new TranslatedExpression(
                expression,
                symjaEvaluator
        );
    }

    @Override
    public boolean isValid(
            String expression) {

        if (expression == null
                || expression.isBlank()) {
            return false;
        }

        try {
            Object parsedExpression =
                    symjaEvaluator.parse(expression);

            return parsedExpression != null;

        } catch (RuntimeException exception) {
            return false;
        }
    }
}