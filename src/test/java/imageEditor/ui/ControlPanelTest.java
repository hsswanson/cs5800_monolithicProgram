package imageEditor.ui;

import imageEditor.formula.ClampOverflowMode;
import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;
import imageEditor.formula.RangeBoundary;
import imageEditor.formula.RedChannel;
import imageEditor.symja.FormulaTranslator;
import imageEditor.symja.TranslatedExpression;
import imageEditor.formula.ComparisonOperator;
import imageEditor.formula.ColorChannelFactory;
import imageEditor.formula.FormulaFactory;
import imageEditor.symja.SymjaEvaluator;
import imageEditor.symja.SymjaFormulaTranslator;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Color;
import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControlPanelTest {

    @Test
    void forwardsAddFormulaRequest() {
        RecordingControlListener listener =
                new RecordingControlListener();

        ControlPanel panel =
                createPanel();

        panel.addControlListener(listener);
        panel.addNewFormula();

        assertTrue(listener.addFormulaRequested);
    }

    @Test
    void forwardsRemoveFormulaRequest() {
        RecordingControlListener listener =
                new RecordingControlListener();

        ControlPanel panel =
                createPanel();

        panel.addControlListener(listener);
        panel.removeFormula(3);

        assertEquals(3, listener.removedIndex);
    }

    @Test
    void forwardsReorderFormulaRequest() {
        RecordingControlListener listener =
                new RecordingControlListener();

        ControlPanel panel =
                createPanel();

        panel.addControlListener(listener);
        panel.reorderFormula(1, 4);

        assertEquals(1, listener.oldIndex);
        assertEquals(4, listener.newIndex);
    }

    @Test
    void forwardsReplaceFormulaRequest() {
        RecordingControlListener listener =
                new RecordingControlListener();

        ControlPanel panel =
                createPanel();

        Formula formula =
                createFormula("replacement");

        panel.addControlListener(listener);
        panel.replaceFormula(2, formula);

        assertEquals(2, listener.replacedIndex);
        assertEquals(
                formula,
                listener.replacement
        );
    }

    @Test
    void doesNotSaveWhenSavingIsDisabled() {
        RecordingControlListener listener =
                new RecordingControlListener();

        TestBackgroundControls controls =
                new TestBackgroundControls(
                        new File("output.png")
                );

        ControlPanel panel =
                new ControlPanel(
                        new RecordingFormulaListPanel(),
                        controls
                );

        panel.addControlListener(listener);
        panel.requestSave();

        assertFalse(listener.saveRequested);
    }

    @Test
    void forwardsSaveRequestWhenSavingIsEnabled() {
        RecordingControlListener listener =
                new RecordingControlListener();

        File file =
                new File("output.png");

        TestBackgroundControls controls =
                new TestBackgroundControls(file);

        ControlPanel panel =
                new ControlPanel(
                        new RecordingFormulaListPanel(),
                        controls
                );

        panel.addControlListener(listener);
        panel.setSaveEnabled(true);
        panel.requestSave();

        assertTrue(listener.saveRequested);
        assertEquals(file, listener.savedFile);
    }

    @Test
    void previewUpdateNotifiesFormulaPanel() {
        RecordingFormulaListPanel formulaPanel =
                new RecordingFormulaListPanel();

        ControlPanel panel =
                new ControlPanel(
                        formulaPanel,
                        new TestBackgroundControls(null)
                );

        panel.requestPreviewUpdate();

        assertTrue(
                formulaPanel.formulaChangesNotified
        );
    }

    @Test
    void saveEnabledStateCanBeChanged() {
        ControlPanel panel =
                createPanel();

        assertFalse(panel.isSaveEnabled());

        panel.setSaveEnabled(true);

        assertTrue(panel.isSaveEnabled());

        panel.setSaveEnabled(false);

        assertFalse(panel.isSaveEnabled());
    }

    @Test
    void forwardsFormulaChangeListenerRegistration() {
        RecordingFormulaChangeListener listener =
                new RecordingFormulaChangeListener();

        RecordingFormulaListPanel formulaPanel =
                new RecordingFormulaListPanel();

        ControlPanel panel =
                new ControlPanel(
                        formulaPanel,
                        new TestBackgroundControls(null)
                );

        panel.addFormulaChangeListener(listener);

        assertEquals(
                listener,
                formulaPanel.registeredListener
        );
    }

    @Test
    void controlPanelIsSwingPanel() {
        ControlPanel controlPanel = createControlPanel();

        assertTrue(controlPanel instanceof javax.swing.JPanel);
    }

    @Test
    void containsAddFormulaButton() {
        ControlPanel controlPanel = createControlPanel();

        JButton button = findButton(
                controlPanel,
                "Add Formula"
        );

        assertNotNull(button);
    }

    @Test
    void containsSaveImageButton() {
        ControlPanel controlPanel = createControlPanel();

        JButton button = findButton(
                controlPanel,
                "Save Image"
        );

        assertNotNull(button);
    }
    @Test
    void saveButtonStartsDisabled() {
        ControlPanel controlPanel = createControlPanel();

        JButton saveButton = findButton(
                controlPanel,
                "Save Image"
        );

        assertNotNull(saveButton);
        assertFalse(saveButton.isEnabled());
    }

    @Test
    void setSaveEnabledUpdatesSaveButton() {
        ControlPanel controlPanel = createControlPanel();

        JButton saveButton = findButton(
                controlPanel,
                "Save Image"
        );

        controlPanel.setSaveEnabled(true);

        assertTrue(saveButton.isEnabled());

        controlPanel.setSaveEnabled(false);

        assertFalse(saveButton.isEnabled());
    }

    @Test
    void invalidFormulaDisablesSaving() {
        FormulaListPanel formulaPanel =
                new FormulaListPanel();

        ControlPanel controlPanel =
                new ControlPanel(
                        formulaPanel,
                        new BackgroundControls()
                );

        SymjaFormulaTranslator translator =
                new SymjaFormulaTranslator(
                        new SymjaEvaluator()
                );

        FormulaFactory formulaFactory =
                new FormulaFactory(
                        new ColorChannelFactory(),
                        translator
                );

        formulaPanel.addNewFormula(
                formulaFactory.createDefaultFormula(
                        100,
                        100
                )
        );

        controlPanel.setSaveEnabled(true);

        FormulaRow row =
                (FormulaRow) formulaPanel.getComponent(0);

        formulaPanel.formulaRowBecameInvalid(
                row,
                "Invalid formula"
        );

        assertFalse(controlPanel.isSaveEnabled());
    }

    private ControlPanel createPanel() {
        return new ControlPanel(
                new RecordingFormulaListPanel(),
                new TestBackgroundControls(null)
        );
    }

    private Formula createFormula(
            String expression) {

        return new Formula(
                expression,
                new RedChannel(),
                new AlwaysValidRange(),
                new AlwaysValidRange(),
                new ClampOverflowMode(),
                new StubFormulaTranslator()
        );
    }

    private static class RecordingControlListener
            implements ControlPanelListener {

        private boolean addFormulaRequested;
        private int removedIndex = -1;
        private int oldIndex = -1;
        private int newIndex = -1;
        private int replacedIndex = -1;
        private Formula replacement;
        private boolean saveRequested;
        private File savedFile;

        @Override
        public void createBackgroundRequested(
                int width,
                int height,
                Color color) {
        }

        @Override
        public void loadImageRequested(File file) {
        }

        @Override
        public void addFormulaRequested() {
            addFormulaRequested = true;
        }

        @Override
        public void removeFormulaRequested(
                int index) {
            removedIndex = index;
        }

        @Override
        public void reorderFormulaRequested(
                int oldIndex,
                int newIndex) {
            this.oldIndex = oldIndex;
            this.newIndex = newIndex;
        }

        @Override
        public void replaceFormulaRequested(
                int index,
                Formula formula) {
            replacedIndex = index;
            replacement = formula;
        }

        @Override
        public void saveImageRequested(File file) {
            saveRequested = true;
            savedFile = file;
        }
    }

    private static class RecordingFormulaListPanel
            extends FormulaListPanel {

        private boolean formulaChangesNotified;
        private FormulaChangeListener registeredListener;

        @Override
        public void notifyFormulaChanges() {
            formulaChangesNotified = true;
        }

        @Override
        public void addChangeListener(
                FormulaChangeListener listener) {
            registeredListener = listener;
        }
    }

    private static class RecordingFormulaChangeListener
            implements FormulaChangeListener {

        @Override
        public void formulasChanged(
                List<Formula> formulas) {
        }
    }

    private static class TestBackgroundControls
            extends BackgroundControls {

        private final File saveFile;

        private TestBackgroundControls(File saveFile) {
            this.saveFile = saveFile;
        }

        @Override
        public File chooseSaveFile() {
            return saveFile;
        }
    }

    private static class AlwaysValidRange
            extends CoordinateRange {

        private AlwaysValidRange() {
            super(
                    "coordinate",
                    new RangeBoundary(
                            "0",
                            ComparisonOperator
                                    .GREATER_THAN_OR_EQUAL
                    ),
                    new RangeBoundary(
                            "imageWidth",
                            ComparisonOperator.LESS_THAN
                    )
            );
        }

        @Override
        public boolean contains(
                double value,
                imageEditor.formula
                        .EvaluationContext context) {
            return true;
        }
    }

    private static class StubFormulaTranslator
            implements FormulaTranslator {

        @Override
        public TranslatedExpression translate(
                String expression) {
            return null;
        }

        @Override
        public boolean isValid(
                String expression) {
            return true;
        }
    }

    private JButton findButton(
            Container container,
            String text
    ) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton button
                    && text.equals(button.getText())) {
                return button;
            }

            if (component instanceof Container child) {
                JButton result = findButton(child, text);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    private ControlPanel createControlPanel() {
        return new ControlPanel(
                new FormulaListPanel(),
                new BackgroundControls()
        );
    }
}