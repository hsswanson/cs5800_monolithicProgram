package imageEditor.formula;

import java.util.Objects;

public final class GreenChannel
        extends ColorChannel {

    @Override
    public int getInitialValue(
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        return context.getInitialGreen();
    }

    @Override
    public int getCurrentValue(
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        return context.getCurrentGreen();
    }

    @Override
    public void setCurrentValue(
            EvaluationContext context,
            int value) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        context.setCurrentGreen(value);
    }
}