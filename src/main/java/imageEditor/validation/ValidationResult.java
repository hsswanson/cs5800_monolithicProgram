package imageEditor.validation;

import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;

public record ValidationResult(Formula formula, CoordinateRange invalidRange, ValidationTarget target, boolean valid,
                               String message) {

}