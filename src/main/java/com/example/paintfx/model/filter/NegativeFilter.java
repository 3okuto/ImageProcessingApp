package com.example.paintfx.model.filter;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class NegativeFilter extends ImageFilter {

    public NegativeFilter() {
        super("Negative");
    }

    @Override
    public BufferedImage apply(BufferedImage src) throws FilterException {
        if (src == null) throw new FilterException("No image.");
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                Color c = new Color(src.getRGB(x, y));
                int r = 255 - c.getRed();
                int g = 255 - c.getGreen();
                int b = 255 - c.getBlue();
                out.setRGB(x, y, new Color(r, g, b).getRGB());
            }
        }
        return out;
    }
}
