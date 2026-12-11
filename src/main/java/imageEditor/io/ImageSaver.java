package imageEditor.io;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Objects;

public class ImageSaver {

    public void save(
            BufferedImage image,
            File file
    ) {
        Objects.requireNonNull(
                image,
                "Image cannot be null."
        );

        Objects.requireNonNull(
                file,
                "Output file cannot be null."
        );

        String format = determineFormat(file);

        BufferedImage imageToSave = image;

        if (format.equals("jpg") || format.equals("jpeg")) {
            imageToSave = convertToRgb(image);
        }

        try {
            boolean written = ImageIO.write(
                    imageToSave,
                    format,
                    file
            );

            if (!written) {
                throw new IllegalArgumentException(
                        "Unsupported image format: " + format
                );
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not save image: " + file,
                    exception
            );
        }
    }

    private String determineFormat(File file) {
        String fileName = file.getName();
        int extensionIndex = fileName.lastIndexOf('.');

        if (extensionIndex < 0
                || extensionIndex == fileName.length() - 1) {
            return "png";
        }

        return fileName
                .substring(extensionIndex + 1)
                .toLowerCase(Locale.ROOT);
    }

    private BufferedImage convertToRgb(
            BufferedImage source
    ) {
        BufferedImage rgbImage =
                new BufferedImage(
                        source.getWidth(),
                        source.getHeight(),
                        BufferedImage.TYPE_INT_RGB
                );

        Graphics2D graphics =
                rgbImage.createGraphics();

        try {
            graphics.setColor(Color.WHITE);
            graphics.fillRect(
                    0,
                    0,
                    source.getWidth(),
                    source.getHeight()
            );

            graphics.drawImage(
                    source,
                    0,
                    0,
                    null
            );
        } finally {
            graphics.dispose();
        }

        return rgbImage;
    }
}