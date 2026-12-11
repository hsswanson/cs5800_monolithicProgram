package imageEditor.formula;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BlueChannelTest {

    private EvaluationContext createContext() {
        return new EvaluationContext(
                10,
                20,
                800,
                600,
                100,
                120,
                140
        );
    }

    @Test
    void returnsInitialBlueValue() {
        BlueChannel channel = new BlueChannel();
        EvaluationContext context = createContext();

        assertEquals(
                140,
                channel.getInitialValue(context)
        );
    }

    @Test
    void returnsCurrentBlueValue() {
        BlueChannel channel = new BlueChannel();
        EvaluationContext context = createContext();

        assertEquals(
                140,
                channel.getCurrentValue(context)
        );
    }

    @Test
    void updatesCurrentBlueValue() {
        BlueChannel channel = new BlueChannel();
        EvaluationContext context = createContext();

        channel.setCurrentValue(context, 220);

        assertEquals(
                220,
                channel.getCurrentValue(context)
        );

        assertEquals(
                140,
                channel.getInitialValue(context)
        );
    }

    @Test
    void rejectsNullContextWhenReadingInitialValue() {
        BlueChannel channel = new BlueChannel();

        assertThrows(
                NullPointerException.class,
                () -> channel.getInitialValue(null)
        );
    }

    @Test
    void rejectsNullContextWhenReadingCurrentValue() {
        BlueChannel channel = new BlueChannel();

        assertThrows(
                NullPointerException.class,
                () -> channel.getCurrentValue(null)
        );
    }

    @Test
    void rejectsNullContextWhenSettingCurrentValue() {
        BlueChannel channel = new BlueChannel();

        assertThrows(
                NullPointerException.class,
                () -> channel.setCurrentValue(null, 220)
        );
    }
}