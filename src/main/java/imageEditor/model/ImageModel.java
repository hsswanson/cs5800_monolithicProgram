package imageEditor.model;

import imageEditor.formula.Formula;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class ImageModel {

    private BufferedImage originalImage;
    private BufferedImage previewImage;
    private final List<Formula> formulas;

    public ImageModel() {
        this.formulas = new ArrayList<>();
    }

    public void createBackground(
            int width,
            int height,
            Color color) {
        // TODO
    }

    public void setOriginalImage(
            BufferedImage image) {
        // TODO
    }

    public void updatePreview(
            BufferedImage image) {
        // TODO
    }

    public void addNewFormula(
            Formula formula) {
        // TODO
    }

    public void removeFormula(
            int index) {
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

    public BufferedImage getOriginalImage() {
        return originalImage;
    }

    public BufferedImage getPreviewImage() {
        return previewImage;
    }

    public int getImageWidth() {
        return 0; // TODO
    }

    public int getImageHeight() {
        return 0; // TODO
    }

    public List<Formula> getFormulas() {
        return List.copyOf(formulas);
    }
}