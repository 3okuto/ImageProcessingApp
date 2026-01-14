package com.example.paintfx.model;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.WritableRaster;
import java.util.ArrayDeque;
import java.util.Deque;

public class ImageHistory {

    private final Deque<BufferedImage> undoStack = new ArrayDeque<>();
    private final Deque<BufferedImage> redoStack = new ArrayDeque<>();
    private final int maxStates;

    public ImageHistory(int maxStates) {
        this.maxStates = Math.max(1, maxStates);
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void pushState(BufferedImage current) {
        if (current == null) return;
        undoStack.push(deepCopy(current));
        redoStack.clear();
        while (undoStack.size() > maxStates) {
            undoStack.removeLast();
        }
    }

    public BufferedImage undo(BufferedImage current) {
        if (!canUndo()) return current;
        if (current != null) redoStack.push(deepCopy(current));
        return undoStack.pop();
    }

    public BufferedImage redo(BufferedImage current) {
        if (!canRedo()) return current;
        if (current != null) undoStack.push(deepCopy(current));
        return redoStack.pop();
    }

    public static BufferedImage deepCopy(BufferedImage src) {
        if (src == null) return null;
        ColorModel cm = src.getColorModel();
        boolean alpha = cm.isAlphaPremultiplied();
        WritableRaster raster = src.copyData(null);
        return new BufferedImage(cm, raster, alpha, null);
    }
}
