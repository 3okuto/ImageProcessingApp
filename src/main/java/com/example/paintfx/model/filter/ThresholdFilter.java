package com.example.paintfx.model.filter;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class ThresholdFilter extends ImageFilter {

    private final int threshold;

    public ThresholdFilter(int threshold) {
        super("Threshold " + threshold);
        this.threshold = Math.max(0, Math.min(255, threshold));
    }

    @Override
    public BufferedImage apply(BufferedImage src) throws FilterException {
        if (src == null) throw new FilterException("No image.");
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);

        int black = Color.BLACK.getRGB();
        int white = Color.WHITE.getRGB();

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                Color c = new Color(src.getRGB(x, y));
                int v = (c.getRed() + c.getGreen() + c.getBlue()) / 3;
                out.setRGB(x, y, v >= threshold ? white : black);
            }
        }
        return out;
    }
}
