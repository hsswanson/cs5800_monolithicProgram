package imageEditor.symja;

public interface FormulaTranslator {

    TranslatedExpression translate(
            String expression);

    boolean isValid(
            String expression);
}