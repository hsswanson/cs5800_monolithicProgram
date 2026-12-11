package imageEditor.model;

import imageEditor.formula.Formula;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "Image dimensions must be greater than zero."
            );
        }

        Objects.requireNonNull(
                color,
                "Background color cannot be null."
        );

        BufferedImage image =
                new BufferedImage(
                        width,
                        height,
                        BufferedImage.TYPE_INT_ARGB
                );

        Graphics2D graphics =
                image.createGraphics();

        try {
            graphics.setColor(color);
            graphics.fillRect(0, 0, width, height);
        } finally {
            graphics.dispose();
        }

        setOriginalImage(image);
    }

    public void setOriginalImage(
            BufferedImage image) {

        this.originalImage =
                Objects.requireNonNull(
                        image,
                        "Original image cannot be null."
                );

        this.previewImage =
                copyImage(image);
    }

    public void updatePreview(
            BufferedImage image) {

        this.previewImage =
                Objects.requireNonNull(
                        image,
                        "Preview image cannot be null."
                );
    }

    public void addNewFormula(
            Formula formula) {

        formulas.add(
                Objects.requireNonNull(
                        formula,
                        "Formula cannot be null."
                )
        );
    }

    public void removeFormula(
            int index) {

        formulas.remove(index);
    }

    public void reorderFormula(
            int oldIndex,
            int newIndex) {

        Formula formula =
                formulas.remove(oldIndex);

        formulas.add(newIndex, formula);
    }

    public void replaceFormula(
            int index,
            Formula formula) {

        formulas.set(
                index,
                Objects.requireNonNull(
                        formula,
                        "Formula cannot be null."
                )
        );
    }

    public void replaceFormulas(
            List<Formula> newFormulas) {

        Objects.requireNonNull(
                newFormulas,
                "Formula list cannot be null."
        );

        formulas.clear();

        for (Formula formula : newFormulas) {
            addNewFormula(formula);
        }
    }

    public BufferedImage getOriginalImage() {
        return originalImage;
    }

    public BufferedImage getPreviewImage() {
        return previewImage;
    }

    public int getImageWidth() {
        requireImage();
        return originalImage.getWidth();
    }

    public int getImageHeight() {
        requireImage();
        return originalImage.getHeight();
    }

    public List<Formula> getFormulas() {
        return List.copyOf(formulas);
    }

    private void requireImage() {
        if (originalImage == null) {
            throw new IllegalStateException(
                    "No original image exists."
            );
        }
    }

    private BufferedImage copyImage(
            BufferedImage source) {

        BufferedImage copy =
                new BufferedImage(
                        source.getWidth(),
                        source.getHeight(),
                        BufferedImage.TYPE_INT_ARGB
                );

        Graphics2D graphics =
                copy.createGraphics();

        try {
            graphics.drawImage(source, 0, 0, null);
        } finally {
            graphics.dispose();
        }

        return copy;
    }

    public boolean hasOriginalImage() {
        return originalImage != null;
    }
}