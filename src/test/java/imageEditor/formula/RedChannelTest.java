package imageEditor.formula;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RedChannelTest {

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
    void returnsInitialRedValue() {
        RedChannel channel = new RedChannel();
        EvaluationContext context = createContext();

        assertEquals(
                100,
                channel.getInitialValue(context)
        );
    }

    @Test
    void returnsCurrentRedValue() {
        RedChannel channel = new RedChannel();
        EvaluationContext context = createContext();

        assertEquals(
                100,
                channel.getCurrentValue(context)
        );
    }

    @Test
    void updatesCurrentRedValue() {
        RedChannel channel = new RedChannel();
        EvaluationContext context = createContext();

        channel.setCurrentValue(context, 200);

        assertEquals(
                200,
                channel.getCurrentValue(context)
        );

        assertEquals(
                100,
                channel.getInitialValue(context)
        );
    }

    @Test
    void rejectsNullContextWhenReadingInitialValue() {
        RedChannel channel = new RedChannel();

        assertThrows(
                NullPointerException.class,
                () -> channel.getInitialValue(null)
        );
    }

    @Test
    void rejectsNullContextWhenReadingCurrentValue() {
        RedChannel channel = new RedChannel();

        assertThrows(
                NullPointerException.class,
                () -> channel.getCurrentValue(null)
        );
    }

    @Test
    void rejectsNullContextWhenSettingCurrentValue() {
        RedChannel channel = new RedChannel();

        assertThrows(
                NullPointerException.class,
                () -> channel.setCurrentValue(null, 200)
        );
    }
}