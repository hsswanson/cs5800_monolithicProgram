package imageEditor.formula;

public class Formula {

    private String expressionText;
    private ColorChannel targetChannel;
    private CoordinateRange xRange;
    private CoordinateRange yRange;
    private OverflowMode overflowMode;

    public Formula(
            String expressionText,
            ColorChannel targetChannel,
            CoordinateRange xRange,
            CoordinateRange yRange,
            OverflowMode overflowMode) {

        this.expressionText = expressionText;
        this.targetChannel = targetChannel;
        this.xRange = xRange;
        this.yRange = yRange;
        this.overflowMode = overflowMode;
    }

    public double evaluate(
            EvaluationContext context) {
        return 0.0; // TODO
    }

    public boolean isPixelInRange(
            EvaluationContext context) {
        return false; // TODO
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