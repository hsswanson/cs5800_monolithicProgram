package imageEditor.model;

import imageEditor.formula.ClampOverflowMode;
import imageEditor.formula.ColorChannel;
import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;
import imageEditor.formula.RangeBoundary;
import imageEditor.formula.RedChannel;
import imageEditor.symja.FormulaTranslator;
import imageEditor.symja.TranslatedExpression;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageModelTest {

    @Test
    void createsBackgroundWithRequestedDimensionsAndColor() {
        ImageModel model = new ImageModel();

        model.createBackground(
                800,
                600,
                Color.BLUE
        );

        assertEquals(800, model.getImageWidth());
        assertEquals(600, model.getImageHeight());

        Color pixel =
                new Color(
                        model.getOriginalImage()
                                .getRGB(0, 0),
                        true
                );

        assertEquals(Color.BLUE.getRed(), pixel.getRed());
        assertEquals(Color.BLUE.getGreen(), pixel.getGreen());
        assertEquals(Color.BLUE.getBlue(), pixel.getBlue());
    }

    @Test
    void creatingBackgroundInitializesPreview() {
        ImageModel model = new ImageModel();

        model.createBackground(
                10,
                20,
                Color.RED
        );

        assertEquals(
                model.getOriginalImage().getRGB(0, 0),
                model.getPreviewImage().getRGB(0, 0)
        );

        assertFalse(
                model.getOriginalImage()
                        == model.getPreviewImage()
        );
    }

    @Test
    void rejectsInvalidBackgroundDimensions() {
        ImageModel model = new ImageModel();

        assertThrows(
                IllegalArgumentException.class,
                () -> model.createBackground(
                        0,
                        100,
                        Color.WHITE
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> model.createBackground(
                        100,
                        -1,
                        Color.WHITE
                )
        );
    }

    @Test
    void setsOriginalImageAndInitializesPreview() {
        ImageModel model = new ImageModel();

        BufferedImage image =
                createImage(
                        20,
                        30,
                        Color.GREEN
                );

        model.setOriginalImage(image);

        assertSame(
                image,
                model.getOriginalImage()
        );

        assertEquals(
                image.getRGB(0, 0),
                model.getPreviewImage().getRGB(0, 0)
        );
    }

    @Test
    void updatesPreviewWithoutChangingOriginalImage() {
        ImageModel model = new ImageModel();

        model.createBackground(
                10,
                10,
                Color.RED
        );

        int originalPixel =
                model.getOriginalImage()
                        .getRGB(0, 0);

        BufferedImage preview =
                createImage(
                        10,
                        10,
                        Color.BLUE
                );

        model.updatePreview(preview);

        assertSame(
                preview,
                model.getPreviewImage()
        );

        assertEquals(
                originalPixel,
                model.getOriginalImage()
                        .getRGB(0, 0)
        );
    }

    @Test
    void addsNewFormula() {
        ImageModel model = new ImageModel();
        Formula formula = createFormula("first");

        model.addNewFormula(formula);

        assertEquals(
                List.of(formula),
                model.getFormulas()
        );
    }

    @Test
    void removesFormula() {
        ImageModel model = new ImageModel();

        Formula first = createFormula("first");
        Formula second = createFormula("second");

        model.addNewFormula(first);
        model.addNewFormula(second);

        model.removeFormula(0);

        assertEquals(
                List.of(second),
                model.getFormulas()
        );
    }

    @Test
    void reordersFormulas() {
        ImageModel model = new ImageModel();

        Formula first = createFormula("first");
        Formula second = createFormula("second");
        Formula third = createFormula("third");

        model.addNewFormula(first);
        model.addNewFormula(second);
        model.addNewFormula(third);

        model.reorderFormula(0, 2);

        assertEquals(
                List.of(second, third, first),
                model.getFormulas()
        );
    }

    @Test
    void replacesFormulaAtIndex() {
        ImageModel model = new ImageModel();

        Formula first = createFormula("first");
        Formula replacement = createFormula("replacement");

        model.addNewFormula(first);
        model.replaceFormula(0, replacement);

        assertEquals(
                List.of(replacement),
                model.getFormulas()
        );
    }

    @Test
    void replacesEntireFormulaList() {
        ImageModel model = new ImageModel();

        Formula first = createFormula("first");
        Formula second = createFormula("second");

        model.addNewFormula(
                createFormula("old")
        );

        model.replaceFormulas(
                List.of(first, second)
        );

        assertEquals(
                List.of(first, second),
                model.getFormulas()
        );
    }

    @Test
    void formulaListCannotBeModifiedExternally() {
        ImageModel model = new ImageModel();
        Formula formula = createFormula("formula");

        model.addNewFormula(formula);

        List<Formula> formulas =
                model.getFormulas();

        assertThrows(
                UnsupportedOperationException.class,
                () -> formulas.add(
                        createFormula("another")
                )
        );
    }

    @Test
    void rejectsNullOriginalImage() {
        ImageModel model = new ImageModel();

        assertThrows(
                NullPointerException.class,
                () -> model.setOriginalImage(null)
        );
    }

    @Test
    void rejectsNullPreviewImage() {
        ImageModel model = new ImageModel();

        assertThrows(
                NullPointerException.class,
                () -> model.updatePreview(null)
        );
    }

    @Test
    void rejectsNullFormula() {
        ImageModel model = new ImageModel();

        assertThrows(
                NullPointerException.class,
                () -> model.addNewFormula(null)
        );
    }

    @Test
    void rejectsDimensionsBeforeAnImageExists() {
        ImageModel model = new ImageModel();

        assertThrows(
                IllegalStateException.class,
                model::getImageWidth
        );

        assertThrows(
                IllegalStateException.class,
                model::getImageHeight
        );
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

    private Formula createFormula(
            String expression) {

        return new Formula(
                expression,
                new RedChannel(),
                new AlwaysValidRange(),
                new AlwaysValidRange(),
                new ClampOverflowMode(),
                new StubFormulaTranslator()
        );
    }

    private static class AlwaysValidRange
            extends CoordinateRange {

        private AlwaysValidRange() {
            super(
                    "coordinate",
                    new RangeBoundary(
                            "0",
                            imageEditor.validation
                                    .ComparisonOperator
                                    .GREATER_THAN_OR_EQUAL
                    ),
                    new RangeBoundary(
                            "imageWidth",
                            imageEditor.validation
                                    .ComparisonOperator
                                    .LESS_THAN
                    )
            );
        }

        @Override
        public boolean contains(
                double value,
                imageEditor.formula
                        .EvaluationContext context) {

            return true;
        }
    }

    private static class StubFormulaTranslator
            implements FormulaTranslator {

        @Override
        public TranslatedExpression translate(
                String expression) {
            return null;
        }

        @Override
        public boolean isValid(
                String expression) {
            return true;
        }
    }
}