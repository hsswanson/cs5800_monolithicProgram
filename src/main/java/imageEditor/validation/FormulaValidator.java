package imageEditor.validation;

import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;
import imageEditor.formula.RangeBoundary;
import imageEditor.symja.FormulaTranslator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FormulaValidator {

    private static final Pattern NAME_PATTERN =
            Pattern.compile("\\b[A-Za-z][A-Za-z0-9_]*\\b");

    private static final Set<String> VALID_VARIABLES =
            Set.of(
                    "x",
                    "y",
                    "imageWidth",
                    "imageHeight",
                    "initialRed",
                    "initialGreen",
                    "initialBlue",
                    "currentRed",
                    "currentGreen",
                    "currentBlue"
            );

    /*
     * These are common Symja functions and constants.
     * Additional supported Symja functions can be added later.
     */
    private static final Set<String> VALID_FUNCTIONS =
            Set.of(
                    "Abs",
                    "ACos",
                    "ASin",
                    "ATan",
                    "Ceiling",
                    "Cos",
                    "E",
                    "Exp",
                    "Floor",
                    "Log",
                    "Max",
                    "Min",
                    "Mod",
                    "Pi",
                    "Round",
                    "Sin",
                    "Sqrt",
                    "Tan"
            );

    private final FormulaTranslator formulaTranslator;
    private final RangeExpressionParser rangeParser;
    private final List<FormulaValidationListener> listeners;

    public FormulaValidator(
            FormulaTranslator formulaTranslator,
            RangeExpressionParser rangeParser) {

        this.formulaTranslator = Objects.requireNonNull(
                formulaTranslator,
                "Formula translator cannot be null."
        );

        this.rangeParser = Objects.requireNonNull(
                rangeParser,
                "Range parser cannot be null."
        );

        this.listeners = new ArrayList<>();
    }

    public void addListener(
            FormulaValidationListener listener) {

        listeners.add(
                Objects.requireNonNull(
                        listener,
                        "Validation listener cannot be null."
                )
        );
    }

    public void removeListener(
            FormulaValidationListener listener) {

        listeners.remove(listener);
    }

    public void validateAll(
            List<Formula> formulas) {

        Objects.requireNonNull(
                formulas,
                "Formula list cannot be null."
        );

        List<ValidationResult> invalidResults =
                new ArrayList<>();

        for (Formula formula : formulas) {
            ValidationResult result =
                    validate(formula);

            if (!result.isValid()) {
                invalidResults.add(result);
            }
        }

        if (invalidResults.isEmpty()) {
            notifyFormulasValid(formulas);
        } else {
            notifyFormulasInvalid(invalidResults);
        }
    }

    public ValidationResult validate(
            Formula formula) {

        Objects.requireNonNull(
                formula,
                "Formula cannot be null."
        );

        ValidationResult result =
                validateExpression(formula);

        if (!result.isValid()) {
            return result;
        }

        result = validateVariables(formula);

        if (!result.isValid()) {
            return result;
        }

        result = validateRanges(formula);

        if (!result.isValid()) {
            return result;
        }

        return validResult(formula);
    }

    public ValidationResult validateExpression(
            Formula formula) {

        String expression =
                formula.getExpressionText();

        if (expression == null
                || expression.isBlank()) {

            return invalidResult(
                    formula,
                    null,
                    ValidationTarget.FORMULA_EXPRESSION,
                    "Formula expression cannot be blank."
            );
        }

        try {
            boolean valid =
                    formulaTranslator.isValid(expression);

            if (!valid) {
                return invalidResult(
                        formula,
                        null,
                        ValidationTarget.FORMULA_EXPRESSION,
                        "Formula expression is invalid."
                );
            }

            return validResult(formula);

        } catch (RuntimeException exception) {
            return invalidResult(
                    formula,
                    null,
                    ValidationTarget.FORMULA_EXPRESSION,
                    "Formula expression could not be parsed."
            );
        }
    }

    public ValidationResult validateVariables(
            Formula formula) {

        String unsupportedVariable =
                findUnsupportedName(
                        formula.getExpressionText()
                );

        if (unsupportedVariable != null) {
            return invalidResult(
                    formula,
                    null,
                    ValidationTarget.FORMULA_VARIABLE,
                    "Unsupported formula variable: "
                            + unsupportedVariable
            );
        }

        return validResult(formula);
    }

    public ValidationResult validateRanges(
            Formula formula) {

        ValidationResult result =
                validateRange(
                        formula,
                        formula.getXRange(),
                        ValidationTarget.X_RANGE,
                        "x"
                );

        if (!result.isValid()) {
            return result;
        }

        return validateRange(
                formula,
                formula.getYRange(),
                ValidationTarget.Y_RANGE,
                "y"
        );
    }

    private ValidationResult validateRange(
            Formula formula,
            CoordinateRange range,
            ValidationTarget target,
            String coordinateName) {

        if (range == null) {
            return invalidResult(
                    formula,
                    null,
                    target,
                    coordinateName
                            + " range cannot be null."
            );
        }

        RangeBoundary lowerBoundary =
                range.getLowerBoundary();

        RangeBoundary upperBoundary =
                range.getUpperBoundary();

        ValidationResult lowerResult =
                validateBoundary(
                        formula,
                        range,
                        lowerBoundary,
                        target
                );

        if (!lowerResult.isValid()) {
            return lowerResult;
        }

        ValidationResult upperResult =
                validateBoundary(
                        formula,
                        range,
                        upperBoundary,
                        target
                );

        if (!upperResult.isValid()) {
            return upperResult;
        }

        String unsupportedVariable =
                findUnsupportedName(
                        lowerBoundary.getExpression()
                );

        if (unsupportedVariable == null) {
            unsupportedVariable =
                    findUnsupportedName(
                            upperBoundary.getExpression()
                    );
        }

        if (unsupportedVariable != null) {
            return invalidResult(
                    formula,
                    range,
                    ValidationTarget.RANGE_VARIABLE,
                    "Unsupported range variable: "
                            + unsupportedVariable
            );
        }

        return validResult(formula);
    }

    private ValidationResult validateBoundary(
            Formula formula,
            CoordinateRange range,
            RangeBoundary boundary,
            ValidationTarget target) {

        if (boundary == null
                || boundary.getExpression() == null
                || boundary.getExpression().isBlank()) {

            return invalidResult(
                    formula,
                    range,
                    target,
                    "Range boundary cannot be blank."
            );
        }

        try {
            boolean valid =
                    formulaTranslator.isValid(
                            boundary.getExpression()
                    );

            if (!valid) {
                return invalidResult(
                        formula,
                        range,
                        target,
                        "Range boundary expression is invalid."
                );
            }

            return validResult(formula);

        } catch (RuntimeException exception) {
            return invalidResult(
                    formula,
                    range,
                    target,
                    "Range boundary could not be parsed."
            );
        }
    }

    private String findUnsupportedName(
            String expression) {

        Matcher matcher =
                NAME_PATTERN.matcher(expression);

        while (matcher.find()) {
            String name = matcher.group();

            if (!VALID_VARIABLES.contains(name)
                    && !VALID_FUNCTIONS.contains(name)) {
                return name;
            }
        }

        return null;
    }

    private ValidationResult validResult(
            Formula formula) {

        return new ValidationResult(
                formula,
                null,
                ValidationTarget.FORMULA_EXPRESSION,
                true,
                "Formula is valid."
        );
    }

    private ValidationResult invalidResult(
            Formula formula,
            CoordinateRange invalidRange,
            ValidationTarget target,
            String message) {

        return new ValidationResult(
                formula,
                invalidRange,
                target,
                false,
                message
        );
    }

    private void notifyFormulasValid(
            List<Formula> formulas) {

        List<Formula> immutableFormulas =
                List.copyOf(formulas);

        for (FormulaValidationListener listener
                : List.copyOf(listeners)) {

            listener.formulasValid(
                    immutableFormulas
            );
        }
    }

    private void notifyFormulasInvalid(
            List<ValidationResult> results) {

        List<ValidationResult> immutableResults =
                List.copyOf(results);

        for (FormulaValidationListener listener
                : List.copyOf(listeners)) {

            listener.formulasInvalid(
                    immutableResults
            );
        }
    }
}