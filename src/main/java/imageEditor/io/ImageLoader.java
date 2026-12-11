package imageEditor.io;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Objects;

public class ImageLoader {

    public BufferedImage load(File file) {
        Objects.requireNonNull(
                file,
                "Image file cannot be null."
        );

        try {
            BufferedImage image = ImageIO.read(file);

            if (image == null) {
                throw new IllegalArgumentException(
                        "Unsupported or unreadable image file: "
                                + file
                );
            }

            return image;
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not load image: " + file,
                    exception
            );
        }
    }
}