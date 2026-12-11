package imageEditor.formula;

import imageEditor.symja.FormulaTranslator;
import imageEditor.symja.TranslatedExpression;

import java.util.Objects;

public class Formula {

    private final String expressionText;
    private final ColorChannel targetChannel;
    private final CoordinateRange xRange;
    private final CoordinateRange yRange;
    private final OverflowMode overflowMode;
    private final FormulaTranslator formulaTranslator;

    private TranslatedExpression translatedExpression;

    public Formula(
            String expressionText,
            ColorChannel targetChannel,
            CoordinateRange xRange,
            CoordinateRange yRange,
            OverflowMode overflowMode,
            FormulaTranslator formulaTranslator) {

        this.expressionText = Objects.requireNonNull(
                expressionText,
                "Expression text cannot be null."
        );

        this.targetChannel = Objects.requireNonNull(
                targetChannel,
                "Target channel cannot be null."
        );

        this.xRange = Objects.requireNonNull(
                xRange,
                "X range cannot be null."
        );

        this.yRange = Objects.requireNonNull(
                yRange,
                "Y range cannot be null."
        );

        this.overflowMode = Objects.requireNonNull(
                overflowMode,
                "Overflow mode cannot be null."
        );

        this.formulaTranslator = Objects.requireNonNull(
                formulaTranslator,
                "Formula translator cannot be null."
        );
    }

    public double evaluate(
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        if (translatedExpression == null) {
            translatedExpression =
                    formulaTranslator.translate(expressionText);
        }

        return translatedExpression.evaluate(context);
    }

    public boolean isPixelInRange(
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        double x =
                context.getVariable("x");

        double y =
                context.getVariable("y");

        return xRange.contains(x, context)
                && yRange.contains(y, context);
    }

    public String getExpressionText() {
        return expressionText;
    }

    public ColorChannel getTargetChannel() {
        return targetChannel;
    }

    public CoordinateRange getXRange() {
        return xRange;
    }

    public CoordinateRange getYRange() {
        return yRange;
    }

    public OverflowMode getOverflowMode() {
        return overflowMode;
    }


}