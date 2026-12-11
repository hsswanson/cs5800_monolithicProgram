package imageEditor.formula;

import java.util.Objects;

public final class BlueChannel
        extends ColorChannel {

    @Override
    public int getInitialValue(
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        return context.getInitialBlue();
    }

    @Override
    public int getCurrentValue(
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        return context.getCurrentBlue();
    }

    @Override
    public void setCurrentValue(
            EvaluationContext context,
            int value) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        context.setCurrentBlue(value);
    }
}