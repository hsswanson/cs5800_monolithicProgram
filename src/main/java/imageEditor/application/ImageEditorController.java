package imageEditor.application;

import imageEditor.formula.Formula;
import imageEditor.io.ImageLoader;
import imageEditor.io.ImageSaver;
import imageEditor.model.FormulaFactory;
import imageEditor.model.ImageModel;
import imageEditor.ui.ControlPanel;
import imageEditor.ui.ControlPanelListener;
import imageEditor.ui.FormulaChangeListener;
import imageEditor.ui.ImageEditorFrame;
import imageEditor.ui.ImagePreviewPanel;
import imageEditor.validation.FormulaValidationListener;
import imageEditor.validation.FormulaValidator;
import imageEditor.validation.ImageDimensionValidator;
import imageEditor.validation.ValidationResult;
import imageEditor.formula.FormulaEngine;

import java.awt.Color;
import java.io.File;
import java.util.List;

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

        this.controlPanel = controlPanel;
        this.imageModel = imageModel;
        this.formulaValidator = formulaValidator;
        this.dimensionValidator = dimensionValidator;
        this.formulaEngine = formulaEngine;
        this.previewPanel = previewPanel;
        this.imageLoader = imageLoader;
        this.imageSaver = imageSaver;
        this.formulaFactory = formulaFactory;
    }

    public void createBackground(
            int width,
            int height,
            Color color) {
        // TODO
    }

    public void loadImage(File file) {
        // TODO
    }

    public void addNewFormula() {
        // TODO
    }

    public void removeFormula(int index) {
        // TODO
    }

    public void reorderFormula(
            int oldIndex,
            int newIndex) {
        // TODO
    }

    public void replaceFormula(
            int index,
            Formula formula) {
        // TODO
    }

    public void validateCurrentFormulas() {
        // TODO
    }

    @Override
    public void formulasChanged(
            List<Formula> formulas) {
        // TODO
    }

    @Override
    public void formulasValid(
            List<Formula> formulas) {
        // TODO
    }

    @Override
    public void formulasInvalid(
            List<ValidationResult> results) {
        // TODO
    }

    @Override
    public void createBackgroundRequested(
            int width,
            int height,
            Color color) {
        // TODO
    }

    @Override
    public void loadImageRequested(File file) {
        // TODO
    }

    @Override
    public void addFormulaRequested() {
        // TODO
    }

    @Override
    public void removeFormulaRequested(int index) {
        // TODO
    }

    @Override
    public void reorderFormulaRequested(
            int oldIndex,
            int newIndex) {
        // TODO
    }

    @Override
    public void replaceFormulaRequested(
            int index,
            Formula formula) {
        // TODO
    }

    @Override
    public void saveImageRequested(File file) {
        // TODO
    }
}