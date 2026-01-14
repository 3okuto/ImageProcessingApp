package com.example.paintfx.model.filter;

import java.awt.image.BufferedImage;

public abstract class ImageFilter {

    private final String name;

    protected ImageFilter(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract BufferedImage apply(BufferedImage src) throws FilterException;

    public static class FilterException extends Exception {
        public FilterException(String msg) { super(msg); }
        public FilterException(String msg, Throwable cause) { super(msg, cause); }
    }
}
