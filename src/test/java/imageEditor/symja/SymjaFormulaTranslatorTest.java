package imageEditor.symja;

import imageEditor.formula.EvaluationContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SymjaFormulaTranslatorTest {

    private final SymjaFormulaTranslator translator =
            new SymjaFormulaTranslator(
                    new SymjaEvaluator()
            );

    @Test
    void recognizesValidExpression() {
        assertTrue(
                translator.isValid(
                        "currentRed + x"
                )
        );
    }

    @Test
    void rejectsInvalidExpression() {
        assertFalse(
                translator.isValid(
                        "currentRed +"
                )
        );
    }

    @Test
    void translatesAndEvaluatesExpression() {
        TranslatedExpression expression =
                translator.translate(
                        "currentRed + x"
                );

        EvaluationContext context =
                new EvaluationContext(
                        10,
                        20,
                        800,
                        600,
                        100,
                        120,
                        140
                );

        assertEquals(
                110.0,
                expression.evaluate(context)
        );
    }
}