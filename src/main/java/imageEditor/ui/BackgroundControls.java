package imageEditor.ui;

import imageEditor.validation.ValidationResult;

import javax.swing.JTextField;
import java.awt.Color;
import java.io.File;

public class BackgroundControls {

    private final JTextField widthField;
    private final JTextField heightField;

    private Color backgroundColor;

    public BackgroundControls() {
        this.widthField = new JTextField();
        this.heightField = new JTextField();
    }

    public int getWidth() {
        return 0; // TODO
    }

    public int getHeight() {
        return 0; // TODO
    }

    public Color chooseBackgroundColor() {
        return null; // TODO
    }

    public File chooseImageFile() {
        return null; // TODO
    }

    public File chooseSaveFile() {
        return null; // TODO
    }

    public void showValidationError(
            ValidationResult result) {
        // TODO
    }
}