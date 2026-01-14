package com.example.paintfx.controller;

import com.example.paintfx.model.ImageHistory;
import com.example.paintfx.model.ImageManager;
import com.example.paintfx.model.filter.*;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

public class FilterController {

    private final ImageManager imageManager;
    private final ImageHistory history;
    private final Map<String, ImageFilter> filters = new LinkedHashMap<>();

    public FilterController(ImageManager imageManager, ImageHistory history) {
        this.imageManager = imageManager;
        this.history = history;
        registerDefaultFilters();
    }

    private void registerDefaultFilters() {
        filters.put("Negative", new NegativeFilter());
        filters.put("Threshold 64", new ThresholdFilter(64));
        filters.put("Threshold 128", new ThresholdFilter(128));
        filters.put("Blur 3x3", ConvolutionFilter.blur3x3());
        filters.put("Gaussian Blur", ConvolutionFilter.gaussianBlur());
        filters.put("Sharpen", ConvolutionFilter.sharpen());
        filters.put("Edge Detect", ConvolutionFilter.edgeDetect());
        filters.put("Emboss", ConvolutionFilter.emboss());
    }

    public Map<String, ImageFilter> getFilters() {
        return filters;
    }

    public void applyFilter(String name) throws ImageFilter.FilterException {
        if (!imageManager.hasImage()) throw new ImageFilter.FilterException("Load or generate an image first.");
        ImageFilter f = filters.get(name);
        if (f == null) throw new ImageFilter.FilterException("Filter not found: " + name);

        history.pushState(imageManager.getCurrentImage());
        BufferedImage result = f.apply(imageManager.getCurrentImage());
        imageManager.setCurrentImage(result);
    }

    public void resetToOriginal() {
        if (!imageManager.hasImage()) return;
        history.pushState(imageManager.getCurrentImage());
        imageManager.resetToOriginal();
    }

    public void resizeImage(int w, int h) {
        if (!imageManager.hasImage()) return;
        history.pushState(imageManager.getCurrentImage());
        imageManager.resizeCurrent(w, h);
    }

    public void generateImage(int w, int h) {
        history.clear();
        imageManager.generateTestImage(w, h);
    }

    public boolean canUndo() {
        return history.canUndo();
    }

    public boolean canRedo() {
        return history.canRedo();
    }

    public void undo() {
        imageManager.setCurrentImage(history.undo(imageManager.getCurrentImage()));
    }

    public void redo() {
        imageManager.setCurrentImage(history.redo(imageManager.getCurrentImage()));
    }

    public void clearHistory() {
        history.clear();
    }
}
