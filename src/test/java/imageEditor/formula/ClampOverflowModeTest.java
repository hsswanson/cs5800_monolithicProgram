package imageEditor.formula;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClampOverflowModeTest {
    @Test
    void clampsValueAbove255() {
        OverflowMode mode = new ClampOverflowMode();

        assertEquals(255, mode.handle(300));
    }

    @Test
    void clampsValueBelow0() {
        OverflowMode mode = new ClampOverflowMode();

        assertEquals(0, mode.handle(-20));
    }

    @Test
    void preservesValueWithinRange() {
        OverflowMode mode = new ClampOverflowMode();

        assertEquals(128, mode.handle(128));
    }

}