package imageEditor.formula;

import java.util.HashMap;
import java.util.Map;

public class EvaluationContext {

    private final int x;
    private final int y;
    private final int imageWidth;
    private final int imageHeight;

    private final int initialRed;
    private final int initialGreen;
    private final int initialBlue;

    private int currentRed;
    private int currentGreen;
    private int currentBlue;

    public EvaluationContext(
            int x,
            int y,
            int imageWidth,
            int imageHeight,
            int initialRed,
            int initialGreen,
            int initialBlue) {

        this.x = x;
        this.y = y;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;

        this.initialRed = initialRed;
        this.initialGreen = initialGreen;
        this.initialBlue = initialBlue;

        this.currentRed = initialRed;
        this.currentGreen = initialGreen;
        this.currentBlue = initialBlue;
    }

    public double getVariable(String name) {
        return 0.0; // TODO
    }

    public int getInitialValue(
            ColorChannel channel) {
        return 0; // TODO
    }

    public int getCurrentValue(
            ColorChannel channel) {
        return 0; // TODO
    }

    public void setCurrentValue(
            ColorChannel channel,
            int value) {
        // TODO
    }

    public Map<String, Double> getVariables() {
        return new HashMap<>(); // TODO
    }
}