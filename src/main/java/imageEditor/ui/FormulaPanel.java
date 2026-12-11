package imageEditor.ui;

import imageEditor.formula.Formula;
import imageEditor.validation.ValidationResult;

import java.util.ArrayList;
import java.util.List;

public class FormulaListPanel {

    private final List<FormulaRow> formulaRows;
    private final List<FormulaChangeListener> changeListeners;

    public FormulaListPanel() {
        this.formulaRows = new ArrayList<>();
        this.changeListeners = new ArrayList<>();
    }

    public void addNewFormula(Formula formula) {
        FormulaRow row = new FormulaRow(formula, this);
        formulaRows.add(row);
        notifyFormulaChanges();
    }

    public void removeFormula(int index) {
        // TODO
    }

    public void reorderFormula(
            int oldIndex,
            int newIndex) {
        // TODO
    }

    public void replaceFormula(
            int index,
            Formula formula) {
        // TODO
    }

    public List<Formula> getFormulas() {
        return List.of(); // TODO
    }

    public void addChangeListener(
            FormulaChangeListener listener) {
        changeListeners.add(listener);
    }

    public void formulaRowChanged(FormulaRow row) {
        notifyFormulaChanges();
    }

    public void notifyFormulaChanges() {
        // TODO
    }

    public void highlightInvalidRows(
            List<ValidationResult> results) {
        // TODO
    }
}