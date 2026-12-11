package imageEditor.model;

import imageEditor.formula.ClampOverflowMode;
import imageEditor.formula.ColorChannelFactory;
import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;
import imageEditor.formula.RangeBoundary;
import imageEditor.symja.FormulaTranslator;
import imageEditor.validation.ComparisonOperator;

import java.util.Objects;

public class FormulaFactory {

    private final ColorChannelFactory colorChannelFactory;
    private final FormulaTranslator formulaTranslator;

    public FormulaFactory(
            ColorChannelFactory colorChannelFactory,
            FormulaTranslator formulaTranslator) {

        this.colorChannelFactory =
                Objects.requireNonNull(
                        colorChannelFactory,
                        "Color channel factory cannot be null."
                );

        this.formulaTranslator =
                Objects.requireNonNull(
                        formulaTranslator,
                        "Formula translator cannot be null."
                );
    }

    public Formula createDefaultFormula(
            int imageWidth,
            int imageHeight) {

        CoordinateRange xRange =
                new CoordinateRange(
                        "x",
                        new RangeBoundary(
                                "0",
                                ComparisonOperator
                                        .GREATER_THAN_OR_EQUAL,
                                formulaTranslator
                        ),
                        new RangeBoundary(
                                "imageWidth",
                                ComparisonOperator.LESS_THAN,
                                formulaTranslator
                        )
                );

        CoordinateRange yRange =
                new CoordinateRange(
                        "y",
                        new RangeBoundary(
                                "0",
                                ComparisonOperator
                                        .GREATER_THAN_OR_EQUAL,
                                formulaTranslator
                        ),
                        new RangeBoundary(
                                "imageHeight",
                                ComparisonOperator.LESS_THAN,
                                formulaTranslator
                        )
                );

        return new Formula(
                "",
                colorChannelFactory.createRedChannel(),
                xRange,
                yRange,
                new ClampOverflowMode(),
                formulaTranslator
        );
    }
}