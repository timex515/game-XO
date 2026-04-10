package src;

import java.awt.*;
import java.awt.font.TextAttribute;
import java.util.Map;

public class GameStyle {
    // Color Palette
    public static final Color BG_DARK        = new Color(8, 8, 24);
    public static final Color BG_CARD        = new Color(18, 18, 42);
    public static final Color BG_CARD2       = new Color(25, 25, 60);
    public static final Color BORDER_COLOR   = new Color(50, 50, 100);

    public static final Color PURPLE_PRIMARY = new Color(99, 102, 241);
    public static final Color PURPLE_LIGHT   = new Color(139, 92, 246);
    public static final Color PINK_ACCENT    = new Color(236, 72, 153);
    public static final Color BLUE_ACCENT    = new Color(14, 165, 233);
    public static final Color GOLD_ACCENT    = new Color(251, 191, 36);
    public static final Color GREEN_ACCENT   = new Color(34, 197, 94);
    public static final Color RED_ACCENT     = new Color(239, 68, 68);

    public static final Color X_COLOR        = new Color(99, 102, 241);
    public static final Color X_GLOW         = new Color(99, 102, 241, 80);
    public static final Color O_COLOR        = new Color(236, 72, 153);
    public static final Color O_GLOW         = new Color(236, 72, 153, 80);

    public static final Color TEXT_PRIMARY   = new Color(230, 230, 255);
    public static final Color TEXT_SECONDARY = new Color(140, 140, 200);
    public static final Color TEXT_DIM       = new Color(80, 80, 130);

    // Fonts
    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    public static Font arabicFont(int style, int size) {
        // Prefer Arabic-supporting fonts available on Windows
        String[] preferred = {"Segoe UI", "Arial", "Tahoma"};
        for (String name : preferred) {
            Font f = new Font(name, style, size);
            if (!f.getFamily().equals("Dialog")) return f;
        }
        return new Font("Dialog", style, size);
    }

    // Gradients
    public static GradientPaint primaryGradient(int x1, int y1, int x2, int y2) {
        return new GradientPaint(x1, y1, PURPLE_PRIMARY, x2, y2, PINK_ACCENT);
    }

    public static GradientPaint xGradient(int x1, int y1, int x2, int y2) {
        return new GradientPaint(x1, y1, new Color(99, 102, 241), x2, y2, new Color(139, 92, 246));
    }

    public static GradientPaint oGradient(int x1, int y1, int x2, int y2) {
        return new GradientPaint(x1, y1, new Color(236, 72, 153), x2, y2, new Color(251, 191, 36));
    }

    public static GradientPaint bgGradient(int w, int h) {
        return new GradientPaint(0, 0, BG_DARK, w, h, new Color(15, 10, 40));
    }

    // Draw glowing text
    public static void drawGlowText(Graphics2D g2, String text, int x, int y,
                                     Color glowColor, Color textColor, Font font) {
        g2.setFont(font);
        // Glow layers
        for (int r = 8; r >= 1; r--) {
            g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(),
                    20 + (8 - r) * 5));
            g2.drawString(text, x + r, y + r);
            g2.drawString(text, x - r, y + r);
            g2.drawString(text, x + r, y - r);
            g2.drawString(text, x - r, y - r);
        }
        g2.setColor(textColor);
        g2.drawString(text, x, y);
    }

    // Draw gradient-filled rounded rectangle
    public static void fillGradientRoundRect(Graphics2D g2, int x, int y, int w, int h,
                                              int arc, Color c1, Color c2, boolean vertical) {
        GradientPaint gp = vertical
                ? new GradientPaint(x, y, c1, x, y + h, c2)
                : new GradientPaint(x, y, c1, x + w, y, c2);
        g2.setPaint(gp);
        g2.fillRoundRect(x, y, w, h, arc, arc);
    }

    // Render hints for smooth drawing
    public static void applyHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }
}
