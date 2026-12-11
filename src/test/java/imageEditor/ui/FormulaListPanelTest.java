package imageEditor.ui;

import imageEditor.formula.Formula;
import imageEditor.formula.FormulaFactory;
import imageEditor.formula.ColorChannelFactory;
import imageEditor.symja.SymjaEvaluator;
import imageEditor.symja.SymjaFormulaTranslator;
import imageEditor.validation.ValidationResult;
import imageEditor.validation.ValidationTarget;
import imageEditor.formula.ClampOverflowMode;
import imageEditor.formula.ComparisonOperator;
import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;
import imageEditor.formula.RangeBoundary;
import imageEditor.formula.RedChannel;
import imageEditor.symja.SymjaEvaluator;
import imageEditor.symja.SymjaFormulaTranslator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class FormulaListPanelTest {

    private FormulaListPanel panel;
    private FormulaFactory formulaFactory;

    @BeforeEach
    void setUp() {
        panel = new FormulaListPanel();

        formulaFactory = new FormulaFactory(
                new ColorChannelFactory(),
                new SymjaFormulaTranslator(new SymjaEvaluator())
        );
    }

    private Formula newFormula() {
        return formulaFactory.createDefaultFormula(100, 100);
    }

    @Test
    void addsFormula() {
        Formula formula = newFormula();

        panel.addNewFormula(formula);

        Formula actual = panel.getFormulas().get(0);

        assertEquals(
                formula.getExpressionText(),
                actual.getExpressionText()
        );
        assertEquals(
                formula.getTargetChannel().getClass(),
                actual.getTargetChannel().getClass()
        );
        assertEquals(
                formula.getOverflowMode().getClass(),
                actual.getOverflowMode().getClass()
        );
        assertEquals(
                formula.getXRange().getLowerBoundary().getExpression(),
                actual.getXRange().getLowerBoundary().getExpression()
        );
        assertEquals(
                formula.getYRange().getLowerBoundary().getExpression(),
                actual.getYRange().getLowerBoundary().getExpression()
        );
        assertEquals(1, panel.getComponentCount());
    }

    @Test
    void removesFormula() {
        Formula first = newFormula();
        Formula second = newFormula();

        panel.addNewFormula(first);
        panel.addNewFormula(second);

        panel.removeFormula(0);

        List<Formula> remaining = panel.getFormulas();

        assertEquals(1, remaining.size());

        assertEquals(
                second.getExpressionText(),
                remaining.get(0).getExpressionText()
        );
        assertEquals(
                second.getTargetChannel().getClass(),
                remaining.get(0).getTargetChannel().getClass()
        );
        assertEquals(
                second.getOverflowMode().getClass(),
                remaining.get(0).getOverflowMode().getClass()
        );
    }

    @Test
    void rejectsInvalidRemoveIndex() {
        panel.addNewFormula(newFormula());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> panel.removeFormula(1)
        );
    }

    @Test
    void reordersFormula() {
        Formula first = formulaWithExpression("x");
        Formula second = formulaWithExpression("y");
        Formula third = formulaWithExpression("x + y");

        panel.addNewFormula(first);
        panel.addNewFormula(second);
        panel.addNewFormula(third);

        panel.reorderFormula(2, 0);

        List<Formula> actual = panel.getFormulas();

        assertEquals(3, actual.size());
        assertEquals("x + y", actual.get(0).getExpressionText());
        assertEquals("x", actual.get(1).getExpressionText());
        assertEquals("y", actual.get(2).getExpressionText());
    }

    @Test
    void rejectsInvalidReorderIndex() {
        panel.addNewFormula(newFormula());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> panel.reorderFormula(0, 2)
        );
    }

    @Test
    void replacesFormula() {
        Formula original = formulaWithExpression("x");
        Formula replacement = formulaWithExpression("y");

        panel.addNewFormula(original);

        panel.replaceFormula(0, replacement);

        assertEquals(1, panel.getFormulas().size());

        Formula actual = panel.getFormulas().get(0);

        assertEquals(
                replacement.getExpressionText(),
                actual.getExpressionText()
        );
        assertEquals(
                replacement.getTargetChannel().getClass(),
                actual.getTargetChannel().getClass()
        );
        assertEquals(
                replacement.getOverflowMode().getClass(),
                actual.getOverflowMode().getClass()
        );
    }

    @Test
    void rejectsInvalidReplaceIndex() {
        assertThrows(
                IndexOutOfBoundsException.class,
                () -> panel.replaceFormula(0, newFormula())
        );
    }

    @Test
    void notifiesListenersWhenFormulaListChanges() {
        List<List<Formula>> notifications = new ArrayList<>();

        panel.addChangeListener(formulas ->
                notifications.add(new ArrayList<>(formulas))
        );

        Formula first = formulaWithExpression("x");
        Formula second = formulaWithExpression("y");

        panel.addNewFormula(first);
        panel.addNewFormula(second);
        panel.reorderFormula(1, 0);
        panel.removeFormula(1);

        assertEquals(4, notifications.size());

        assertNotificationExpressions(
                notifications.get(0),
                "x"
        );

        assertNotificationExpressions(
                notifications.get(1),
                "x", "y"
        );

        assertNotificationExpressions(
                notifications.get(2),
                "y", "x"
        );

        assertNotificationExpressions(
                notifications.get(3),
                "y"
        );
    }

    @Test
    void highlightsRowsAssociatedWithInvalidFormulas() {
        Formula validFormula = formulaWithExpression("x");
        Formula invalidFormula = formulaWithExpression("y");

        panel.addNewFormula(validFormula);
        panel.addNewFormula(invalidFormula);

        Formula formulaStoredInSecondRow =
                panel.getFormulas().get(1);

        ValidationResult invalidResult = new ValidationResult(
                formulaStoredInSecondRow,
                null,
                ValidationTarget.FORMULA_EXPRESSION,
                false,
                "Invalid formula"
        );

        panel.highlightInvalidRows(List.of(invalidResult));

        FormulaRow firstRow = (FormulaRow) panel.getComponent(0);
        FormulaRow secondRow = (FormulaRow) panel.getComponent(1);

        assertFalse(firstRow.isHighlighted());
        assertTrue(secondRow.isHighlighted());
    }

    @Test
    void clearsPreviousHighlights() {
        Formula first = formulaWithExpression("x");
        Formula second = formulaWithExpression("y");

        panel.addNewFormula(first);
        panel.addNewFormula(second);

        Formula firstRowFormula = panel.getFormulas().get(0);
        Formula secondRowFormula = panel.getFormulas().get(1);

        ValidationResult firstInvalid = new ValidationResult(
                firstRowFormula,
                null,
                ValidationTarget.FORMULA_EXPRESSION,
                false,
                "Invalid formula"
        );

        panel.highlightInvalidRows(List.of(firstInvalid));

        FormulaRow firstRow = (FormulaRow) panel.getComponent(0);
        FormulaRow secondRow = (FormulaRow) panel.getComponent(1);

        assertTrue(firstRow.isHighlighted());
        assertFalse(secondRow.isHighlighted());

        ValidationResult secondInvalid = new ValidationResult(
                secondRowFormula,
                null,
                ValidationTarget.FORMULA_EXPRESSION,
                false,
                "Invalid formula"
        );

        panel.highlightInvalidRows(List.of(secondInvalid));

        assertFalse(firstRow.isHighlighted());
        assertTrue(secondRow.isHighlighted());
    }

    @Test
    void invalidRowCallbackIsInvoked() {
        FormulaListPanel panel = new FormulaListPanel();
        Formula formula = formulaWithExpression("x");

        panel.addNewFormula(formula);

        FormulaRow row =
                (FormulaRow) panel.getComponent(0);

        AtomicReference<String> message =
                new AtomicReference<>();

        panel.setInvalidFormulaCallback(
                message::set
        );

        panel.formulaRowBecameInvalid(
                row,
                "Invalid formula"
        );

        assertTrue(row.isHighlighted());
        assertEquals(
                "Invalid formula",
                message.get()
        );
    }

    private Formula formulaWithExpression(String expression) {
        SymjaFormulaTranslator translator =
                new SymjaFormulaTranslator(new SymjaEvaluator());

        CoordinateRange xRange = new CoordinateRange(
                "x",
                new RangeBoundary(
                        "0",
                        ComparisonOperator.GREATER_THAN_OR_EQUAL,
                        translator
                ),
                new RangeBoundary(
                        "imageWidth",
                        ComparisonOperator.LESS_THAN,
                        translator
                )
        );

        CoordinateRange yRange = new CoordinateRange(
                "y",
                new RangeBoundary(
                        "0",
                        ComparisonOperator.GREATER_THAN_OR_EQUAL,
                        translator
                ),
                new RangeBoundary(
                        "imageHeight",
                        ComparisonOperator.LESS_THAN,
                        translator
                )
        );

        return new Formula(
                expression,
                new RedChannel(),
                xRange,
                yRange,
                new ClampOverflowMode(),
                translator
        );
    }
    private void assertNotificationExpressions(
            List<Formula> formulas,
            String... expectedExpressions
    ) {
        assertEquals(expectedExpressions.length, formulas.size());

        for (int i = 0; i < expectedExpressions.length; i++) {
            assertEquals(
                    expectedExpressions[i],
                    formulas.get(i).getExpressionText()
            );
        }
    }


}