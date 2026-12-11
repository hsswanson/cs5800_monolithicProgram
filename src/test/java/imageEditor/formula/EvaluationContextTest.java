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

    //dependent tests start here
    @Test
    void getsInitialValuesPolymorphically() {
        EvaluationContext context = createContext();

        assertEquals(
                100,
                context.getInitialValue(new RedChannel())
        );

        assertEquals(
                120,
                context.getInitialValue(new GreenChannel())
        );

        assertEquals(
                140,
                context.getInitialValue(new BlueChannel())
        );
    }

    @Test
    void getsCurrentValuesPolymorphically() {
        EvaluationContext context = createContext();

        assertEquals(
                100,
                context.getCurrentValue(new RedChannel())
        );

        assertEquals(
                120,
                context.getCurrentValue(new GreenChannel())
        );

        assertEquals(
                140,
                context.getCurrentValue(new BlueChannel())
        );
    }

    @Test
    void setsCurrentRedPolymorphically() {
        EvaluationContext context = createContext();

        context.setCurrentValue(
                new RedChannel(),
                200
        );

        assertEquals(
                200,
                context.getCurrentValue(new RedChannel())
        );

        assertEquals(
                100,
                context.getInitialValue(new RedChannel())
        );

        assertEquals(
                120,
                context.getCurrentValue(new GreenChannel())
        );

        assertEquals(
                140,
                context.getCurrentValue(new BlueChannel())
        );
    }

    @Test
    void setsCurrentGreenPolymorphically() {
        EvaluationContext context = createContext();

        context.setCurrentValue(
                new GreenChannel(),
                210
        );

        assertEquals(
                210,
                context.getCurrentValue(new GreenChannel())
        );

        assertEquals(
                120,
                context.getInitialValue(new GreenChannel())
        );

        assertEquals(
                100,
                context.getCurrentValue(new RedChannel())
        );

        assertEquals(
                140,
                context.getCurrentValue(new BlueChannel())
        );
    }

    @Test
    void setsCurrentBluePolymorphically() {
        EvaluationContext context = createContext();

        context.setCurrentValue(
                new BlueChannel(),
                220
        );

        assertEquals(
                220,
                context.getCurrentValue(new BlueChannel())
        );

        assertEquals(
                140,
                context.getInitialValue(new BlueChannel())
        );

        assertEquals(
                100,
                context.getCurrentValue(new RedChannel())
        );

        assertEquals(
                120,
                context.getCurrentValue(new GreenChannel())
        );
    }

    @Test
    void changingCurrentValueDoesNotChangeInitialValue() {
        EvaluationContext context = createContext();

        context.setCurrentValue(
                new RedChannel(),
                255
        );

        context.setCurrentValue(
                new GreenChannel(),
                0
        );

        context.setCurrentValue(
                new BlueChannel(),
                75
        );

        assertEquals(
                100,
                context.getInitialValue(new RedChannel())
        );

        assertEquals(
                120,
                context.getInitialValue(new GreenChannel())
        );

        assertEquals(
                140,
                context.getInitialValue(new BlueChannel())
        );
    }

    @Test
    void variablesMapReflectsUpdatedCurrentValues() {
        EvaluationContext context = createContext();

        context.setCurrentValue(
                new RedChannel(),
                200
        );

        context.setCurrentValue(
                new GreenChannel(),
                210
        );

        context.setCurrentValue(
                new BlueChannel(),
                220
        );

        Map<String, Double> variables =
                context.getVariables();

        assertEquals(
                200.0,
                variables.get("currentRed")
        );

        assertEquals(
                210.0,
                variables.get("currentGreen")
        );

        assertEquals(
                220.0,
                variables.get("currentBlue")
        );

        assertEquals(
                100.0,
                variables.get("initialRed")
        );
    }

    @Test
    void rejectsNullChannelWhenGettingInitialValue() {
        EvaluationContext context = createContext();

        assertThrows(
                NullPointerException.class,
                () -> context.getInitialValue(null)
        );
    }

    @Test
    void rejectsNullChannelWhenGettingCurrentValue() {
        EvaluationContext context = createContext();

        assertThrows(
                NullPointerException.class,
                () -> context.getCurrentValue(null)
        );
    }

    @Test
    void rejectsNullChannelWhenSettingCurrentValue() {
        EvaluationContext context = createContext();

        assertThrows(
                NullPointerException.class,
                () -> context.setCurrentValue(null, 200)
        );
    }

}