package imageEditor.validation;

import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;

public class ValidationResult {

    private final Formula formula;
    private final CoordinateRange invalidRange;
    private final ValidationTarget target;
    private final boolean valid;
    private final String message;

    public ValidationResult(
            Formula formula,
            CoordinateRange invalidRange,
            ValidationTarget target,
            boolean valid,
            String message) {

        this.formula = formula;
        this.invalidRange = invalidRange;
        this.target = target;
        this.valid = valid;
        this.message = message;
    }

    public boolean isValid() {
        return valid;
    }

    public Formula getFormula() {
        return formula;
    }

    public CoordinateRange getInvalidRange() {
        return invalidRange;
    }

    public ValidationTarget getTarget() {
        return target;
    }

    public String getMessage() {
        return message;
    }
}