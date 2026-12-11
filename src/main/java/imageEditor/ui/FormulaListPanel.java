package imageEditor.ui;

import imageEditor.formula.Formula;
import imageEditor.validation.ValidationResult;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class FormulaListPanel extends JPanel {

    private final List<FormulaRow> formulaRows;
    private final List<FormulaChangeListener> changeListeners;

    private Consumer<String> invalidFormulaCallback =
            message -> {
            };

    public FormulaListPanel() {
        this.formulaRows = new ArrayList<>();
        this.changeListeners = new ArrayList<>();

        setLayout(
                new BoxLayout(
                        this,
                        BoxLayout.Y_AXIS
                )
        );
    }

    public void setInvalidFormulaCallback(
            Consumer<String> callback
    ) {
        invalidFormulaCallback =
                Objects.requireNonNull(callback);
    }

    public void formulaRowBecameInvalid(
            FormulaRow row,
            String message
    ) {
        row.setHighlighted(true);
        invalidFormulaCallback.accept(message);
    }

    public void addNewFormula(
            Formula formula) {

        FormulaRow row =
                new FormulaRow(
                        Objects.requireNonNull(
                                formula,
                                "Formula cannot be null."
                        ),
                        this
                );

        formulaRows.add(row);
        add(row);

        refreshPanel();
        notifyFormulaChanges();
    }

    public void removeFormula(
            int index) {

        validateIndex(index);

        formulaRows.remove(index);

        refreshPanel();
        notifyFormulaChanges();
    }

    public void reorderFormula(
            int oldIndex,
            int newIndex) {

        validateIndex(oldIndex);
        validateIndex(newIndex);

        FormulaRow row =
                formulaRows.remove(oldIndex);

        formulaRows.add(newIndex, row);

        refreshPanel();
        notifyFormulaChanges();
    }

    public void replaceFormula(
            int index,
            Formula formula) {

        validateIndex(index);

        FormulaRow row =
                formulaRows.get(index);

        row.setFormula(
                Objects.requireNonNull(
                        formula,
                        "Formula cannot be null."
                )
        );

        refreshPanel();
        notifyFormulaChanges();
    }

    public List<Formula> getFormulas() {
        return formulaRows.stream()
                .map(FormulaRow::getFormula)
                .toList();
    }

    public void addChangeListener(
            FormulaChangeListener listener) {

        changeListeners.add(
                Objects.requireNonNull(
                        listener,
                        "Change listener cannot be null."
                )
        );
    }

    public void formulaRowChanged(
            FormulaRow row) {

        if (!formulaRows.contains(row)) {
            throw new IllegalArgumentException(
                    "Formula row does not belong to this panel."
            );
        }

        notifyFormulaChanges();
    }

    public void notifyFormulaChanges() {
        List<Formula> formulas =
                getFormulas();

        for (FormulaChangeListener listener
                : List.copyOf(changeListeners)) {

            listener.formulasChanged(formulas);
        }
    }

    public void highlightInvalidRows(
            List<ValidationResult> results) {

        Objects.requireNonNull(
                results,
                "Validation results cannot be null."
        );

        for (FormulaRow row : formulaRows) {
            row.clearHighlight();
        }

        for (ValidationResult result : results) {
            Formula invalidFormula =
                    result.getFormula();

            for (FormulaRow row : formulaRows) {
                if (row.getFormula() == invalidFormula) {
                    row.highlightInvalid();
                }
            }
        }

        refreshPanel();
    }

    public void moveRowUp(
            FormulaRow row) {

        int index =
                formulaRows.indexOf(row);

        if (index > 0) {
            reorderFormula(index, index - 1);
        }
    }

    public void moveRowDown(
            FormulaRow row) {

        int index =
                formulaRows.indexOf(row);

        if (index >= 0
                && index < formulaRows.size() - 1) {

            reorderFormula(index, index + 1);
        }
    }

    public void removeRow(
            FormulaRow row) {

        int index =
                formulaRows.indexOf(row);

        if (index >= 0) {
            removeFormula(index);
        }
    }

    private void validateIndex(int index) {
        if (index < 0
                || index >= formulaRows.size()) {

            throw new IndexOutOfBoundsException(
                    "Formula index out of bounds: "
                            + index
            );
        }
    }

    private void refreshPanel() {
        removeAll();

        for (FormulaRow row : formulaRows) {
            add(row);
        }

        revalidate();
        repaint();
    }
}