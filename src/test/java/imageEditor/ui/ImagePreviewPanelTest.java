package imageEditor.ui;

import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class ImagePreviewPanelTest {

    @Test
    void startsWithoutPreviewImage() {
        ImagePreviewPanel panel = new ImagePreviewPanel();

        assertNull(panel.getPreviewImage());
        assertNull(panel.getImageLabel().getIcon());
    }

    @Test
    void updatesPreviewImage() {
        ImagePreviewPanel panel = new ImagePreviewPanel();
        BufferedImage image = createImage();

        panel.updatePreview(image);

        assertSame(image, panel.getPreviewImage());
        assertNotNull(panel.getImageLabel().getIcon());
    }

    @Test
    void updatesPreviewIcon() {
        ImagePreviewPanel panel = new ImagePreviewPanel();
        BufferedImage image = createImage();

        panel.updatePreview(image);

        Icon icon = panel.getImageLabel().getIcon();

        assertNotNull(icon);
        assertEquals(image.getWidth(), icon.getIconWidth());
        assertEquals(image.getHeight(), icon.getIconHeight());
    }

    @Test
    void rejectsNullPreviewImage() {
        ImagePreviewPanel panel = new ImagePreviewPanel();

        assertThrows(
                NullPointerException.class,
                () -> panel.updatePreview(null)
        );
    }

    @Test
    void clearsPreview() {
        ImagePreviewPanel panel = new ImagePreviewPanel();

        panel.updatePreview(createImage());
        panel.clearPreview();

        assertNull(panel.getPreviewImage());
        assertNull(panel.getImageLabel().getIcon());
    }

    private BufferedImage createImage() {
        return new BufferedImage(
                20,
                10,
                BufferedImage.TYPE_INT_ARGB
        );
    }
}