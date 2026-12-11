package imageEditor.formula;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class ColorChannelFactoryTest {

    private final ColorChannelFactory factory =
            new ColorChannelFactory();

    @Test
    void createsRedChannel() {
        assertInstanceOf(
                RedChannel.class,
                factory.createRedChannel()
        );
    }

    @Test
    void createsGreenChannel() {
        assertInstanceOf(
                GreenChannel.class,
                factory.createGreenChannel()
        );
    }

    @Test
    void createsBlueChannel() {
        assertInstanceOf(
                BlueChannel.class,
                factory.createBlueChannel()
        );
    }
}