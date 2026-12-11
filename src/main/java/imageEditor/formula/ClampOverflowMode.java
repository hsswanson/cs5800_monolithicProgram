package imageEditor.formula;

public final class ClampOverflowMode
        extends OverflowMode {

    @Override
    public int handle(double value) {
        return (int) Math.max(0, Math.min(255, value));
    }
}