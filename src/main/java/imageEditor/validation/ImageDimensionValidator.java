package imageEditor.validation;

public class ImageDimensionValidator {

    public ImageDimensionValidator() {
    }

    public ValidationResult validate(
            int width,
            int height) {

        if (width <= 0 || height <= 0) {
            return new ValidationResult(
                    null,
                    null,
                    ValidationTarget.BACKGROUND_DIMENSIONS,
                    false,
                    "Image width and height must be greater than zero."
            );
        }

        return new ValidationResult(
                null,
                null,
                ValidationTarget.BACKGROUND_DIMENSIONS,
                true,
                "Image dimensions are valid."
        );
    }
}