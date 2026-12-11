package imageEditor.ui;

import imageEditor.formula.Formula;
import imageEditor.validation.ValidationResult;
import imageEditor.validation.ValidationTarget;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ControlPanel extends JPanel {

    private final FormulaListPanel formulaPanel;
    private final BackgroundControls backgroundControls;
    private final List<ControlPanelListener> controlListeners;

    private final JButton addFormulaButton;
    private final JButton saveButton;
    private final JLabel validationErrorLabel;

    private boolean saveEnabled;

    public ControlPanel(
            FormulaListPanel formulaPanel,
            BackgroundControls backgroundControls) {

        this.formulaPanel =
                Objects.requireNonNull(
                        formulaPanel,
                        "Formula panel cannot be null."
                );
        formulaPanel.setInvalidFormulaCallback(
                message -> setSaveEnabled(false)
        );

        this.backgroundControls =
                Objects.requireNonNull(
                        backgroundControls,
                        "Background controls cannot be null."
                );



        addFormulaButton = new JButton("Add Formula");
        saveButton = new JButton("Save Image");

        validationErrorLabel = new JLabel();
        validationErrorLabel.setForeground(Color.RED);
        validationErrorLabel.setVisible(false);

        this.controlListeners =
                new ArrayList<>();

        backgroundControls.addListener(
                new BackgroundControlsListener() {

                    @Override
                    public void backgroundCreationRequested(
                            int width,
                            int height,
                            Color color
                    ) {
                        notifyListeners(listener ->
                                listener.createBackgroundRequested(
                                        width,
                                        height,
                                        color
                                )
                        );
                    }

                    @Override
                    public void imageLoadRequested(File file) {
                        notifyListeners(listener ->
                                listener.loadImageRequested(file)
                        );
                    }
                }
        );



        buildLayout();
        registerButtonListeners();

        setSaveEnabled(false);
    }

    private void buildLayout() {
        setLayout(new BorderLayout(5, 5));

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(backgroundControls, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(addFormulaButton);
        buttonPanel.add(saveButton);

        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(formulaPanel, BorderLayout.CENTER);
        add(validationErrorLabel, BorderLayout.SOUTH);
    }

    private void registerButtonListeners() {
        addFormulaButton.addActionListener(event ->
                notifyListeners(
                        ControlPanelListener::addFormulaRequested
                )
        );

        saveButton.addActionListener(event ->
                requestSave()
        );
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
                ControlPanelListener::addFormulaRequested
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

        File outputFile = backgroundControls.chooseSaveFile();

        if (outputFile == null) {
            return;
        }

        notifyListeners(
                listener -> listener.saveImageRequested(outputFile)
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
        setSaveEnabled(false);
    }

    public void setSaveEnabled(boolean enabled) {
        saveEnabled = enabled;
        saveButton.setEnabled(enabled);
    }

    public boolean isSaveEnabled() {
        return saveEnabled;
    }

    public void showValidationError(ValidationResult result) {
        Objects.requireNonNull(
                result,
                "Validation result cannot be null."
        );

        validationErrorLabel.setText(result.getMessage());
        validationErrorLabel.setVisible(true);

        if (result.getTarget()
                == ValidationTarget.BACKGROUND_DIMENSIONS) {

            backgroundControls.showValidationError(result);
        } else {
            formulaPanel.highlightInvalidRows(
                    List.of(result)
            );
        }

        revalidate();
        repaint();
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