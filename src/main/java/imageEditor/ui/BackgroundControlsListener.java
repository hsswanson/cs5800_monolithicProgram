package imageEditor.ui;

import java.awt.Color;
import java.io.File;

public interface BackgroundControlsListener {

    void backgroundCreationRequested(
            int width,
            int height,
            Color color
    );

    void imageLoadRequested(File imageFile);
}