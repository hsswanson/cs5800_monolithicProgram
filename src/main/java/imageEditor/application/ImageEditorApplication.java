package imageEditor.application;

import imageEditor.formula.ColorChannelFactory;
import imageEditor.formula.FormulaEngine;
import imageEditor.formula.FormulaFactory;
import imageEditor.io.ImageLoader;
import imageEditor.io.ImageSaver;
import imageEditor.model.ImageModel;
import imageEditor.symja.SymjaEvaluator;
import imageEditor.symja.SymjaFormulaTranslator;
import imageEditor.ui.BackgroundControls;
import imageEditor.ui.ControlPanel;
import imageEditor.ui.FormulaListPanel;
import imageEditor.application.ImageEditorController;
import imageEditor.ui.ImageEditorFrame;
import imageEditor.ui.ImagePreviewPanel;
import imageEditor.validation.FormulaValidator;
import imageEditor.validation.ImageDimensionValidator;
import imageEditor.validation.RangeExpressionParser;

import javax.swing.SwingUtilities;

public class ImageEditorApplication {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ImageEditorFrame frame = createFrame();
            frame.setVisible(true);
        });
    }

    static ImageEditorFrame createFrame() {
        SymjaFormulaTranslator translator =
                new SymjaFormulaTranslator(
                        new SymjaEvaluator()
                );

        ImageModel imageModel = new ImageModel();

        RangeExpressionParser rangeExpressionParser =
                new RangeExpressionParser();

        FormulaValidator formulaValidator =
                new FormulaValidator(
                        translator,
                        rangeExpressionParser
                );

        ImageDimensionValidator dimensionValidator =
                new ImageDimensionValidator();

        FormulaEngine formulaEngine =
                new FormulaEngine(translator);

        FormulaFactory formulaFactory =
                new FormulaFactory(
                        new ColorChannelFactory(),
                        translator
                );

        ImagePreviewPanel previewPanel =
                new ImagePreviewPanel();

        FormulaListPanel formulaListPanel =
                new FormulaListPanel();

        BackgroundControls backgroundControls =
                new BackgroundControls();

        ControlPanel controlPanel =
                new ControlPanel(
                        formulaListPanel,
                        backgroundControls
                );

        new ImageEditorController(
                controlPanel,
                imageModel,
                formulaValidator,
                dimensionValidator,
                formulaEngine,
                previewPanel,
                new ImageLoader(),
                new ImageSaver(),
                formulaFactory
        );

        return new ImageEditorFrame(
                previewPanel,
                controlPanel
        );
    }
}