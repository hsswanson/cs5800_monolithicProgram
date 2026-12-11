package imageEditor.ui;

import imageEditor.formula.*;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

public class FormulaRow {

    private Formula formula;
    private final FormulaListPanel parentPanel;
    private final ColorChannelFactory colorChannelFactory;

    private final JTextField expressionField;
    private final JTextField xRangeField;
    private final JTextField yRangeField;

    private final JComboBox<ColorChannel> colorSelection;

    private final JRadioButton clampButton;
    private final JRadioButton moduloButton;

    private final JButton moveUpButton;
    private final JButton moveDownButton;
    private final JButton removeButton;

    private boolean highlighted;

    public FormulaRow(
            Formula formula,
            FormulaListPanel parentPanel) {

        this.formula = formula;
        this.parentPanel = parentPanel;
        this.colorChannelFactory = new ColorChannelFactory();

        this.expressionField = new JTextField();
        this.xRangeField = new JTextField();
        this.yRangeField = new JTextField();

        this.colorSelection =
                new JComboBox<>();

        this.clampButton =
                new JRadioButton();

        this.moduloButton =
                new JRadioButton();

        this.moveUpButton =
                new JButton();

        this.moveDownButton =
                new JButton();

        this.removeButton =
                new JButton();
    }

    public Formula updateFormulaFromFields() {
        return null; // TODO
    }

    public Formula getFormula() {
        return formula;
    }

    public void setFormula(Formula formula) {
        this.formula = formula;
        notifyChanged();
    }

    public void selectRedChannel() {
        // TODO
    }

    public void selectGreenChannel() {
        // TODO
    }

    public void selectBlueChannel() {
        // TODO
    }

    public void selectClampMode() {
        // TODO
    }

    public void selectModuloMode() {
        // TODO
    }

    public void moveUp() {
        // TODO
    }

    public void moveDown() {
        // TODO
    }

    public void remove() {
        // TODO
    }

    public void notifyChanged() {
        parentPanel.formulaRowChanged(this);
    }

    public void highlightInvalid() {
        highlighted = true;
    }

    public void clearHighlight() {
        highlighted = false;
    }
}