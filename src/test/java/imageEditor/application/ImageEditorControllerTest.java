package imageEditor.application;

import imageEditor.formula.ClampOverflowMode;
import imageEditor.formula.ColorChannelFactory;
import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;
import imageEditor.formula.FormulaEngine;
import imageEditor.formula.RangeBoundary;
import imageEditor.formula.RedChannel;
import imageEditor.io.ImageLoader;
import imageEditor.io.ImageSaver;
import imageEditor.formula.FormulaFactory;
import imageEditor.model.ImageModel;
import imageEditor.symja.FormulaTranslator;
import imageEditor.symja.SymjaFormulaTranslator;
import imageEditor.symja.TranslatedExpression;
import imageEditor.ui.BackgroundControls;
import imageEditor.ui.ControlPanel;
import imageEditor.ui.FormulaListPanel;
import imageEditor.ui.ImagePreviewPanel;
import imageEditor.formula.ComparisonOperator;
import imageEditor.validation.*;
import imageEditor.formula.*;
import imageEditor.io.ImageLoader;
import imageEditor.io.ImageSaver;
import imageEditor.model.ImageModel;
import imageEditor.symja.SymjaEvaluator;
import imageEditor.symja.SymjaFormulaTranslator;
import imageEditor.ui.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImageEditorControllerTest {
    private ImageEditorController controller;
    private ImageModel imageModel;
    private ImagePreviewPanel previewPanel;
    private ControlPanel controlPanel;
    private FormulaValidator formulaValidator;
    private ImageDimensionValidator dimensionValidator;
    private FormulaEngine formulaEngine;
    private ImageLoader imageLoader;
    private ImageSaver imageSaver;
    private FormulaFactory formulaFactory;
    private RecordingImageSaver recordingImageSaver;

    @TempDir
    private Path temporaryDirectory;

    @BeforeEach
    void setUp() {
        SymjaFormulaTranslator translator =
                new SymjaFormulaTranslator(
                        new SymjaEvaluator()
                );

        imageModel = new ImageModel();

        previewPanel = new ImagePreviewPanel();

        controlPanel = new ControlPanel(
                new FormulaListPanel(),
                new BackgroundControls()
        );

        formulaValidator = new FormulaValidator(
                translator,
                new RangeExpressionParser()
        );

        dimensionValidator =
                new ImageDimensionValidator();

        formulaEngine =
                new FormulaEngine(translator);

        imageLoader = new ImageLoader();
        recordingImageSaver = new RecordingImageSaver();
        imageSaver = recordingImageSaver;

        formulaFactory = new FormulaFactory(
                new ColorChannelFactory(),
                translator
        );

        controller = new ImageEditorController(
                controlPanel,
                imageModel,
                formulaValidator,
                dimensionValidator,
                formulaEngine,
                previewPanel,
                imageLoader,
                imageSaver,
                formulaFactory
        );
    }

    @Test
    void rejectsInvalidBackgroundDimensions() {
        TestControlPanel controlPanel =
                new TestControlPanel();

        ImageModel imageModel =
                new ImageModel();

        ImageEditorController controller =
                createController(
                        controlPanel,
                        imageModel
                );

        controller.createBackgroundRequested(
                0,
                100,
                Color.RED
        );

        assertNull(
                imageModel.getOriginalImage()
        );

        assertFalse(
                controlPanel.saveEnabled
        );

        assertTrue(
                controlPanel.validationError
        );
    }

    @Test
    void createsValidBackgroundAndUpdatesPreview() {
        TestControlPanel controlPanel =
                new TestControlPanel();

        ImageModel imageModel =
                new ImageModel();

        TestFormulaEngine formulaEngine =
                new TestFormulaEngine();

        TestPreviewPanel previewPanel =
                new TestPreviewPanel();

        ImageEditorController controller =
                createController(
                        controlPanel,
                        imageModel,
                        formulaEngine,
                        previewPanel
                );

        controller.createBackgroundRequested(
                100,
                80,
                Color.BLUE
        );

        assertEquals(
                100,
                imageModel.getImageWidth()
        );

        assertEquals(
                80,
                imageModel.getImageHeight()
        );

        assertTrue(
                formulaEngine.applyCalled
        );

        assertTrue(
                previewPanel.previewUpdated
        );

        assertTrue(
                controlPanel.saveEnabled
        );
    }

    @Test
    void loadsImageAndUpdatesPreview() {
        TestControlPanel controlPanel =
                new TestControlPanel();

        ImageModel imageModel =
                new ImageModel();

        TestImageLoader imageLoader =
                new TestImageLoader(
                        createImage(
                                50,
                                40,
                                Color.GREEN
                        )
                );

        TestFormulaEngine formulaEngine =
                new TestFormulaEngine();

        TestPreviewPanel previewPanel =
                new TestPreviewPanel();

        ImageEditorController controller =
                createController(
                        controlPanel,
                        imageModel,
                        formulaEngine,
                        previewPanel,
                        imageLoader,
                        new TestImageSaver()
                );

        File file =
                new File("input.png");

        controller.loadImageRequested(file);

        assertSame(
                imageLoader.image,
                imageModel.getOriginalImage()
        );

        assertTrue(
                formulaEngine.applyCalled
        );

        assertTrue(
                previewPanel.previewUpdated
        );
    }

    @Test
    void disablesSavingWhenFormulasAreInvalid() {
        TestControlPanel controlPanel =
                new TestControlPanel();

        ImageEditorController controller =
                createController(controlPanel);

        ValidationResult result =
                new ValidationResult(
                        null,
                        null,
                        ValidationTarget.FORMULA_EXPRESSION,
                        false,
                        "Invalid formula."
                );

        controller.formulasInvalid(
                List.of(result)
        );

        assertFalse(
                controlPanel.saveEnabled
        );

        assertTrue(
                controlPanel.invalidFormulasHighlighted
        );
    }

    @Test
    void enablesSavingWhenFormulasAreValid() {
        TestControlPanel controlPanel =
                new TestControlPanel();

        ImageModel imageModel =
                new ImageModel();

        imageModel.createBackground(
                10,
                10,
                Color.WHITE
        );

        ImageEditorController controller =
                createController(
                        controlPanel,
                        imageModel
                );

        controller.formulasValid(
                List.of()
        );

        assertTrue(
                controlPanel.saveEnabled
        );
    }

    @Test
    void savesPreviewWhenSavingIsEnabled() {
        // Existing setup is handled by @BeforeEach.

        controller.createBackgroundRequested(
                20,
                10,
                Color.WHITE
        );

        controller.formulasValid(
                imageModel.getFormulas()
        );

        BufferedImage expectedPreview =
                imageModel.getPreviewImage();

        File outputFile =
                temporaryDirectory
                        .resolve("preview.png")
                        .toFile();

        controller.saveImageRequested(outputFile);

        assertSame(
                expectedPreview,
                recordingImageSaver.getSavedImage()
        );
        assertEquals(
                outputFile,
                recordingImageSaver.getSavedFile()
        );
    }

    @Test
    void doesNotSaveWhenSavingIsDisabled() {
        TestControlPanel controlPanel =
                new TestControlPanel();

        TestImageSaver imageSaver =
                new TestImageSaver();

        ImageEditorController controller =
                createController(
                        controlPanel,
                        new ImageModel(),
                        new TestFormulaEngine(),
                        new TestPreviewPanel(),
                        new TestImageLoader(null),
                        imageSaver
                );

        controller.saveImageRequested(
                new File("output.png")
        );

        assertFalse(
                imageSaver.saveCalled
        );
    }

    @Test
    void synchronizesChangedFormulasWithModel() {
        TestControlPanel controlPanel =
                new TestControlPanel();

        ImageModel imageModel =
                new ImageModel();

        ImageEditorController controller =
                createController(
                        controlPanel,
                        imageModel
                );

        Formula formula =
                createFormula();

        controller.formulasChanged(
                List.of(formula)
        );

        assertEquals(
                List.of(formula),
                imageModel.getFormulas()
        );
    }

    @Test
    void creatingBackgroundUpdatesOriginalImage() {
        controller.createBackgroundRequested(
                20,
                10,
                Color.WHITE
        );

        assertNotNull(imageModel.getOriginalImage());
        assertEquals(
                20,
                imageModel.getOriginalImage().getWidth()
        );
        assertEquals(
                10,
                imageModel.getOriginalImage().getHeight()
        );
    }
    @Test
    void validFormulasUpdatePreviewImage() {
        controller.createBackgroundRequested(
                20,
                10,
                Color.WHITE
        );

        BufferedImage original =
                imageModel.getOriginalImage();

        controller.formulasValid(
                imageModel.getFormulas()
        );

        assertNotNull(imageModel.getPreviewImage());
        assertNotSame(
                original,
                imageModel.getPreviewImage()
        );
        assertSame(
                imageModel.getPreviewImage(),
                previewPanel.getPreviewImage()
        );
    }

    @Test
    void invalidFormulasDoNotUpdatePreviewImage() {
        controller.createBackgroundRequested(
                20,
                10,
                Color.WHITE
        );

        BufferedImage previewBeforeInvalidFormula =
                imageModel.getPreviewImage();

        ValidationResult invalidResult = new ValidationResult(
                null,
                null,
                ValidationTarget.FORMULA_EXPRESSION,
                false,
                "Invalid formula"
        );

        controller.formulasInvalid(
                List.of(invalidResult)
        );

        assertSame(
                previewBeforeInvalidFormula,
                imageModel.getPreviewImage()
        );
    }

    @Test
    void invalidFormulasDisableSaving() {
        controller.createBackgroundRequested(
                20,
                10,
                Color.WHITE
        );

        ValidationResult invalidResult = new ValidationResult(
                null,
                null,
                ValidationTarget.FORMULA_EXPRESSION,
                false,
                "Invalid formula"
        );

        controller.formulasInvalid(
                List.of(invalidResult)
        );

        assertFalse(controlPanel.isSaveEnabled());
    }

    @Test
    void doesNotSaveWhenControlPanelSavingIsDisabled() {
        controlPanel.setSaveEnabled(false);

        File outputFile =
                temporaryDirectory
                        .resolve("blocked.png")
                        .toFile();

        controller.saveImageRequested(outputFile);

        assertNull(
                recordingImageSaver.getSavedImage()
        );
    }

    private ImageEditorController createController(
            TestControlPanel controlPanel) {

        return createController(
                controlPanel,
                new ImageModel()
        );
    }

    private ImageEditorController createController(
            TestControlPanel controlPanel,
            ImageModel imageModel) {

        return createController(
                controlPanel,
                imageModel,
                new TestFormulaEngine(),
                new TestPreviewPanel(),
                new TestImageLoader(null),
                new TestImageSaver()
        );
    }

    private ImageEditorController createController(
            TestControlPanel controlPanel,
            ImageModel imageModel,
            TestFormulaEngine formulaEngine,
            TestPreviewPanel previewPanel) {

        return createController(
                controlPanel,
                imageModel,
                formulaEngine,
                previewPanel,
                new TestImageLoader(null),
                new TestImageSaver()
        );
    }

    private ImageEditorController createController(
            TestControlPanel controlPanel,
            ImageModel imageModel,
            TestFormulaEngine formulaEngine,
            TestPreviewPanel previewPanel,
            TestImageLoader imageLoader,
            TestImageSaver imageSaver) {

        FormulaTranslator translator =
                new StubFormulaTranslator();

        FormulaValidator validator =
                new FormulaValidator(
                        translator,
                        new imageEditor.validation
                                .RangeExpressionParser()
                );

        FormulaFactory factory =
                new FormulaFactory(
                        new ColorChannelFactory(),
                        translator
                );

        return new ImageEditorController(
                controlPanel,
                imageModel,
                validator,
                new ImageDimensionValidator(),
                formulaEngine,
                previewPanel,
                imageLoader,
                imageSaver,
                factory
        );
    }

    private Formula createFormula() {
        FormulaTranslator translator =
                new StubFormulaTranslator();

        return new Formula(
                "currentRed + 10",
                new RedChannel(),
                new AlwaysValidRange(),
                new AlwaysValidRange(),
                new ClampOverflowMode(),
                translator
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

    private static class TestControlPanel
            extends ControlPanel {

        private boolean saveEnabled;
        private boolean validationError;
        private boolean invalidFormulasHighlighted;

        TestControlPanel() {
            super(
                    new FormulaListPanel(),
                    new BackgroundControls()
            );
        }

        @Override
        public void setSaveEnabled(
                boolean enabled) {
            saveEnabled = enabled;
        }

        @Override
        public void showValidationError(
                ValidationResult result) {
            validationError = true;
        }

        @Override
        public void highlightInvalidFormulas(
                List<ValidationResult> results) {
            invalidFormulasHighlighted = true;
        }
    }

    private static class TestPreviewPanel
            extends ImagePreviewPanel {

        private boolean previewUpdated;

        @Override
        public void updatePreview(
                BufferedImage image) {
            previewUpdated = true;
        }
    }

    private static class TestFormulaEngine
            extends FormulaEngine {

        private boolean applyCalled;

        TestFormulaEngine() {
            super(new StubFormulaTranslator());
        }

        @Override
        public BufferedImage applyFormulas(
                BufferedImage originalImage,
                List<Formula> formulas) {

            applyCalled = true;
            return originalImage;
        }
    }

    private static class TestImageLoader
            extends ImageLoader {

        private final BufferedImage image;

        TestImageLoader(BufferedImage image) {
            this.image = image;
        }

        @Override
        public BufferedImage load(File file) {
            return image;
        }
    }

    private static class TestImageSaver
            extends ImageSaver {

        private boolean saveCalled;
        private BufferedImage savedImage;
        private File savedFile;

        @Override
        public void save(
                BufferedImage image,
                File file) {

            saveCalled = true;
            savedImage = image;
            savedFile = file;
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

    private static class AlwaysValidRange
            extends CoordinateRange {

        AlwaysValidRange() {
            super(
                    "coordinate",
                    new RangeBoundary(
                            "0",
                            ComparisonOperator
                                    .GREATER_THAN_OR_EQUAL
                    ),
                    new RangeBoundary(
                            "imageWidth",
                            ComparisonOperator.LESS_THAN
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

    private static class RecordingImageSaver
            extends ImageSaver {

        private BufferedImage savedImage;
        private File savedFile;

        @Override
        public void save(
                BufferedImage image,
                File file
        ) {
            savedImage = image;
            savedFile = file;
        }

        public BufferedImage getSavedImage() {
            return savedImage;
        }

        public File getSavedFile() {
            return savedFile;
        }
    }
}