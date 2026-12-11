package imageEditor.formula;

public abstract class ColorChannel {

    public abstract int getInitialValue(
            EvaluationContext context);

    public abstract int getCurrentValue(
            EvaluationContext context);

    public abstract void setCurrentValue(
            EvaluationContext context,
            int value);
}