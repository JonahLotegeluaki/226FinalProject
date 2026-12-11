package gui;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;

public class Fonts {

    public static Font REGULAR;
    public static Font BOLD;
    public static Font ITALIC;
    public static Font BOLD_ITALIC;

    static {
        REGULAR = load("Regular");
        BOLD = load("Bold");
        ITALIC = load("Italic");
        BOLD_ITALIC = load("BoldItalic");
    }

    private static Font load(String style) {
        String path = "/fonts/CaskaydiaCoveNerdFontMono-"
                + style + ".ttf";

        try (InputStream stream = Fonts.class.getResourceAsStream(path)) {

            if (stream == null) {
                throw new IOException("Font not found: " + path);
            }

            Font font = Font.createFont(
                    Font.TRUETYPE_FONT,
                    stream);

            GraphicsEnvironment
                    .getLocalGraphicsEnvironment()
                    .registerFont(font);

            return font;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to load font: " + path, e);
        }
    }
}