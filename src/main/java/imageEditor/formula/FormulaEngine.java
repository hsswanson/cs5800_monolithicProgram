package imageEditor.formula;

import imageEditor.symja.FormulaTranslator;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;

public class FormulaEngine {

    private final FormulaTranslator formulaTranslator;

    public FormulaEngine(
            FormulaTranslator formulaTranslator) {
        this.formulaTranslator = formulaTranslator;
    }

    public BufferedImage applyFormulas(
            BufferedImage originalImage,
            List<Formula> formulas) {
        return null; // TODO
    }

    public Color evaluatePixel(
            int x,
            int y,
            EvaluationContext context,
            List<Formula> formulas) {
        return null; // TODO
    }
}