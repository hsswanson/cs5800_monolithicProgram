package imageEditor.validation;

import imageEditor.formula.ClampOverflowMode;
import imageEditor.formula.ColorChannel;
import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;
import imageEditor.formula.RangeBoundary;
import imageEditor.formula.RedChannel;
import imageEditor.symja.FormulaTranslator;
import imageEditor.symja.SymjaEvaluator;
import imageEditor.symja.TranslatedExpression;


import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;

class FormulaValidatorTest {

    @Test
    void acceptsValidFormula() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        Formula formula =
                createFormula(
                        "currentRed + 10",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        ValidationResult result =
                validator.validate(formula);

        assertTrue(result.isValid());
    }

    @Test
    void rejectsBlankFormula() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        Formula formula =
                createFormula(
                        "",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        ValidationResult result =
                validator.validate(formula);

        assertFalse(result.isValid());
        assertEquals(
                ValidationTarget.FORMULA_EXPRESSION,
                result.getTarget()
        );
    }

    @Test
    void rejectsInvalidFormulaExpression() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        translator.markInvalid("currentRed +");

        Formula formula =
                createFormula(
                        "currentRed +",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        ValidationResult result =
                validator.validate(formula);

        assertFalse(result.isValid());
        assertEquals(
                ValidationTarget.FORMULA_EXPRESSION,
                result.getTarget()
        );
    }

    @Test
    void rejectsUnsupportedFormulaVariable() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        Formula formula =
                createFormula(
                        "purpleValue + 10",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        ValidationResult result =
                validator.validateVariables(formula);

        assertFalse(result.isValid());
        assertEquals(
                ValidationTarget.FORMULA_VARIABLE,
                result.getTarget()
        );
        assertTrue(
                result.getMessage().contains("purpleValue")
        );
    }

    @Test
    void rejectsInvalidXRangeBoundary() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        translator.markInvalid("imageWidth +");

        Formula formula =
                createFormula(
                        "currentRed + 10",
                        "0",
                        "imageWidth +",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        ValidationResult result =
                validator.validateRanges(formula);

        assertFalse(result.isValid());
        assertEquals(
                ValidationTarget.X_RANGE,
                result.getTarget()
        );
        assertTrue(
                result.getInvalidRange()
                        == formula.getXRange()
        );
    }

    @Test
    void rejectsInvalidYRangeBoundary() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        translator.markInvalid("imageHeight +");

        Formula formula =
                createFormula(
                        "currentRed + 10",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight +",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        ValidationResult result =
                validator.validateRanges(formula);

        assertFalse(result.isValid());
        assertEquals(
                ValidationTarget.Y_RANGE,
                result.getTarget()
        );
        assertTrue(
                result.getInvalidRange()
                        == formula.getYRange()
        );
    }

    @Test
    void rejectsUnsupportedRangeVariable() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        Formula formula =
                createFormula(
                        "currentRed + 10",
                        "0",
                        "unknownWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        ValidationResult result =
                validator.validateRanges(formula);

        assertFalse(result.isValid());
        assertEquals(
                ValidationTarget.RANGE_VARIABLE,
                result.getTarget()
        );
        assertTrue(
                result.getMessage()
                        .contains("unknownWidth")
        );
    }

    @Test
    void acceptsCoordinateDependentRanges() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        Formula formula =
                createFormula(
                        "currentRed + 10",
                        "0",
                        "y",
                        "0",
                        "x",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        ValidationResult result =
                validator.validate(formula);

        assertTrue(result.isValid());
    }

    @Test
    void notifiesListenerWhenAllFormulasAreValid() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        Formula formula =
                createFormula(
                        "currentRed + 10",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        RecordingListener listener =
                new RecordingListener();

        validator.addListener(listener);
        validator.validateAll(List.of(formula));

        assertTrue(listener.validCalled);
        assertFalse(listener.invalidCalled);
        assertEquals(
                1,
                listener.validFormulas.size()
        );
    }

    @Test
    void notifiesListenerWhenAnyFormulaIsInvalid() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        translator.markInvalid("currentRed +");

        Formula validFormula =
                createFormula(
                        "currentRed + 10",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        Formula invalidFormula =
                createFormula(
                        "currentRed +",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        RecordingListener listener =
                new RecordingListener();

        validator.addListener(listener);

        validator.validateAll(
                List.of(validFormula, invalidFormula)
        );

        assertFalse(listener.validCalled);
        assertTrue(listener.invalidCalled);
        assertEquals(
                1,
                listener.invalidResults.size()
        );
    }

    @Test
    void removingListenerStopsNotifications() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        Formula formula =
                createFormula(
                        "currentRed + 10",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        RecordingListener listener =
                new RecordingListener();

        validator.addListener(listener);
        validator.removeListener(listener);
        validator.validateAll(List.of(formula));

        assertFalse(listener.validCalled);
        assertFalse(listener.invalidCalled);
    }

    @Test
    void acceptsValidMathematicalFunctions() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        Formula formula =
                createFormula(
                        "Sin[x] + Sqrt[imageWidth]",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        ValidationResult result =
                validator.validate(formula);

        assertTrue(result.isValid());
    }

    @Test
    void reportsEveryInvalidFormula() {
        FakeFormulaTranslator translator =
                new FakeFormulaTranslator();

        translator.markInvalid("invalidFormulaOne");
        translator.markInvalid("invalidFormulaTwo");

        Formula firstInvalidFormula =
                createFormula(
                        "invalidFormulaOne",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        Formula secondInvalidFormula =
                createFormula(
                        "invalidFormulaTwo",
                        "0",
                        "imageWidth",
                        "0",
                        "imageHeight",
                        translator
                );

        FormulaValidator validator =
                createValidator(translator);

        RecordingListener listener =
                new RecordingListener();

        validator.addListener(listener);

        validator.validateAll(
                List.of(
                        firstInvalidFormula,
                        secondInvalidFormula
                )
        );

        assertFalse(listener.validCalled);
        assertTrue(listener.invalidCalled);
        assertEquals(2, listener.invalidResults.size());

        assertSame(
                firstInvalidFormula,
                listener.invalidResults.get(0).getFormula()
        );

        assertSame(
                secondInvalidFormula,
                listener.invalidResults.get(1).getFormula()
        );
    }

    private FormulaValidator createValidator(
            FormulaTranslator translator) {

        return new FormulaValidator(
                translator,
                new RangeExpressionParser()
        );
    }

    private Formula createFormula(
            String expression,
            String lowerX,
            String upperX,
            String lowerY,
            String upperY,
            FormulaTranslator translator) {

        CoordinateRange xRange =
                new CoordinateRange(
                        "x",
                        new RangeBoundary(
                                lowerX,
                                ComparisonOperator
                                        .GREATER_THAN_OR_EQUAL
                        ),
                        new RangeBoundary(
                                upperX,
                                ComparisonOperator.LESS_THAN
                        )
                );

        CoordinateRange yRange =
                new CoordinateRange(
                        "y",
                        new RangeBoundary(
                                lowerY,
                                ComparisonOperator
                                        .GREATER_THAN_OR_EQUAL
                        ),
                        new RangeBoundary(
                                upperY,
                                ComparisonOperator.LESS_THAN
                        )
                );

        ColorChannel channel =
                new RedChannel();

        return new Formula(
                expression,
                channel,
                xRange,
                yRange,
                new ClampOverflowMode(),
                translator
        );
    }

    private static class FakeFormulaTranslator
            implements FormulaTranslator {

        private final Set<String> invalidExpressions =
                new HashSet<>();

        void markInvalid(String expression) {
            invalidExpressions.add(expression);
        }

        @Override
        public TranslatedExpression translate(
                String expression) {

            return new TranslatedExpression(expression, new SymjaEvaluator());
        }

        @Override
        public boolean isValid(
                String expression) {

            return expression != null
                    && !expression.isBlank()
                    && !invalidExpressions.contains(
                    expression
            );
        }
    }

    private static class RecordingListener
            implements FormulaValidationListener {

        private boolean validCalled;
        private boolean invalidCalled;
        private List<Formula> validFormulas;
        private List<ValidationResult> invalidResults;

        @Override
        public void formulasValid(
                List<Formula> formulas) {

            validCalled = true;
            validFormulas = formulas;
        }

        @Override
        public void formulasInvalid(
                List<ValidationResult> results) {

            invalidCalled = true;
            invalidResults = results;
        }
    }
}