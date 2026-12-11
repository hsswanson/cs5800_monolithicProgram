package imageEditor.formula;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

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

        // Current values initially match the original values.
        this.currentRed = initialRed;
        this.currentGreen = initialGreen;
        this.currentBlue = initialBlue;
    }

    public double getVariable(String name) {
        Objects.requireNonNull(name, "Variable name cannot be null.");

        return switch (name) {
            case "x" -> x;
            case "y" -> y;
            case "imageWidth" -> imageWidth;
            case "imageHeight" -> imageHeight;

            case "initialRed" -> initialRed;
            case "initialGreen" -> initialGreen;
            case "initialBlue" -> initialBlue;

            case "currentRed" -> currentRed;
            case "currentGreen" -> currentGreen;
            case "currentBlue" -> currentBlue;

            default -> throw new IllegalArgumentException(
                    "Unknown formula variable: " + name
            );
        };
    }

    public int getInitialValue(ColorChannel channel) {
        Objects.requireNonNull(channel, "Color channel cannot be null.");
        return channel.getInitialValue(this);
    }

    public int getCurrentValue(ColorChannel channel) {
        Objects.requireNonNull(channel, "Color channel cannot be null.");
        return channel.getCurrentValue(this);
    }

    public void setCurrentValue(
            ColorChannel channel,
            int value) {

        Objects.requireNonNull(channel, "Color channel cannot be null.");
        channel.setCurrentValue(this, value);
    }

    public Map<String, Double> getVariables() {
        Map<String, Double> variables = new HashMap<>();

        variables.put("x", (double) x);
        variables.put("y", (double) y);
        variables.put("imageWidth", (double) imageWidth);
        variables.put("imageHeight", (double) imageHeight);

        variables.put("initialRed", (double) initialRed);
        variables.put("initialGreen", (double) initialGreen);
        variables.put("initialBlue", (double) initialBlue);

        variables.put("currentRed", (double) currentRed);
        variables.put("currentGreen", (double) currentGreen);
        variables.put("currentBlue", (double) currentBlue);

        return Collections.unmodifiableMap(variables);
    }

    int getInitialRed() {
        return initialRed;
    }

    int getInitialGreen() {
        return initialGreen;
    }

    int getInitialBlue() {
        return initialBlue;
    }

    int getCurrentRed() {
        return currentRed;
    }

    int getCurrentGreen() {
        return currentGreen;
    }

    int getCurrentBlue() {
        return currentBlue;
    }

    void setCurrentRed(int value) {
        currentRed = value;
    }

    void setCurrentGreen(int value) {
        currentGreen = value;
    }

    void setCurrentBlue(int value) {
        currentBlue = value;
    }

}