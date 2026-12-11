package imageEditor.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JFrame;
import java.awt.GraphicsEnvironment;

import static org.junit.jupiter.api.Assertions.*;

class ImageEditorFrameTest {

    private ImageEditorFrame frame;

    @BeforeEach
    void skipInHeadlessEnvironment() {
        assumeNotHeadless();
    }

    @AfterEach
    void closeFrame() {
        if (frame != null) {
            frame.dispose();
        }
    }

    @Test
    void hasCorrectTitle() {
        frame = createFrame();

        assertEquals("Image Editor", frame.getTitle());
    }

    @Test
    void usesExitOnClose() {
        frame = createFrame();

        assertEquals(
                JFrame.EXIT_ON_CLOSE,
                frame.getDefaultCloseOperation()
        );
    }

    @Test
    void containsPreviewPanel() {
        ImagePreviewPanel previewPanel = new ImagePreviewPanel();
        frame = new ImageEditorFrame(
                previewPanel,
                new ControlPanel(
                        new FormulaListPanel(),
                        new BackgroundControls()
                )
        );

        assertSame(
                previewPanel,
                frame.getPreviewPanel()
        );
        assertSame(
                previewPanel,
                frame.getSplitPane().getLeftComponent()
        );
    }

    @Test
    void containsControlPanel() {
        ControlPanel controlPanel = new ControlPanel(
                new FormulaListPanel(),
                new BackgroundControls()
        );

        frame = new ImageEditorFrame(
                new ImagePreviewPanel(),
                controlPanel
        );

        assertSame(controlPanel, frame.getControlPanel());
        assertSame(
                controlPanel,
                frame.getSplitPane().getRightComponent()
        );
    }

    @Test
    void hasDefaultDimensions() {
        frame = createFrame();

        assertEquals(1200, frame.getWidth());
        assertEquals(800, frame.getHeight());
    }

    @Test
    void rejectsNullPreviewPanel() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ImageEditorFrame(
                        null,
                        new ControlPanel(
                                new FormulaListPanel(),
                                new BackgroundControls()
                        )
                )
        );
    }

    @Test
    void rejectsNullControlPanel() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ImageEditorFrame(
                        new ImagePreviewPanel(),
                        null
                )
        );
    }

    private ImageEditorFrame createFrame() {
        return new ImageEditorFrame(
                new ImagePreviewPanel(),
                new ControlPanel(
                        new FormulaListPanel(),
                        new BackgroundControls()
                )
        );
    }

    private void assumeNotHeadless() {
        org.junit.jupiter.api.Assumptions.assumeFalse(
                GraphicsEnvironment.isHeadless(),
                "Frame tests require a graphical environment."
        );
    }
}