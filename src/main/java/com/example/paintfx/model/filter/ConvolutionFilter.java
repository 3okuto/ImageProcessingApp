package com.example.paintfx.model.filter;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class ConvolutionFilter extends ImageFilter {

    private final int[][] kernel;
    private final boolean normalize;

    public ConvolutionFilter(String name, int[][] kernel, boolean normalize) {
        super(name);
        this.kernel = kernel;
        this.normalize = normalize;
    }

    @Override
    public BufferedImage apply(BufferedImage src) throws FilterException {
        if (src == null) throw new FilterException("No image.");

        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        int kH = kernel.length;
        int kW = kernel[0].length;
        int cx = kW / 2;
        int cy = kH / 2;

        int sum = 0;
        for (int[] row : kernel) for (int v : row) sum += v;
        if (!normalize || sum == 0) sum = 1;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rAcc = 0, gAcc = 0, bAcc = 0;

                for (int ky = 0; ky < kH; ky++) {
                    for (int kx = 0; kx < kW; kx++) {
                        int px = clamp(x + (kx - cx), 0, w - 1);
                        int py = clamp(y + (ky - cy), 0, h - 1);

                        Color c = new Color(src.getRGB(px, py));
                        int kv = kernel[ky][kx];

                        rAcc += c.getRed() * kv;
                        gAcc += c.getGreen() * kv;
                        bAcc += c.getBlue() * kv;
                    }
                }

                int r = clamp(rAcc / sum, 0, 255);
                int g = clamp(gAcc / sum, 0, 255);
                int b = clamp(bAcc / sum, 0, 255);

                out.setRGB(x, y, new Color(r, g, b).getRGB());
            }
        }

        return out;
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public static ConvolutionFilter blur3x3() {
        return new ConvolutionFilter("Blur 3x3", new int[][]{
                {1, 1, 1},
                {1, 1, 1},
                {1, 1, 1}
        }, true);
    }

    public static ConvolutionFilter sharpen() {
        return new ConvolutionFilter("Sharpen", new int[][]{
                {0, -1, 0},
                {-1, 5, -1},
                {0, -1, 0}
        }, false);
    }

    public static ConvolutionFilter edgeDetect() {
        return new ConvolutionFilter("Edge Detect", new int[][]{
                {-1, -1, -1},
                {-1, 8, -1},
                {-1, -1, -1}
        }, false);
    }

    public static ConvolutionFilter gaussianBlur() {
        return new ConvolutionFilter("Gaussian Blur", new int[][]{
                {1, 2, 1},
                {2, 4, 2},
                {1, 2, 1}
        }, true);
    }

    public static ConvolutionFilter emboss() {
        return new ConvolutionFilter("Emboss", new int[][]{
                {-2, -1, 0},
                {-1, 1, 1},
                {0, 1, 2}
        }, false);
    }
}
