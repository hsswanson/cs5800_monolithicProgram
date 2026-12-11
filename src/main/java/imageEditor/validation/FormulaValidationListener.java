package imageEditor.validation;

import imageEditor.formula.Formula;

import java.util.List;

public interface FormulaValidationListener {

    void formulasValid(
            List<Formula> formulas);

    void formulasInvalid(
            List<ValidationResult> results);
}