package imageEditor.application;

import imageEditor.io.ImageSaver;
import imageEditor.model.ImageModel;

import java.io.File;

public class SaveDisabledState implements SaveState {

    @Override
    public boolean canSave() {
        return false;
    }

    @Override
    public void save(
            ImageModel imageModel,
            ImageSaver imageSaver,
            File file
    ) {
        // Saving is intentionally unavailable.
    }
}