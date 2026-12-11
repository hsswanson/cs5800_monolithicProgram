package imageEditor.model;

import imageEditor.formula.ClampOverflowMode;
import imageEditor.formula.ColorChannelFactory;
import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;
import imageEditor.formula.RangeBoundary;
import imageEditor.validation.ComparisonOperator;

public class FormulaFactory {

    private final ColorChannelFactory colorChannelFactory;

    public FormulaFactory(
            ColorChannelFactory colorChannelFactory) {
        this.colorChannelFactory = colorChannelFactory;
    }

    public Formula createDefaultFormula(
            int imageWidth,
            int imageHeight) {

        return null; // TODO
    }
}