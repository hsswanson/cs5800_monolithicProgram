package imageEditor.application;

import imageEditor.io.ImageSaver;
import imageEditor.model.ImageModel;

import java.io.File;

public interface SaveState {

    boolean canSave();

    void save(
            ImageModel imageModel,
            ImageSaver imageSaver,
            File file
    );
}