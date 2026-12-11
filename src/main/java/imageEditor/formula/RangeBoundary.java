package imageEditor.formula;

import imageEditor.validation.ComparisonOperator;

import java.util.Objects;

public class RangeBoundary {

    private final String expression;
    private final ComparisonOperator operator;

    public RangeBoundary(
            String expression,
            ComparisonOperator operator) {

        this.expression = Objects.requireNonNull(
                expression,
                "Boundary expression cannot be null."
        );

        this.operator = Objects.requireNonNull(
                operator,
                "Comparison operator cannot be null."
        );
    }

    public double evaluate(
            EvaluationContext context) {
        return 0.0; // TODO: Implement with Symja later.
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