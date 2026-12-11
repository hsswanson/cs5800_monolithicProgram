package imageEditor.formula;

import java.util.Objects;

public final class RedChannel
        extends ColorChannel {

    @Override
    public int getInitialValue(
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        return context.getInitialRed();
    }

    @Override
    public int getCurrentValue(
            EvaluationContext context) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        return context.getCurrentRed();
    }

    @Override
    public void setCurrentValue(
            EvaluationContext context,
            int value) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        context.setCurrentRed(value);
    }
}