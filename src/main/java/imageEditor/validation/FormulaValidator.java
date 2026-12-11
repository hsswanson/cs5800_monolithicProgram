package imageEditor.validation;

import imageEditor.formula.Formula;
import imageEditor.symja.FormulaTranslator;

import java.util.ArrayList;
import java.util.List;

public class FormulaValidator {

    private final FormulaTranslator formulaTranslator;
    private final RangeExpressionParser rangeParser;
    private final List<FormulaValidationListener> listeners;

    public FormulaValidator(
            FormulaTranslator formulaTranslator,
            RangeExpressionParser rangeParser) {

        this.formulaTranslator = formulaTranslator;
        this.rangeParser = rangeParser;
        this.listeners = new ArrayList<>();
    }

    public void addListener(
            FormulaValidationListener listener) {
        listeners.add(listener);
    }

    public void removeListener(
            FormulaValidationListener listener) {
        listeners.remove(listener);
    }

    public void validateAll(
            List<Formula> formulas) {
        // TODO
    }

    public ValidationResult validate(
            Formula formula) {
        return null; // TODO
    }

    public ValidationResult validateExpression(
            Formula formula) {
        return null; // TODO
    }

    public ValidationResult validateVariables(
            Formula formula) {
        return null; // TODO
    }

    public ValidationResult validateRanges(
            Formula formula) {
        return null; // TODO
    }
}