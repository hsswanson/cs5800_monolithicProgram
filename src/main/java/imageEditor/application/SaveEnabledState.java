package imageEditor.application;

import imageEditor.io.ImageSaver;
import imageEditor.model.ImageModel;

import java.io.File;
import java.util.Objects;

public class SaveEnabledState implements SaveState {

    @Override
    public boolean canSave() {
        return true;
    }

    @Override
    public void save(
            ImageModel imageModel,
            ImageSaver imageSaver,
            File file
    ) {
        Objects.requireNonNull(imageModel);
        Objects.requireNonNull(imageSaver);
        Objects.requireNonNull(file);

        imageSaver.save(
                imageModel.getPreviewImage(),
                file
        );
    }
}