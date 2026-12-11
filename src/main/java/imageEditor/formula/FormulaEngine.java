package imageEditor.formula;

import imageEditor.symja.FormulaTranslator;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Objects;

public class FormulaEngine {

    /*
     * This dependency is retained for compatibility with the UML.
     * Formula currently performs its own translation.
     */
    private final FormulaTranslator formulaTranslator;

    public FormulaEngine(
            FormulaTranslator formulaTranslator) {

        this.formulaTranslator =
                Objects.requireNonNull(
                        formulaTranslator,
                        "Formula translator cannot be null."
                );
    }

    public BufferedImage applyFormulas(
            BufferedImage originalImage,
            List<Formula> formulas) {

        Objects.requireNonNull(
                originalImage,
                "Original image cannot be null."
        );

        Objects.requireNonNull(
                formulas,
                "Formula list cannot be null."
        );

        int width =
                originalImage.getWidth();

        int height =
                originalImage.getHeight();

        BufferedImage previewImage =
                new BufferedImage(
                        width,
                        height,
                        BufferedImage.TYPE_INT_ARGB
                );

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                Color originalColor =
                        new Color(
                                originalImage.getRGB(x, y),
                                true
                        );

                EvaluationContext context =
                        new EvaluationContext(
                                x,
                                y,
                                width,
                                height,
                                originalColor.getRed(),
                                originalColor.getGreen(),
                                originalColor.getBlue()
                        );

                Color processedColor =
                        evaluatePixel(
                                x,
                                y,
                                context,
                                formulas
                        );

                Color outputColor =
                        new Color(
                                processedColor.getRed(),
                                processedColor.getGreen(),
                                processedColor.getBlue(),
                                originalColor.getAlpha()
                        );

                previewImage.setRGB(
                        x,
                        y,
                        outputColor.getRGB()
                );
            }
        }

        return previewImage;
    }

    public Color evaluatePixel(
            int x,
            int y,
            EvaluationContext context,
            List<Formula> formulas) {

        Objects.requireNonNull(
                context,
                "Evaluation context cannot be null."
        );

        Objects.requireNonNull(
                formulas,
                "Formula list cannot be null."
        );

        for (Formula formula : formulas) {

            Objects.requireNonNull(
                    formula,
                    "Formula list cannot contain null values."
            );

            if (!formula.isPixelInRange(context)) {
                continue;
            }

            double result =
                    formula.evaluate(context);

            int adjustedValue =
                    formula.getOverflowMode()
                            .handle(result);

            formula.getTargetChannel()
                    .setCurrentValue(
                            context,
                            adjustedValue
                    );
        }

        return new Color(
                context.getCurrentRed(),
                context.getCurrentGreen(),
                context.getCurrentBlue()
        );
    }
}