package imageEditor.application;

import imageEditor.formula.Formula;
import imageEditor.formula.FormulaEngine;
import imageEditor.io.ImageLoader;
import imageEditor.io.ImageSaver;
import imageEditor.formula.FormulaFactory;
import imageEditor.model.ImageModel;
import imageEditor.ui.ControlPanel;
import imageEditor.ui.ControlPanelListener;
import imageEditor.ui.FormulaChangeListener;
import imageEditor.ui.ImagePreviewPanel;
import imageEditor.validation.FormulaValidationListener;
import imageEditor.validation.FormulaValidator;
import imageEditor.validation.ImageDimensionValidator;
import imageEditor.validation.ValidationResult;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.Objects;

public class ImageEditorController
        implements ControlPanelListener,
        FormulaChangeListener,
        FormulaValidationListener {

    private final ControlPanel controlPanel;
    private final ImageModel imageModel;
    private final FormulaValidator formulaValidator;
    private final ImageDimensionValidator dimensionValidator;
    private final FormulaEngine formulaEngine;
    private final ImagePreviewPanel previewPanel;
    private final ImageLoader imageLoader;
    private final ImageSaver imageSaver;
    private final FormulaFactory formulaFactory;

    private SaveState saveState;

    public ImageEditorController(
            ControlPanel controlPanel,
            ImageModel imageModel,
            FormulaValidator formulaValidator,
            ImageDimensionValidator dimensionValidator,
            FormulaEngine formulaEngine,
            ImagePreviewPanel previewPanel,
            ImageLoader imageLoader,
            ImageSaver imageSaver,
            FormulaFactory formulaFactory) {

        this.controlPanel =
                Objects.requireNonNull(
                        controlPanel,
                        "Control panel cannot be null."
                );

        this.imageModel =
                Objects.requireNonNull(
                        imageModel,
                        "Image model cannot be null."
                );

        this.formulaValidator =
                Objects.requireNonNull(
                        formulaValidator,
                        "Formula validator cannot be null."
                );

        this.dimensionValidator =
                Objects.requireNonNull(
                        dimensionValidator,
                        "Dimension validator cannot be null."
                );

        this.formulaEngine =
                Objects.requireNonNull(
                        formulaEngine,
                        "Formula engine cannot be null."
                );

        this.previewPanel =
                Objects.requireNonNull(
                        previewPanel,
                        "Preview panel cannot be null."
                );

        this.imageLoader =
                Objects.requireNonNull(
                        imageLoader,
                        "Image loader cannot be null."
                );

        this.imageSaver =
                Objects.requireNonNull(
                        imageSaver,
                        "Image saver cannot be null."
                );

        this.formulaFactory =
                Objects.requireNonNull(
                        formulaFactory,
                        "Formula factory cannot be null."
                );

        saveState = new SaveDisabledState();
        controlPanel.setSaveEnabled(false);

        controlPanel.addControlListener(this);
        controlPanel.addFormulaChangeListener(this);
        formulaValidator.addListener(this);
    }

    @Override
    public void createBackgroundRequested(
            int width,
            int height,
            Color color
    ) {
        ValidationResult result =
                dimensionValidator.validate(
                        width,
                        height
                );

        if (!result.isValid()) {
            setSaveState(new SaveDisabledState());
            controlPanel.showValidationError(result);
            return;
        }

        imageModel.createBackground(
                width,
                height,
                color
        );

        previewPanel.updatePreview(
                imageModel.getPreviewImage()
        );

        validateCurrentFormulas();
    }

    @Override
    public void loadImageRequested(
            File file) {

        BufferedImage image =
                imageLoader.load(file);

        imageModel.setOriginalImage(image);

        validateCurrentFormulas();
    }

    @Override
    public void addFormulaRequested() {
        addNewFormula();
    }

    @Override
    public void removeFormulaRequested(
            int index) {

        controlPanel.removeFormulaRow(index);
    }

    @Override
    public void reorderFormulaRequested(
            int oldIndex,
            int newIndex) {

        controlPanel.reorderFormulaRow(
                oldIndex,
                newIndex
        );
    }

    @Override
    public void replaceFormulaRequested(
            int index,
            Formula formula) {

        controlPanel.replaceFormulaRow(
                index,
                formula
        );
    }

    @Override
    public void saveImageRequested(File file) {
        if (file == null) {
            return;
        }

        saveState.save(
                imageModel,
                imageSaver,
                file
        );
    }

    @Override
    public void formulasChanged(
            List<Formula> formulas) {

        imageModel.replaceFormulas(formulas);
        validateCurrentFormulas();
    }

    @Override
    public void formulasValid(List<Formula> formulas) {
        if (!imageModel.hasOriginalImage()) {
            setSaveState(new SaveDisabledState());
            return;
        }

        BufferedImage previewImage =
                formulaEngine.applyFormulas(
                        imageModel.getOriginalImage(),
                        formulas
                );

        imageModel.updatePreview(previewImage);
        previewPanel.updatePreview(previewImage);

        setSaveState(new SaveEnabledState());
    }

    @Override
    public void formulasInvalid(
            List<ValidationResult> results
    ) {
        setSaveState(new SaveDisabledState());
        controlPanel.highlightInvalidFormulas(results);
    }

    public void addNewFormula() {
        if (imageModel.getOriginalImage() == null) {
            return;
        }

        Formula formula =
                formulaFactory.createDefaultFormula(
                        imageModel.getImageWidth(),
                        imageModel.getImageHeight()
                );

        controlPanel.addFormulaRow(formula);
    }

    public void removeFormula(int index) {
        controlPanel.removeFormulaRow(index);
    }

    public void reorderFormula(
            int oldIndex,
            int newIndex) {

        controlPanel.reorderFormulaRow(
                oldIndex,
                newIndex
        );
    }

    public void replaceFormula(
            int index,
            Formula formula) {

        controlPanel.replaceFormulaRow(
                index,
                formula
        );
    }

    public void validateCurrentFormulas() {
        formulaValidator.validateAll(
                imageModel.getFormulas()
        );
    }

    private void setSaveState(SaveState saveState) {
        this.saveState = Objects.requireNonNull(saveState);

        controlPanel.setSaveEnabled(
                saveState.canSave()
        );
    }


}