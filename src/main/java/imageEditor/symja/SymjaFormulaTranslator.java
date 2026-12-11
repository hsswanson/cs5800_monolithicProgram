package imageEditor.symja;

public class SymjaFormulaTranslator
        implements FormulaTranslator {

    private final SymjaEvaluator symjaEvaluator;

    public SymjaFormulaTranslator(
            SymjaEvaluator symjaEvaluator) {
        this.symjaEvaluator = symjaEvaluator;
    }

    @Override
    public TranslatedExpression translate(
            String expression) {
        return null; // TODO
    }

    @Override
    public boolean isValid(
            String expression) {
        return false; // TODO
    }
}