package com.simpleprintsdk;

public class PrintFormat {
    public int fontSize; // e.g., 16, 24
    public boolean isBold;
    public boolean isUnderlined;

    public PrintFormat(int fontSize, boolean isBold, boolean isUnderlined) {
        this.fontSize = fontSize;
        this.isBold = isBold;
        this.isUnderlined = isUnderlined;
    }
}
