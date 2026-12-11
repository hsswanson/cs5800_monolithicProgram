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

class ImageSaverTest {

    private final ImageSaver imageSaver = new ImageSaver();

    @TempDir
    Path temporaryDirectory;

    @Test
    void savesPngImage() throws IOException {
        BufferedImage image = createImage();
        File outputFile = temporaryDirectory
                .resolve("output.png")
                .toFile();

        imageSaver.save(image, outputFile);

        assertTrue(outputFile.exists());

        BufferedImage savedImage =
                ImageIO.read(outputFile);

        assertNotNull(savedImage);
        assertEquals(20, savedImage.getWidth());
        assertEquals(10, savedImage.getHeight());
        assertEquals(
                Color.RED.getRGB(),
                savedImage.getRGB(0, 0)
        );
    }

    @Test
    void savesJpegImage() throws IOException {
        BufferedImage image = createImage();
        File outputFile = temporaryDirectory
                .resolve("output.jpg")
                .toFile();

        imageSaver.save(image, outputFile);

        assertTrue(outputFile.exists());
        assertNotNull(ImageIO.read(outputFile));
    }

    @Test
    void defaultsToPngWithoutExtension()
            throws IOException {
        BufferedImage image = createImage();
        File outputFile = temporaryDirectory
                .resolve("output")
                .toFile();

        imageSaver.save(image, outputFile);

        assertTrue(outputFile.exists());
        assertNotNull(ImageIO.read(outputFile));
    }

    @Test
    void rejectsNullImage() {
        File outputFile = temporaryDirectory
                .resolve("output.png")
                .toFile();

        assertThrows(
                NullPointerException.class,
                () -> imageSaver.save(null, outputFile)
        );
    }

    @Test
    void rejectsNullFile() {
        assertThrows(
                NullPointerException.class,
                () -> imageSaver.save(
                        createImage(),
                        null
                )
        );
    }

    @Test
    void rejectsUnsupportedFormat() {
        File outputFile = temporaryDirectory
                .resolve("output.unsupported")
                .toFile();

        assertThrows(
                IllegalArgumentException.class,
                () -> imageSaver.save(
                        createImage(),
                        outputFile
                )
        );
    }

    @Test
    void rejectsUnavailableOutputLocation() {
        File outputFile = temporaryDirectory
                .resolve("missing-directory")
                .resolve("output.png")
                .toFile();

        assertThrows(
                IllegalStateException.class,
                () -> imageSaver.save(
                        createImage(),
                        outputFile
                )
        );
    }

    private BufferedImage createImage() {
        BufferedImage image =
                new BufferedImage(
                        20,
                        10,
                        BufferedImage.TYPE_INT_ARGB
                );

        image.setRGB(
                0,
                0,
                Color.RED.getRGB()
        );

        return image;
    }
}