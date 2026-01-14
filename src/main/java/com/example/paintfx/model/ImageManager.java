package com.example.paintfx.model;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageManager {

    private BufferedImage originalImage;
    private BufferedImage currentImage;

    public boolean hasImage() {
        return originalImage != null && currentImage != null;
    }

    public BufferedImage getOriginalImage() {
        return originalImage;
    }

    public BufferedImage getCurrentImage() {
        return currentImage;
    }

    public void setCurrentImage(BufferedImage img) {
        this.currentImage = img;
    }

    public Image getFxImage() {
        if (!hasImage()) return null;
        return SwingFXUtils.toFXImage(currentImage, null);
    }

    public void setNewImageAsOriginal(BufferedImage img) {
        this.originalImage = ImageHistory.deepCopy(img);
        this.currentImage = ImageHistory.deepCopy(img);
    }

    public void resetToOriginal() {
        if (originalImage == null) return;
        this.currentImage = ImageHistory.deepCopy(originalImage);
    }

    public void loadImage(Stage owner) throws IOException {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image files", "*.jpg", "*.jpeg", "*.bmp", "*.png")
        );
        File file = chooser.showOpenDialog(owner);
        if (file == null) return;

        BufferedImage img = ImageIO.read(file);
        if (img == null) throw new IOException("Failed to read image.");

        setNewImageAsOriginal(img);
    }

    public void saveImage(Stage owner) throws IOException {
        if (!hasImage()) throw new IOException("No image to save.");

        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PNG", "*.png"),
                new FileChooser.ExtensionFilter("JPEG", "*.jpg", "*.jpeg")
        );
        File file = chooser.showSaveDialog(owner);
        if (file == null) return;

        String name = file.getName().toLowerCase();
        String format;
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) format = "jpg";
        else if (name.endsWith(".png")) format = "png";
        else {
            file = new File(file.getAbsolutePath() + ".png");
            format = "png";
        }

        ImageIO.write(currentImage, format, file);
    }

    public void generateTestImage(int w, int h) {
        int width = Math.max(1, w);
        int height = Math.max(1, h);

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int r = (width == 1) ? 0 : (x * 255) / (width - 1);
                int g = (height == 1) ? 0 : (y * 255) / (height - 1);
                int b = ((width + height) <= 2) ? 0 : ((x + y) * 255) / (width + height - 2);
                int rgb = (r << 16) | (g << 8) | b;
                img.setRGB(x, y, rgb);
            }
        }

        setNewImageAsOriginal(img);
    }

    public void resizeCurrent(int newW, int newH) {
        if (!hasImage()) return;
        int w = Math.max(1, newW);
        int h = Math.max(1, newH);
        currentImage = scale(currentImage, w, h);
    }

    public static BufferedImage scale(BufferedImage src, int newW, int newH) {
        int type = src.getType() == 0 ? BufferedImage.TYPE_INT_ARGB : src.getType();
        BufferedImage out = new BufferedImage(newW, newH, type);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(src, 0, 0, newW, newH, null);
        g.dispose();
        return out;
    }
}
