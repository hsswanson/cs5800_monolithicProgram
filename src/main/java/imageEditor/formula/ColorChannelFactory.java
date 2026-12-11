package imageEditor.formula;

public class ColorChannelFactory {

    public ColorChannel createRedChannel() {
        return new RedChannel();
    }

    public ColorChannel createGreenChannel() {
        return new GreenChannel();
    }

    public ColorChannel createBlueChannel() {
        return new BlueChannel();
    }
}