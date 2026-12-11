package imageEditor.ui;

import org.junit.jupiter.api.Test;

import imageEditor.validation.ValidationResult;
import imageEditor.validation.ValidationTarget;

import javax.swing.JLabel;
import java.util.Objects;
import javax.swing.JButton;
import javax.swing.JTextField;
import java.awt.Color;
import java.io.File;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class BackgroundControlsTest {

    @Test
    void hasDefaultDimensions() {
        BackgroundControls controls = new BackgroundControls();

        assertEquals(800, controls.getWidthValue());
        assertEquals(600, controls.getHeightValue());
    }

    @Test
    void changesDimensions() {
        BackgroundControls controls = new BackgroundControls();

        controls.setWidthValue(1920);
        controls.setHeightValue(1080);

        assertEquals(1920, controls.getWidthValue());
        assertEquals(1080, controls.getHeightValue());
    }

    @Test
    void changesSelectedColor() {
        BackgroundControls controls = new BackgroundControls();

        controls.setSelectedColor(Color.BLUE);

        assertEquals(Color.BLUE, controls.getSelectedColor());
    }

    @Test
    void rejectsInvalidWidth() {
        BackgroundControls controls = new BackgroundControls();

        controls.setWidthValue(0);

        assertEquals(0, controls.getWidthValue());
    }

    @Test
    void rejectsNonNumericWidth() {
        BackgroundControls controls = new BackgroundControls();

        setWidthText(controls, "abc");

        assertThrows(
                IllegalArgumentException.class,
                controls::getWidthValue
        );
    }

    @Test
    void rejectsNonNumericHeight() {
        BackgroundControls controls = new BackgroundControls();

        setHeightText(controls, "abc");

        assertThrows(
                IllegalArgumentException.class,
                controls::getHeightValue
        );
    }

    @Test
    void notifiesListenerWhenBackgroundCreationIsRequested() {
        BackgroundControls controls = new BackgroundControls();

        AtomicInteger receivedWidth = new AtomicInteger();
        AtomicInteger receivedHeight = new AtomicInteger();
        AtomicReference<Color> receivedColor =
                new AtomicReference<>();

        controls.setWidthValue(300);
        controls.setHeightValue(200);
        controls.setSelectedColor(Color.RED);

        controls.addListener(new BackgroundControlsListener() {

            @Override
            public void backgroundCreationRequested(
                    int width,
                    int height,
                    Color color
            ) {
                receivedWidth.set(width);
                receivedHeight.set(height);
                receivedColor.set(color);
            }

            @Override
            public void imageLoadRequested(File imageFile) {
                // Not used in this test.
            }
        });

        JButton createButton = findButton(
                controls,
                "Create Background"
        );

        assertNotNull(createButton);

        createButton.doClick();

        assertEquals(300, receivedWidth.get());
        assertEquals(200, receivedHeight.get());
        assertEquals(Color.RED, receivedColor.get());
    }

    @Test
    void displaysBackgroundValidationError() {
        BackgroundControls controls = new BackgroundControls();

        ValidationResult result = new ValidationResult(
                null,
                null,
                ValidationTarget.BACKGROUND_DIMENSIONS,
                false,
                "Width and height must be greater than zero."
        );

        controls.showValidationError(result);

        JLabel errorLabel = findLabelWithText(
                controls,
                "Width and height must be greater than zero."
        );

        assertTrue(errorLabel.isVisible());
        assertEquals(
                "Width and height must be greater than zero.",
                errorLabel.getText()
        );
    }

    @Test
    void rejectsNullValidationResult() {
        BackgroundControls controls = new BackgroundControls();

        assertThrows(
                NullPointerException.class,
                () -> controls.showValidationError(null)
        );
    }

    private JButton findButton(
            BackgroundControls controls,
            String buttonText
    ) {
        for (java.awt.Component component :
                ((javax.swing.JPanel) controls.getComponent(0))
                        .getComponents()) {

            if (component instanceof JButton button
                    && buttonText.equals(button.getText())) {
                return button;
            }
        }

        return null;
    }
    private void setWidthText(
            BackgroundControls controls,
            String text
    ) {
        getTextField(controls, 0).setText(text);
    }

    private void setHeightText(
            BackgroundControls controls,
            String text
    ) {
        getTextField(controls, 1).setText(text);
    }

    private JTextField getTextField(
            BackgroundControls controls,
            int index
    ) {
        int textFieldIndex = 0;

        for (java.awt.Component component :
                ((javax.swing.JPanel) controls.getComponent(0))
                        .getComponents()) {

            if (component instanceof JTextField textField) {
                if (textFieldIndex == index) {
                    return textField;
                }

                textFieldIndex++;
            }
        }

        throw new AssertionError(
                "Could not find text field at index " + index
        );
    }

    private JLabel findLabelWithText(
            BackgroundControls controls,
            String expectedText
    ) {
        for (java.awt.Component component :
                controls.getComponents()) {

            if (component instanceof JLabel label
                    && Objects.equals(
                    expectedText,
                    label.getText()
            )) {
                return label;
            }

            if (component instanceof javax.swing.JPanel panel) {
                for (java.awt.Component child :
                        panel.getComponents()) {

                    if (child instanceof JLabel label
                            && Objects.equals(
                            expectedText,
                            label.getText()
                    )) {
                        return label;
                    }
                }
            }
        }

        throw new AssertionError(
                "Could not find validation label."
        );
    }
}