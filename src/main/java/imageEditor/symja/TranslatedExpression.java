package imageEditor.symja;

import imageEditor.formula.EvaluationContext;

import java.util.Objects;

public class TranslatedExpression {

    private final String expression;
    private final SymjaEvaluator evaluator;

    public TranslatedExpression(
            String expression,
            SymjaEvaluator evaluator) {

        this.expression = Objects.requireNonNull(
                expression,
                "Expression cannot be null."
        );

        this.evaluator = Objects.requireNonNull(
                evaluator,
                "Evaluator cannot be null."
        );
    }

    public double evaluate(
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        return evaluator.evaluate(
                expression,
                context.getVariables()
        );
    }

    public String getExpression() {
        return expression;
    }
}