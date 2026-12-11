package imageEditor.formula;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GreenChannelTest {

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
    void returnsInitialGreenValue() {
        GreenChannel channel = new GreenChannel();
        EvaluationContext context = createContext();

        assertEquals(
                120,
                channel.getInitialValue(context)
        );
    }

    @Test
    void returnsCurrentGreenValue() {
        GreenChannel channel = new GreenChannel();
        EvaluationContext context = createContext();

        assertEquals(
                120,
                channel.getCurrentValue(context)
        );
    }

    @Test
    void updatesCurrentGreenValue() {
        GreenChannel channel = new GreenChannel();
        EvaluationContext context = createContext();

        channel.setCurrentValue(context, 210);

        assertEquals(
                210,
                channel.getCurrentValue(context)
        );

        assertEquals(
                120,
                channel.getInitialValue(context)
        );
    }

    @Test
    void rejectsNullContextWhenReadingInitialValue() {
        GreenChannel channel = new GreenChannel();

        assertThrows(
                NullPointerException.class,
                () -> channel.getInitialValue(null)
        );
    }

    @Test
    void rejectsNullContextWhenReadingCurrentValue() {
        GreenChannel channel = new GreenChannel();

        assertThrows(
                NullPointerException.class,
                () -> channel.getCurrentValue(null)
        );
    }

    @Test
    void rejectsNullContextWhenSettingCurrentValue() {
        GreenChannel channel = new GreenChannel();

        assertThrows(
                NullPointerException.class,
                () -> channel.setCurrentValue(null, 210)
        );
    }
}