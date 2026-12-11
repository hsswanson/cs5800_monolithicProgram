package imageEditor.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImageLoaderTest {

    private final ImageLoader imageLoader = new ImageLoader();

    @TempDir
    Path temporaryDirectory;

    @Test
    void loadsValidPngImage() throws IOException {
        File imageFile = temporaryDirectory
                .resolve("test-image.png")
                .toFile();

        BufferedImage expectedImage =
                new BufferedImage(
                        20,
                        10,
                        BufferedImage.TYPE_INT_ARGB
                );

        expectedImage.setRGB(
                0,
                0,
                Color.RED.getRGB()
        );

        ImageIO.write(
                expectedImage,
                "png",
                imageFile
        );

        BufferedImage actualImage =
                imageLoader.load(imageFile);

        assertNotNull(actualImage);
        assertEquals(20, actualImage.getWidth());
        assertEquals(10, actualImage.getHeight());
        assertEquals(
                Color.RED.getRGB(),
                actualImage.getRGB(0, 0)
        );
    }

    @Test
    void rejectsNullFile() {
        assertThrows(
                NullPointerException.class,
                () -> imageLoader.load(null)
        );
    }

    @Test
    void rejectsUnsupportedImageFile()
            throws IOException {
        File textFile = temporaryDirectory
                .resolve("not-an-image.txt")
                .toFile();

        java.nio.file.Files.writeString(
                textFile.toPath(),
                "This is not an image."
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> imageLoader.load(textFile)
        );
    }

    @Test
    void rejectsMissingImageFile() {
        File missingFile = temporaryDirectory
                .resolve("missing.png")
                .toFile();

        assertThrows(
                IllegalStateException.class,
                () -> imageLoader.load(missingFile)
        );
    }
}