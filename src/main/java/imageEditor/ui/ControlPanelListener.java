package imageEditor.ui;

import imageEditor.formula.Formula;

import java.awt.Color;
import java.io.File;

public interface ControlPanelListener {

    void createBackgroundRequested(
            int width,
            int height,
            Color color
    );

    void loadImageRequested(File file);

    void addFormulaRequested();

    void removeFormulaRequested(int index);

    void reorderFormulaRequested(
            int oldIndex,
            int newIndex
    );

    void replaceFormulaRequested(
            int index,
            Formula formula
    );

    void saveImageRequested(File file);
}