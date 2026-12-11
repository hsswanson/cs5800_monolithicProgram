package imageEditor.ui;

import imageEditor.formula.Formula;

import java.util.List;

public interface FormulaChangeListener {

    void formulasChanged(List<Formula> formulas);
}