package imageEditor.formula;

import imageEditor.validation.ComparisonOperator;

public class RangeBoundary {

    private final String expression;
    private final ComparisonOperator operator;

    public RangeBoundary(
            String expression,
            ComparisonOperator operator) {

        this.expression = expression;
        this.operator = operator;
    }

    public double evaluate(
            EvaluationContext context) {
        return 0.0; // TODO
    }

    public boolean isInclusive() {
        return false; // TODO
    }

    public String getExpression() {
        return expression;
    }

    public ComparisonOperator getOperator() {
        return operator;
    }
}