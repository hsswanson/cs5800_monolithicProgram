package imageEditor.ui;

import imageEditor.formula.Formula;
import imageEditor.validation.ValidationResult;
import imageEditor.validation.ValidationTarget;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ControlPanel {

    private final FormulaListPanel formulaPanel;
    private final BackgroundControls backgroundControls;
    private final List<ControlPanelListener> controlListeners;

    private boolean saveEnabled;

    public ControlPanel(
            FormulaListPanel formulaPanel,
            BackgroundControls backgroundControls) {

        this.formulaPanel =
                Objects.requireNonNull(
                        formulaPanel,
                        "Formula panel cannot be null."
                );

        this.backgroundControls =
                Objects.requireNonNull(
                        backgroundControls,
                        "Background controls cannot be null."
                );

        this.controlListeners =
                new ArrayList<>();

        this.saveEnabled = false;
    }

    public void addControlListener(
            ControlPanelListener listener) {

        controlListeners.add(
                Objects.requireNonNull(
                        listener,
                        "Control-panel listener cannot be null."
                )
        );
    }

    public void addFormulaChangeListener(
            FormulaChangeListener listener) {

        formulaPanel.addChangeListener(
                Objects.requireNonNull(
                        listener,
                        "Formula-change listener cannot be null."
                )
        );
    }

    /*
     * These methods represent user actions.
     */

    public void addNewFormula() {
        notifyListeners(
                listener ->
                        listener.addFormulaRequested()
        );
    }

    public void removeFormula(int index) {
        notifyListeners(
                listener ->
                        listener.removeFormulaRequested(index)
        );
    }

    public void reorderFormula(
            int oldIndex,
            int newIndex) {

        notifyListeners(
                listener ->
                        listener.reorderFormulaRequested(
                                oldIndex,
                                newIndex
                        )
        );
    }

    public void replaceFormula(
            int index,
            Formula formula) {

        Objects.requireNonNull(
                formula,
                "Formula cannot be null."
        );

        notifyListeners(
                listener ->
                        listener.replaceFormulaRequested(
                                index,
                                formula
                        )
        );
    }

    public void requestPreviewUpdate() {
        formulaPanel.notifyFormulaChanges();
    }

    public void requestSave() {
        if (!saveEnabled) {
            return;
        }

        File file =
                backgroundControls.chooseSaveFile();

        if (file == null) {
            return;
        }

        notifyListeners(
                listener ->
                        listener.saveImageRequested(file)
        );
    }

    /*
     * These methods update the displayed formula rows.
     */

    public void addFormulaRow(
            Formula formula) {

        formulaPanel.addNewFormula(
                Objects.requireNonNull(
                        formula,
                        "Formula cannot be null."
                )
        );
    }

    public void removeFormulaRow(int index) {
        formulaPanel.removeFormula(index);
    }

    public void reorderFormulaRow(
            int oldIndex,
            int newIndex) {

        formulaPanel.reorderFormula(
                oldIndex,
                newIndex
        );
    }

    public void replaceFormulaRow(
            int index,
            Formula formula) {

        formulaPanel.replaceFormula(
                index,
                Objects.requireNonNull(
                        formula,
                        "Formula cannot be null."
                )
        );
    }

    /*
     * These methods respond to validation results.
     */

    public void highlightInvalidFormulas(
            List<ValidationResult> results) {

        Objects.requireNonNull(
                results,
                "Validation results cannot be null."
        );

        formulaPanel.highlightInvalidRows(results);
    }

    public void setSaveEnabled(
            boolean enabled) {

        this.saveEnabled = enabled;
    }

    public boolean isSaveEnabled() {
        return saveEnabled;
    }

    public void showValidationError(
            ValidationResult result) {

        Objects.requireNonNull(
                result,
                "Validation result cannot be null."
        );

        if (result.getTarget()
                == ValidationTarget.BACKGROUND_DIMENSIONS) {

            backgroundControls.showValidationError(result);
        } else {
            formulaPanel.highlightInvalidRows(
                    List.of(result)
            );
        }
    }

    private void notifyListeners(
            ControlPanelAction action) {

        for (ControlPanelListener listener
                : List.copyOf(controlListeners)) {

            action.perform(listener);
        }
    }

    @FunctionalInterface
    private interface ControlPanelAction {
        void perform(ControlPanelListener listener);
    }
}