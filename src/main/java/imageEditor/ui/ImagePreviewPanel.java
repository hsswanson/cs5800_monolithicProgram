package imageEditor.ui;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.image.BufferedImage;
import java.util.Objects;

public class ImagePreviewPanel extends JPanel {

    private final JLabel imageLabel;
    private BufferedImage previewImage;

    public ImagePreviewPanel() {
        setLayout(new BorderLayout());

        imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);

        add(imageLabel, BorderLayout.CENTER);
    }

    public void updatePreview(BufferedImage image) {
        previewImage = Objects.requireNonNull(
                image,
                "Preview image cannot be null."
        );

        imageLabel.setIcon(new ImageIcon(previewImage));

        revalidate();
        repaint();
    }

    public BufferedImage getPreviewImage() {
        return previewImage;
    }

    public JLabel getImageLabel() {
        return imageLabel;
    }

    public void clearPreview() {
        previewImage = null;
        imageLabel.setIcon(null);

        revalidate();
        repaint();
    }
}