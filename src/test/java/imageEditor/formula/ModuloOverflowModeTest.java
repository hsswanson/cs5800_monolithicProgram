package imageEditor.formula;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModuloOverflowModeTest {
    @Test
    void moduloValueAbove255() {
        OverflowMode mode = new ModuloOverflowMode();

        assertEquals(44, mode.handle(300));
    }

    @Test
    void moduloValueBelow0() {
        OverflowMode mode = new ModuloOverflowMode();

        assertEquals(236, mode.handle(-20));
    }

    @Test
    void preservesValueWithinRange() {
        OverflowMode mode = new ModuloOverflowMode();

        assertEquals(128, mode.handle(128));
    }

}