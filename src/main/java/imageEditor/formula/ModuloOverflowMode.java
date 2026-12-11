package imageEditor.formula;

public final class ModuloOverflowMode
        extends OverflowMode {

    @Override
    public int handle(double value) {
        return Math.floorMod((int) value, 256);
    }
}