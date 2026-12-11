package imageEditor.formula;

import imageEditor.symja.FormulaTranslator;
import imageEditor.symja.SymjaEvaluator;
import imageEditor.symja.SymjaFormulaTranslator;
import imageEditor.symja.TranslatedExpression;
import imageEditor.validation.ComparisonOperator;

import java.util.Objects;

public class RangeBoundary {

    private final String expression;
    private final ComparisonOperator operator;
    private final FormulaTranslator formulaTranslator;

    private TranslatedExpression translatedExpression;

    public RangeBoundary(
            String expression,
            ComparisonOperator operator) {

        this(
                expression,
                operator,
                new SymjaFormulaTranslator(
                        new SymjaEvaluator()
                )
        );
    }

    public RangeBoundary(
            String expression,
            ComparisonOperator operator,
            FormulaTranslator formulaTranslator) {

        this.expression = Objects.requireNonNull(
                expression,
                "Boundary expression cannot be null."
        );

        this.operator = Objects.requireNonNull(
                operator,
                "Comparison operator cannot be null."
        );

        this.formulaTranslator = Objects.requireNonNull(
                formulaTranslator,
                "Formula translator cannot be null."
        );
    }

    public double evaluate(
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        if (translatedExpression == null) {
            translatedExpression =
                    formulaTranslator.translate(expression);
        }

        return translatedExpression.evaluate(context);
    }

    public boolean isInclusive() {
        return operator ==
                ComparisonOperator.LESS_THAN_OR_EQUAL
                || operator ==
                ComparisonOperator.GREATER_THAN_OR_EQUAL;
    }

    public String getExpression() {
        return expression;
    }

    public ComparisonOperator getOperator() {
        return operator;
    }
}