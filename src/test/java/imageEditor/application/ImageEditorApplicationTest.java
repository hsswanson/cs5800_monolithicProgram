package imageEditor.application;

import imageEditor.ui.ControlPanel;
import imageEditor.ui.ImageEditorFrame;
import imageEditor.ui.ImagePreviewPanel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.GraphicsEnvironment;

import static org.junit.jupiter.api.Assertions.*;

class ImageEditorApplicationTest {

    private ImageEditorFrame frame;

    @BeforeEach
    void skipInHeadlessEnvironment() {
        org.junit.jupiter.api.Assumptions.assumeFalse(
                GraphicsEnvironment.isHeadless(),
                "Application frame requires a graphical environment."
        );
    }

    @AfterEach
    void closeFrame() {
        if (frame != null) {
            frame.dispose();
        }
    }

    @Test
    void createsApplicationFrame() {
        frame = ImageEditorApplication.createFrame();

        assertNotNull(frame);
    }

    @Test
    void createsPreviewPanel() {
        frame = ImageEditorApplication.createFrame();

        assertNotNull(frame.getPreviewPanel());
        assertTrue(
                frame.getPreviewPanel()
                        instanceof ImagePreviewPanel
        );
    }

    @Test
    void createsControlPanel() {
        frame = ImageEditorApplication.createFrame();

        assertNotNull(frame.getControlPanel());
        assertTrue(
                frame.getControlPanel()
                        instanceof ControlPanel
        );
    }

    @Test
    void createsFrameWithCorrectTitle() {
        frame = ImageEditorApplication.createFrame();

        assertEquals("Image Editor", frame.getTitle());
    }
}