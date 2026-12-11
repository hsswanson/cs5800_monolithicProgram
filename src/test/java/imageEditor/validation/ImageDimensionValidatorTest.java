package imageEditor.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageDimensionValidatorTest {

    private final ImageDimensionValidator validator =
            new ImageDimensionValidator();

    @Test
    void acceptsPositiveDimensions() {
        ValidationResult result =
                validator.validate(800, 600);

        assertTrue(result.isValid());
    }

    @Test
    void rejectsZeroWidth() {
        ValidationResult result =
                validator.validate(0, 600);

        assertFalse(result.isValid());
    }

    @Test
    void rejectsZeroHeight() {
        ValidationResult result =
                validator.validate(800, 0);

        assertFalse(result.isValid());
    }

    @Test
    void rejectsNegativeWidth() {
        ValidationResult result =
                validator.validate(-800, 600);

        assertFalse(result.isValid());
    }

    @Test
    void rejectsNegativeHeight() {
        ValidationResult result =
                validator.validate(800, -600);

        assertFalse(result.isValid());
    }
}