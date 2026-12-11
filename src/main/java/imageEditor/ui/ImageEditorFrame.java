package imageEditor.ui;

import javax.swing.JFrame;
import javax.swing.JSplitPane;
import java.awt.Dimension;

public class ImageEditorFrame extends JFrame {

    private static final int DEFAULT_WIDTH = 1200;
    private static final int DEFAULT_HEIGHT = 800;

    private final ImagePreviewPanel previewPanel;
    private final ControlPanel controlPanel;
    private final JSplitPane splitPane;

    public ImageEditorFrame(
            ImagePreviewPanel previewPanel,
            ControlPanel controlPanel
    ) {
        super("Image Editor");

        if (previewPanel == null) {
            throw new IllegalArgumentException(
                    "Preview panel cannot be null."
            );
        }

        if (controlPanel == null) {
            throw new IllegalArgumentException(
                    "Control panel cannot be null."
            );
        }

        this.previewPanel = previewPanel;
        this.controlPanel = controlPanel;

        splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                previewPanel,
                controlPanel
        );

        splitPane.setResizeWeight(0.70);
        splitPane.setOneTouchExpandable(true);

        setContentPane(splitPane);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(
                new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT)
        );
        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        setLocationByPlatform(true);
    }

    public ImagePreviewPanel getPreviewPanel() {
        return previewPanel;
    }

    public ControlPanel getControlPanel() {
        return controlPanel;
    }

    public JSplitPane getSplitPane() {
        return splitPane;
    }
}