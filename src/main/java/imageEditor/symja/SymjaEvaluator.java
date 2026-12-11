package imageEditor.symja;

import org.matheclipse.core.eval.ExprEvaluator;

import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SymjaEvaluator {

    public SymjaEvaluator() {
        // Symja initialization occurs through ExprEvaluator.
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
                new ExprEvaluator(true, (short) 0);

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

        if (expression.isBlank()) {
            throw new IllegalArgumentException(
                    "Expression cannot be blank."
            );
        }

        String numericExpression =
                substituteVariables(
                        expression,
                        variables
                );

        ExprEvaluator evaluator =
                new ExprEvaluator(true, (short) 0);

        double result =
                evaluator.evalf(numericExpression);

        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException(
                    "Expression did not produce a finite number: "
                            + expression
            );
        }

        return result;
    }

    private String substituteVariables(
            String expression,
            Map<String, Double> variables) {

        String result = expression;

        for (Map.Entry<String, Double> entry
                : variables.entrySet()) {

            String variableName =
                    Pattern.quote(entry.getKey());

            String replacement =
                    Matcher.quoteReplacement(
                            "("
                                    + Double.toString(
                                    entry.getValue()
                            )
                                    + ")"
                    );

            result =
                    result.replaceAll(
                            "\\b"
                                    + variableName
                                    + "\\b",
                            replacement
                    );
        }

        return result;
    }
}