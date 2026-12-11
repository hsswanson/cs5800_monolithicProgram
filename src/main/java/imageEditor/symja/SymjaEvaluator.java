package imageEditor.symja;

import org.matheclipse.core.eval.ExprEvaluator;
import org.matheclipse.core.interfaces.IExpr;

import java.util.Map;
import java.util.Objects;

public class SymjaEvaluator {

    public SymjaEvaluator() {
        // Symja initializes its core through ExprEvaluator.
    }

    public Object parse(String expression) {
        Objects.requireNonNull(
                expression,
                "Expression cannot be null."
        );

        if (expression.isBlank()) {
            throw new IllegalArgumentException(
                    "Expression cannot be blank."
            );
        }

        ExprEvaluator evaluator =
                new ExprEvaluator(false, (short) 0);

        return evaluator.parse(expression);
    }

    public double evaluate(
            String expression,
            Map<String, Double> variables) {

        Objects.requireNonNull(
                expression,
                "Expression cannot be null."
        );

        Objects.requireNonNull(
                variables,
                "Variables cannot be null."
        );

        ExprEvaluator evaluator =
                new ExprEvaluator(false, (short) 0);

        for (Map.Entry<String, Double> entry
                : variables.entrySet()) {

            evaluator.defineVariable(
                    entry.getKey(),
                    entry.getValue()
            );
        }

        double result =
                evaluator.evalf(expression);

        if (Double.isNaN(result)
                || Double.isInfinite(result)) {

            throw new IllegalArgumentException(
                    "Expression did not produce a finite number: "
                            + expression
            );
        }

        return result;
    }
}