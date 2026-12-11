package imageEditor.formula;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EvaluationContextTest {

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
    void currentValuesInitiallyMatchInitialValues() {
        EvaluationContext context = createContext();

        Map<String, Double> variables =
                context.getVariables();

        assertEquals(100.0, variables.get("currentRed"));
        assertEquals(120.0, variables.get("currentGreen"));
        assertEquals(140.0, variables.get("currentBlue"));
    }

    @Test
    void returnsCoordinateVariables() {
        EvaluationContext context = createContext();

        assertEquals(10.0, context.getVariable("x"));
        assertEquals(20.0, context.getVariable("y"));
    }

    @Test
    void returnsImageDimensionVariables() {
        EvaluationContext context = createContext();

        assertEquals(
                800.0,
                context.getVariable("imageWidth")
        );

        assertEquals(
                600.0,
                context.getVariable("imageHeight")
        );
    }

    @Test
    void returnsInitialRgbVariables() {
        EvaluationContext context = createContext();

        assertEquals(
                100.0,
                context.getVariable("initialRed")
        );

        assertEquals(
                120.0,
                context.getVariable("initialGreen")
        );

        assertEquals(
                140.0,
                context.getVariable("initialBlue")
        );
    }

    @Test
    void returnsCurrentRgbVariables() {
        EvaluationContext context = createContext();

        assertEquals(
                100.0,
                context.getVariable("currentRed")
        );

        assertEquals(
                120.0,
                context.getVariable("currentGreen")
        );

        assertEquals(
                140.0,
                context.getVariable("currentBlue")
        );
    }

    @Test
    void unknownVariableThrowsException() {
        EvaluationContext context = createContext();

        assertThrows(
                IllegalArgumentException.class,
                () -> context.getVariable("unknownVariable")
        );
    }

    @Test
    void variablesMapCannotBeModified() {
        EvaluationContext context = createContext();

        Map<String, Double> variables =
                context.getVariables();

        assertThrows(
                UnsupportedOperationException.class,
                () -> variables.put("x", 999.0)
        );
    }
}