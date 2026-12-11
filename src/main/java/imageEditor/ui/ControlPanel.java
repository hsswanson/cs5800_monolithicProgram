package imageEditor.ui;

import imageEditor.formula.Formula;
import imageEditor.validation.ValidationResult;

import java.util.ArrayList;
import java.util.List;

public class ControlPanel {

    private final FormulaListPanel formulaPanel;
    private final BackgroundControls backgroundControls;
    private final List<ControlPanelListener> controlListeners;

    private boolean saveEnabled;

    public ControlPanel(
            FormulaListPanel formulaPanel,
            BackgroundControls backgroundControls) {

        this.formulaPanel = formulaPanel;
        this.backgroundControls = backgroundControls;
        this.controlListeners = new ArrayList<>();
        this.saveEnabled = false;
    }

    public void addControlListener(
            ControlPanelListener listener) {
        // TODO
    }

    public void addNewFormula() {
        // TODO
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

    public void requestPreviewUpdate() {
        // TODO
    }

    public void requestSave() {
        // TODO
    }

    public void highlightInvalidFormulas(
            List<ValidationResult> results) {
        // TODO
    }

    public void setSaveEnabled(boolean enabled) {
        this.saveEnabled = enabled;
    }

    public void showValidationError(
            ValidationResult result) {
        // TODO
    }
}