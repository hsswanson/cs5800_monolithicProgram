package imageEditor.formula;

import imageEditor.symja.FormulaTranslator;
import imageEditor.symja.TranslatedExpression;
import imageEditor.validation.ComparisonOperator;
import imageEditor.symja.SymjaEvaluator;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class FormulaEngineTest {

    @Test
    void appliesFormulaToTargetChannel() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "redFormula",
                                context -> 200.0
                        )
                );

        Formula formula =
                createFormula(
                        "redFormula",
                        new RedChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(
                        new Color(10, 20, 30)
                );

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of(formula)
                );

        Color result =
                new Color(
                        preview.getRGB(0, 0),
                        true
                );

        assertEquals(200, result.getRed());
        assertEquals(20, result.getGreen());
        assertEquals(30, result.getBlue());
    }

    @Test
    void appliesFormulasInListOrder() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "setRed",
                                context -> 100.0,

                                "increaseRed",
                                context ->
                                        context.getVariable(
                                                "currentRed"
                                        ) + 50.0
                        )
                );

        Formula firstFormula =
                createFormula(
                        "setRed",
                        new RedChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        Formula secondFormula =
                createFormula(
                        "increaseRed",
                        new RedChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(
                        new Color(10, 20, 30)
                );

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of(
                                firstFormula,
                                secondFormula
                        )
                );

        Color result =
                new Color(
                        preview.getRGB(0, 0),
                        true
                );

        assertEquals(150, result.getRed());
    }

    @Test
    void startsEachPreviewFromOriginalImage() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "increaseRed",
                                context ->
                                        context.getVariable(
                                                "currentRed"
                                        ) + 10.0
                        )
                );

        Formula formula =
                createFormula(
                        "increaseRed",
                        new RedChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(
                        new Color(10, 20, 30)
                );

        BufferedImage firstPreview =
                engine.applyFormulas(
                        original,
                        List.of(formula)
                );

        BufferedImage secondPreview =
                engine.applyFormulas(
                        original,
                        List.of(formula)
                );

        Color firstResult =
                new Color(
                        firstPreview.getRGB(0, 0),
                        true
                );

        Color secondResult =
                new Color(
                        secondPreview.getRGB(0, 0),
                        true
                );

        assertEquals(20, firstResult.getRed());
        assertEquals(20, secondResult.getRed());
    }

    @Test
    void skipsFormulaWhenPixelIsOutsideRange() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "redFormula",
                                context -> 200.0
                        )
                );

        Formula formula =
                new Formula(
                        "redFormula",
                        new RedChannel(),
                        new NeverValidRange(),
                        new AlwaysValidRange(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(
                        new Color(10, 20, 30)
                );

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of(formula)
                );

        Color result =
                new Color(
                        preview.getRGB(0, 0),
                        true
                );

        assertEquals(10, result.getRed());
        assertEquals(20, result.getGreen());
        assertEquals(30, result.getBlue());
    }

    @Test
    void appliesOverflowModeBeforeUpdatingChannel() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "largeValue",
                                context -> 300.0
                        )
                );

        Formula formula =
                createFormula(
                        "largeValue",
                        new RedChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(
                        new Color(10, 20, 30)
                );

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of(formula)
                );

        Color result =
                new Color(
                        preview.getRGB(0, 0),
                        true
                );

        assertEquals(255, result.getRed());
    }

    @Test
    void preservesOriginalAlpha() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "redFormula",
                                context -> 200.0
                        )
                );

        Formula formula =
                createFormula(
                        "redFormula",
                        new RedChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(
                        new Color(
                                10,
                                20,
                                30,
                                75
                        )
                );

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of(formula)
                );

        Color result =
                new Color(
                        preview.getRGB(0, 0),
                        true
                );

        assertEquals(75, result.getAlpha());
    }

    @Test
    void returnsSeparatePreviewImage() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "redFormula",
                                context -> 200.0
                        )
                );

        Formula formula =
                createFormula(
                        "redFormula",
                        new RedChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(
                        new Color(10, 20, 30)
                );

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of(formula)
                );

        assertNotSame(original, preview);

        Color originalColor =
                new Color(
                        original.getRGB(0, 0),
                        true
                );

        assertEquals(10, originalColor.getRed());
    }

    @Test
    void emptyFormulaListProducesUnchangedCopy() {
        FormulaTranslator translator =
                new FunctionTranslator(Map.of());

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(new Color(10, 20, 30));

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of()
                );

        assertNotSame(original, preview);

        assertEquals(
                original.getRGB(0, 0),
                preview.getRGB(0, 0)
        );
    }

    @Test
    void formulaCanModifyOnlyGreenChannel() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "greenFormula",
                                context -> 210.0
                        )
                );

        Formula formula =
                createFormula(
                        "greenFormula",
                        new GreenChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(new Color(10, 20, 30));

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of(formula)
                );

        Color result =
                new Color(
                        preview.getRGB(0, 0),
                        true
                );

        assertEquals(10, result.getRed());
        assertEquals(210, result.getGreen());
        assertEquals(30, result.getBlue());
    }

    @Test
    void formulaCanModifyOnlyBlueChannel() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "blueFormula",
                                context -> 220.0
                        )
                );

        Formula formula =
                createFormula(
                        "blueFormula",
                        new BlueChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(new Color(10, 20, 30));

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of(formula)
                );

        Color result =
                new Color(
                        preview.getRGB(0, 0),
                        true
                );

        assertEquals(10, result.getRed());
        assertEquals(20, result.getGreen());
        assertEquals(220, result.getBlue());
    }
    @Test
    void formulaUsesCoordinatesForEachPixel() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "coordinateFormula",
                                context ->
                                        context.getVariable("x")
                                                * 10
                                                + context.getVariable("y")
                        )
                );

        Formula formula =
                createFormula(
                        "coordinateFormula",
                        new RedChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(
                        2,
                        2,
                        new Color(0, 0, 0)
                );

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of(formula)
                );

        assertEquals(
                0,
                new Color(preview.getRGB(0, 0), true)
                        .getRed()
        );

        assertEquals(
                10,
                new Color(preview.getRGB(1, 0), true)
                        .getRed()
        );

        assertEquals(
                1,
                new Color(preview.getRGB(0, 1), true)
                        .getRed()
        );

        assertEquals(
                11,
                new Color(preview.getRGB(1, 1), true)
                        .getRed()
        );
    }
    @Test
    void formulasAreAppliedInListOrderAcrossChannels() {
        FormulaTranslator translator =
                new FunctionTranslator(
                        Map.of(
                                "setRed",
                                context -> 100.0,

                                "greenBasedOnRed",
                                context ->
                                        context.getVariable(
                                                "currentRed"
                                        ) + 25.0
                        )
                );

        Formula redFormula =
                createFormula(
                        "setRed",
                        new RedChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        Formula greenFormula =
                createFormula(
                        "greenBasedOnRed",
                        new GreenChannel(),
                        new ClampOverflowMode(),
                        translator
                );

        FormulaEngine engine =
                new FormulaEngine(translator);

        BufferedImage original =
                createImage(new Color(10, 20, 30));

        BufferedImage preview =
                engine.applyFormulas(
                        original,
                        List.of(
                                redFormula,
                                greenFormula
                        )
                );

        Color result =
                new Color(
                        preview.getRGB(0, 0),
                        true
                );

        assertEquals(100, result.getRed());
        assertEquals(125, result.getGreen());
        assertEquals(30, result.getBlue());
    }

    private Formula createFormula(
            String expression,
            ColorChannel channel,
            OverflowMode overflowMode,
            FormulaTranslator translator) {

        return new Formula(
                expression,
                channel,
                new AlwaysValidRange(),
                new AlwaysValidRange(),
                overflowMode,
                translator
        );
    }

    private BufferedImage createImage(Color color) {
        BufferedImage image =
                new BufferedImage(
                        1,
                        1,
                        BufferedImage.TYPE_INT_ARGB
                );

        image.setRGB(
                0,
                0,
                color.getRGB()
        );

        return image;
    }
    private BufferedImage createImage(
            int width,
            int height,
            Color color) {

        BufferedImage image =
                new BufferedImage(
                        width,
                        height,
                        BufferedImage.TYPE_INT_ARGB
                );

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(
                        x,
                        y,
                        color.getRGB()
                );
            }
        }

        return image;
    }

    private static class FunctionTranslator
            implements FormulaTranslator {

        private final Map<
                String,
                Function<EvaluationContext, Double>
                > functions;

        private FunctionTranslator(
                Map<
                        String,
                        Function<EvaluationContext, Double>
                        > functions) {

            this.functions =
                    new HashMap<>(functions);
        }

        @Override
        public TranslatedExpression translate(
                String expression) {

            Function<
                    EvaluationContext,
                    Double
                    > function =
                    functions.get(expression);

            return new TranslatedExpression(expression, new SymjaEvaluator()) {
                @Override
                public double evaluate(
                        EvaluationContext context) {

                    return function.apply(context);
                }
            };
        }

        @Override
        public boolean isValid(
                String expression) {

            return functions.containsKey(expression);
        }
    }

    private static class AlwaysValidRange
            extends CoordinateRange {

        private AlwaysValidRange() {
            super(
                    "coordinate",
                    new RangeBoundary(
                            "0",
                            ComparisonOperator
                                    .GREATER_THAN_OR_EQUAL
                    ),
                    new RangeBoundary(
                            "imageWidth",
                            ComparisonOperator
                                    .LESS_THAN
                    )
            );
        }

        @Override
        public boolean contains(
                double value,
                EvaluationContext context) {

            return true;
        }
    }

    private static class NeverValidRange
            extends CoordinateRange {

        private NeverValidRange() {
            super(
                    "coordinate",
                    new RangeBoundary(
                            "0",
                            ComparisonOperator
                                    .GREATER_THAN_OR_EQUAL
                    ),
                    new RangeBoundary(
                            "imageWidth",
                            ComparisonOperator
                                    .LESS_THAN
                    )
            );
        }

        @Override
        public boolean contains(
                double value,
                EvaluationContext context) {

            return false;
        }
    }
}