package imageEditor.symja;

import imageEditor.formula.EvaluationContext;

public class TranslatedExpression {

    private final String expression;

    public TranslatedExpression(
            String expression) {
        this.expression = expression;
    }

    public double evaluate(
            EvaluationContext context) {
        return 0.0; // TODO
    }

    public String getExpression() {
        return expression;
    }
}