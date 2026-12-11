package imageEditor.ui;

import imageEditor.formula.*;
import imageEditor.symja.SymjaEvaluator;
import imageEditor.symja.SymjaFormulaTranslator;
import imageEditor.symja.FormulaTranslator;
import imageEditor.validation.RangeExpressionParser;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class FormulaRow extends JPanel {

    private Formula formula;
    private final FormulaListPanel parentPanel;
    private final ColorChannelFactory colorChannelFactory;
    private final FormulaTranslator formulaTranslator;
    private final RangeExpressionParser rangeParser;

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

        this(
                formula,
                parentPanel,
                new SymjaFormulaTranslator(
                        new SymjaEvaluator()
                ),
                new RangeExpressionParser()
        );
    }

    public FormulaRow(
            Formula formula,
            FormulaListPanel parentPanel,
            FormulaTranslator formulaTranslator,
            RangeExpressionParser rangeParser) {

        this.formula =
                Objects.requireNonNull(
                        formula,
                        "Formula cannot be null."
                );

        this.parentPanel =
                Objects.requireNonNull(
                        parentPanel,
                        "Parent formula panel cannot be null."
                );

        this.formulaTranslator =
                Objects.requireNonNull(
                        formulaTranslator,
                        "Formula translator cannot be null."
                );

        this.rangeParser =
                Objects.requireNonNull(
                        rangeParser,
                        "Range parser cannot be null."
                );

        this.colorChannelFactory =
                new ColorChannelFactory();

        this.expressionField =
                new JTextField(12);

        this.xRangeField =
                new JTextField(16);

        this.yRangeField =
                new JTextField(16);

        this.colorSelection =
                new JComboBox<>();

        this.clampButton =
                new JRadioButton("Clamp");

        this.moduloButton =
                new JRadioButton("Modulo 256");

        this.moveUpButton =
                new JButton("↑");

        this.moveDownButton =
                new JButton("↓");

        this.removeButton =
                new JButton("Remove");

        initializeControls();
        initializeLayout();
        initializeListeners();
        loadFormulaIntoFields();
    }

    private void initializeControls() {
        colorSelection.addItem(
                colorChannelFactory.createRedChannel()
        );

        colorSelection.addItem(
                colorChannelFactory.createGreenChannel()
        );

        colorSelection.addItem(
                colorChannelFactory.createBlueChannel()
        );

        ButtonGroup overflowGroup =
                new ButtonGroup();

        overflowGroup.add(clampButton);
        overflowGroup.add(moduloButton);

        clampButton.setSelected(true);
    }

    private void initializeLayout() {
        setLayout(new FlowLayout(FlowLayout.LEFT));

        add(new JLabel("Formula:"));
        add(expressionField);

        add(new JLabel("X:"));
        add(xRangeField);

        add(new JLabel("Y:"));
        add(yRangeField);

        add(new JLabel("Color:"));
        add(colorSelection);

        add(clampButton);
        add(moduloButton);

        add(moveUpButton);
        add(moveDownButton);
        add(removeButton);
    }

    private void initializeListeners() {
        expressionField.addActionListener(
                event -> notifyChanged()
        );

        xRangeField.addActionListener(
                event -> notifyChanged()
        );

        yRangeField.addActionListener(
                event -> notifyChanged()
        );

        colorSelection.addActionListener(
                event -> notifyChanged()
        );

        clampButton.addActionListener(
                event -> notifyChanged()
        );

        moduloButton.addActionListener(
                event -> notifyChanged()
        );

        moveUpButton.addActionListener(
                event -> moveUp()
        );

        moveDownButton.addActionListener(
                event -> moveDown()
        );

        removeButton.addActionListener(
                event -> remove()
        );
    }

    private void loadFormulaIntoFields() {
        expressionField.setText(
                formula.getExpressionText()
        );

        xRangeField.setText(
                formatRange(formula.getXRange())
        );

        yRangeField.setText(
                formatRange(formula.getYRange())
        );

        selectChannel(
                formula.getTargetChannel()
        );

        if (formula.getOverflowMode()
                instanceof ModuloOverflowMode) {

            moduloButton.setSelected(true);
        } else {
            clampButton.setSelected(true);
        }
    }

    public Formula updateFormulaFromFields() {
        CoordinateRange xRange =
                rangeParser.parse(
                        xRangeField.getText(),
                        "x"
                );

        CoordinateRange yRange =
                rangeParser.parse(
                        yRangeField.getText(),
                        "y"
                );

        ColorChannel selectedChannel =
                (ColorChannel)
                        colorSelection.getSelectedItem();

        OverflowMode selectedOverflowMode =
                moduloButton.isSelected()
                        ? new ModuloOverflowMode()
                        : new ClampOverflowMode();

        return new Formula(
                expressionField.getText(),
                selectedChannel,
                xRange,
                yRange,
                selectedOverflowMode,
                formulaTranslator
        );
    }

    public Formula getFormula() {
        return formula;
    }

    public void setFormula(Formula formula) {
        this.formula =
                Objects.requireNonNull(
                        formula,
                        "Formula cannot be null."
                );

        loadFormulaIntoFields();
        notifyChanged();
    }

    public void selectRedChannel() {
        colorSelection.setSelectedItem(
                findChannel(RedChannel.class)
        );

        notifyChanged();
    }

    public void selectGreenChannel() {
        colorSelection.setSelectedItem(
                findChannel(GreenChannel.class)
        );

        notifyChanged();
    }

    public void selectBlueChannel() {
        colorSelection.setSelectedItem(
                findChannel(BlueChannel.class)
        );

        notifyChanged();
    }

    public void selectClampMode() {
        clampButton.setSelected(true);
        notifyChanged();
    }

    public void selectModuloMode() {
        moduloButton.setSelected(true);
        notifyChanged();
    }

    public void moveUp() {
        parentPanel.moveRowUp(this);
    }

    public void moveDown() {
        parentPanel.moveRowDown(this);
    }

    public void remove() {
        parentPanel.removeRow(this);
    }

    public void notifyChanged() {
        try {
            formula =
                    updateFormulaFromFields();

            clearHighlight();
            parentPanel.formulaRowChanged(this);

        } catch (IllegalArgumentException exception) {
            setHighlighted(true);

            parentPanel.formulaRowBecameInvalid(
                    this,
                    exception.getMessage()
            );
        }
    }

    public void highlightInvalid() {
        highlighted = true;
        setBackground(
                new java.awt.Color(255, 220, 220)
        );
    }

    public void clearHighlight() {
        highlighted = false;
        setBackground(null);
    }

    public boolean isHighlighted() {
        return highlighted;
    }

    private void selectChannel(
            ColorChannel channel) {

        for (int i = 0;
             i < colorSelection.getItemCount();
             i++) {

            ColorChannel item =
                    colorSelection.getItemAt(i);

            if (item.getClass()
                    .equals(channel.getClass())) {

                colorSelection.setSelectedIndex(i);
                return;
            }
        }
    }

    private <T extends ColorChannel>
    ColorChannel findChannel(
            Class<T> channelClass) {

        for (int i = 0;
             i < colorSelection.getItemCount();
             i++) {

            ColorChannel channel =
                    colorSelection.getItemAt(i);

            if (channelClass.isInstance(channel)) {
                return channel;
            }
        }

        throw new IllegalStateException(
                "Requested color channel is unavailable."
        );
    }

    private String formatRange(
            CoordinateRange range) {

        String lowerExpression =
                range.getLowerBoundary()
                        .getExpression();

        String upperExpression =
                range.getUpperBoundary()
                        .getExpression();

        String lowerOperator =
                formatLowerOperator(
                        range.getLowerBoundary()
                                .getOperator()
                );

        String upperOperator =
                formatUpperOperator(
                        range.getUpperBoundary()
                                .getOperator()
                );

        return lowerExpression
                + " "
                + lowerOperator
                + " "
                + range.getCoordinateName()
                + " "
                + upperOperator
                + " "
                + upperExpression;
    }

    private String formatLowerOperator(
            ComparisonOperator operator) {

        return switch (operator) {
            case GREATER_THAN -> "<";
            case GREATER_THAN_OR_EQUAL -> "<=";
            default -> throw new IllegalArgumentException(
                    "Invalid lower-bound operator."
            );
        };
    }

    private String formatUpperOperator(
            ComparisonOperator operator) {

        return switch (operator) {
            case LESS_THAN -> "<";
            case LESS_THAN_OR_EQUAL -> "<=";
            default -> throw new IllegalArgumentException(
                    "Invalid upper-bound operator."
            );
        };
    }

    public void setHighlighted(boolean highlighted) {
        this.highlighted = highlighted;

        if (highlighted) {
            setBackground(Color.PINK);
        } else {
            setBackground(UIManager.getColor("Panel.background"));
        }

        repaint();
    }


}