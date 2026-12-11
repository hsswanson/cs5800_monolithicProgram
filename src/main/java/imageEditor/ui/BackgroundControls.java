package imageEditor.ui;

import imageEditor.validation.ValidationResult;


import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BackgroundControls extends JPanel {

    private final JTextField widthField;
    private final JTextField heightField;
    private final JButton colorButton;
    private final JButton createButton;
    private final JButton loadButton;
    private final JLabel validationErrorLabel;

    private final List<BackgroundControlsListener> listeners;

    private Color selectedColor;

    public BackgroundControls() {
        widthField = new JTextField("800", 6);
        heightField = new JTextField("600", 6);

        selectedColor = Color.WHITE;

        colorButton = new JButton("Choose Color");
        createButton = new JButton("Create Background");
        loadButton = new JButton("Load Image");

        validationErrorLabel = new JLabel();
        validationErrorLabel.setForeground(Color.RED);
        validationErrorLabel.setVisible(false);

        listeners = new ArrayList<>();

        buildLayout();
        registerListeners();
        updateColorButton();
    }

    private void buildLayout() {
        setLayout(new BorderLayout());

        JPanel dimensionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        dimensionsPanel.add(new JLabel("Width:"));
        dimensionsPanel.add(widthField);

        dimensionsPanel.add(new JLabel("Height:"));
        dimensionsPanel.add(heightField);

        dimensionsPanel.add(colorButton);
        dimensionsPanel.add(createButton);
        dimensionsPanel.add(loadButton);

        add(dimensionsPanel, BorderLayout.CENTER);
        add(validationErrorLabel, BorderLayout.SOUTH);
    }

    private void registerListeners() {
        colorButton.addActionListener(event -> chooseColor());

        createButton.addActionListener(event -> {
            int width = getWidthValue();
            int height = getHeightValue();

            for (BackgroundControlsListener listener :
                    List.copyOf(listeners)) {
                listener.backgroundCreationRequested(
                        width,
                        height,
                        selectedColor
                );
            }
        });

        loadButton.addActionListener(event -> chooseImage());
    }

    private void chooseColor() {
        Color chosenColor = JColorChooser.showDialog(
                this,
                "Choose Background Color",
                selectedColor
        );

        if (chosenColor != null) {
            selectedColor = chosenColor;
            updateColorButton();
        }
    }

    private void chooseImage() {
        JFileChooser fileChooser = new JFileChooser();

        int result = fileChooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();

        for (BackgroundControlsListener listener :
                List.copyOf(listeners)) {
            listener.imageLoadRequested(selectedFile);
        }
    }

    private void updateColorButton() {
        colorButton.setBackground(selectedColor);
        colorButton.setOpaque(true);
    }

    public int getWidthValue() {
        return parseDimension(widthField.getText(), "width");
    }

    public int getHeightValue() {
        return parseDimension(heightField.getText(), "height");
    }

    private int parseDimension(String text, String name) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid background " + name + ": " + text,
                    exception
            );
        }
    }

    public Color getSelectedColor() {
        return selectedColor;
    }

    public void setWidthValue(int width) {
        widthField.setText(Integer.toString(width));
    }

    public void setHeightValue(int height) {
        heightField.setText(Integer.toString(height));
    }

    public void setSelectedColor(Color color) {
        if (color == null) {
            throw new IllegalArgumentException(
                    "Background color cannot be null"
            );
        }

        selectedColor = color;
        updateColorButton();
    }

    public void addListener(BackgroundControlsListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException(
                    "Background controls listener cannot be null"
            );
        }

        listeners.add(listener);
    }

    public void removeListener(BackgroundControlsListener listener) {
        listeners.remove(listener);
    }

    public File chooseSaveFile() {
        JFileChooser fileChooser = new JFileChooser();

        int result = fileChooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        return fileChooser.getSelectedFile();
    }

    public void showValidationError(ValidationResult result) {
        Objects.requireNonNull(
                result,
                "Validation result cannot be null."
        );

        validationErrorLabel.setText(result.getMessage());
        validationErrorLabel.setVisible(true);
    }


}