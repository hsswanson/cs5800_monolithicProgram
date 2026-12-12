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

        assertTrue(result.valid());
    }

    @Test
    void rejectsZeroWidth() {
        ValidationResult result =
                validator.validate(0, 600);

        assertFalse(result.valid());
    }

    @Test
    void rejectsZeroHeight() {
        ValidationResult result =
                validator.validate(800, 0);

        assertFalse(result.valid());
    }

    @Test
    void rejectsNegativeWidth() {
        ValidationResult result =
                validator.validate(-800, 600);

        assertFalse(result.valid());
    }

    @Test
    void rejectsNegativeHeight() {
        ValidationResult result =
                validator.validate(800, -600);

        assertFalse(result.valid());
    }
}