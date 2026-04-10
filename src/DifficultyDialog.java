package src;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.Timer;

/**
 * Beautiful animated dialog for picking AI difficulty before starting the game.
 */
public class DifficultyDialog extends JDialog {

    private AIPlayer.Difficulty selected = null;
    private int hoveredIdx = -1;
    private float[] cardHover = {0f, 0f, 0f};
    private float bgPulse = 0f;
    private Timer animTimer;

    private static final AIPlayer.Difficulty[] LEVELS = AIPlayer.Difficulty.values();

    // Card geometry
    private static final int CARD_W = 160, CARD_H = 210;
    private static final int CARD_GAP = 16;
    private static final int CARDS_TOP = 100;
    private static final int PANEL_W = 580, PANEL_H = 440;

    public DifficultyDialog(JFrame parent) {
        super(parent, "اختر مستوى الصعوبة", true);
        setUndecorated(true);
        setSize(PANEL_W, PANEL_H);
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0));

        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GameStyle.applyHints(g2);
                drawBackground(g2);
                drawTitle(g2);
                drawCards(g2);
                drawFooter(g2);
                g2.dispose();
            }
        };
        panel.setOpaque(false);

        // Mouse motion for hover detection
        panel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int prev = hoveredIdx;
                hoveredIdx = getCardAt(e.getX(), e.getY());
                if (hoveredIdx != prev) panel.repaint();
            }
        });

        // Mouse click for selection
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int idx = getCardAt(e.getX(), e.getY());
                if (idx >= 0) {
                    selected = LEVELS[idx];
                    animTimer.stop();
                    dispose();
                }
                // Close button (top-right X)
                if (e.getX() > PANEL_W - 45 && e.getX() < PANEL_W - 15 &&
                    e.getY() > 12 && e.getY() < 42) {
                    animTimer.stop();
                    dispose();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoveredIdx = -1;
                panel.repaint();
            }
        });

        setContentPane(panel);

        animTimer = new Timer(20, e -> {
            bgPulse += 0.02f;
            // Smooth hover transitions
            for (int i = 0; i < 3; i++) {
                float target = (hoveredIdx == i) ? 1f : 0f;
                cardHover[i] += (target - cardHover[i]) * 0.15f;
            }
            panel.repaint();
        });
        animTimer.start();
    }

    private void drawBackground(Graphics2D g2) {
        int w = PANEL_W, h = PANEL_H;

        // Outer glow shadow
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(6, 6, w - 6, h - 6, 30, 30);

        // Main background
        GradientPaint bg = new GradientPaint(0, 0, new Color(12, 12, 35),
                                              w, h, new Color(22, 12, 50));
        g2.setPaint(bg);
        g2.fillRoundRect(0, 0, w, h, 24, 24);

        // Animated radial glow
        float pulseR = (float)(1 + 0.05 * Math.sin(bgPulse));
        RadialGradientPaint rg = new RadialGradientPaint(
                w / 2f, h / 2f, 280 * pulseR,
                new float[]{0f, 1f},
                new Color[]{new Color(99, 102, 241, 25), new Color(0, 0, 0, 0)});
        g2.setPaint(rg);
        g2.fillRoundRect(0, 0, w, h, 24, 24);

        // Subtle grid
        g2.setColor(new Color(99, 102, 241, 8));
        g2.setStroke(new BasicStroke(1));
        for (int x = 0; x < w; x += 40) g2.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 40) g2.drawLine(0, y, w, y);

        // Border gradient
        g2.setStroke(new BasicStroke(2f));
        GradientPaint border = new GradientPaint(0, 0, GameStyle.PURPLE_PRIMARY, w, h, GameStyle.PINK_ACCENT);
        g2.setPaint(border);
        g2.drawRoundRect(1, 1, w - 2, h - 2, 24, 24);
    }

    private void drawTitle(Graphics2D g2) {
        // Close (X) button
        g2.setFont(GameStyle.font(Font.BOLD, 16));
        g2.setColor(new Color(120, 120, 180));
        g2.drawString("✕", PANEL_W - 38, 35);

        // Title
        g2.setFont(GameStyle.arabicFont(Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        String title = "اختر مستوى الصعوبة";
        GradientPaint grad = new GradientPaint(PANEL_W/2f - 120, 0, GameStyle.PURPLE_PRIMARY,
                                                PANEL_W/2f + 120, 0, GameStyle.PINK_ACCENT);
        g2.setPaint(grad);
        g2.drawString(title, PANEL_W/2 - fm.stringWidth(title)/2, 55);

        // Separator
        g2.setStroke(new BasicStroke(1f));
        g2.setPaint(new GradientPaint(60, 0, new Color(0,0,0,0), PANEL_W/2f, 0, GameStyle.PURPLE_PRIMARY));
        g2.drawLine(60, 70, PANEL_W/2, 70);
        g2.setPaint(new GradientPaint(PANEL_W/2f, 0, GameStyle.PINK_ACCENT, PANEL_W-60, 0, new Color(0,0,0,0)));
        g2.drawLine(PANEL_W/2, 70, PANEL_W - 60, 70);

        // Sub title
        g2.setFont(GameStyle.arabicFont(Font.PLAIN, 13));
        fm = g2.getFontMetrics();
        String sub = "اختر مستوى يناسب مهارتك";
        g2.setColor(GameStyle.TEXT_SECONDARY);
        g2.drawString(sub, PANEL_W/2 - fm.stringWidth(sub)/2, 88);
    }

    private void drawCards(Graphics2D g2) {
        int totalW = LEVELS.length * CARD_W + (LEVELS.length - 1) * CARD_GAP;
        int startX = (PANEL_W - totalW) / 2;

        for (int i = 0; i < LEVELS.length; i++) {
            AIPlayer.Difficulty d = LEVELS[i];
            float h = cardHover[i];
            int x = startX + i * (CARD_W + CARD_GAP);
            int y = CARDS_TOP + (int)(-12 * h); // lift on hover

            drawCard(g2, x, y, CARD_W, CARD_H, d, h);
        }
    }

    private void drawCard(Graphics2D g2, int x, int y, int w, int h,
                           AIPlayer.Difficulty d, float hov) {
        Color dc = d.color;

        // Shadow (deeper on hover)
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f + hov * 0.4f));
        g2.setColor(Color.BLACK);
        g2.fillRoundRect(x + 4, y + 8, w, h, 20, 20);
        g2.setComposite(AlphaComposite.SrcOver);

        // Card background
        float intensity = 0.08f + hov * 0.1f;
        g2.setColor(new Color(
                (int)(dc.getRed() * intensity),
                (int)(dc.getGreen() * intensity),
                (int)(dc.getBlue() * intensity)));
        g2.fillRoundRect(x, y, w, h, 20, 20);

        // Glow on hover
        if (hov > 0.01f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hov * 0.2f));
            for (int r = 12; r > 0; r -= 4) {
                g2.setColor(dc);
                g2.fillRoundRect(x - r, y - r, w + r*2, h + r*2, 20+r, 20+r);
            }
            g2.setComposite(AlphaComposite.SrcOver);
        }

        // Top colored strip
        GradientPaint strip = new GradientPaint(x, y, dc,
                x + w, y + 6, dc.darker());
        g2.setPaint(strip);
        g2.fillRoundRect(x, y, w, 6, 6, 6);

        // Border gradient
        g2.setStroke(new BasicStroke(1.5f + hov));
        g2.setPaint(new GradientPaint(x, y, dc,
                x + w, y + h, dc.darker()));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f + hov * 0.6f));
        g2.drawRoundRect(x, y, w - 1, h - 1, 20, 20);
        g2.setComposite(AlphaComposite.SrcOver);

        // Emoji / level icon
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        FontMetrics fm = g2.getFontMetrics();
        String em = d.emoji;
        g2.setColor(Color.WHITE);
        g2.drawString(em, x + (w - fm.stringWidth(em))/2, y + 68);

        // Level name
        g2.setFont(GameStyle.arabicFont(Font.BOLD, 20));
        fm = g2.getFontMetrics();
        g2.setColor(dc.brighter());
        if (hov > 0.01f) {
            // Glow on text
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hov * 0.5f));
            for (int r = 4; r > 0; r--) {
                g2.setColor(dc);
                g2.drawString(d.label, x + (w - fm.stringWidth(d.label))/2 + r, y + 102 + r);
            }
            g2.setComposite(AlphaComposite.SrcOver);
        }
        g2.setColor(dc.brighter());
        g2.drawString(d.label, x + (w - fm.stringWidth(d.label))/2, y + 102);

        // Divider line
        g2.setStroke(new BasicStroke(1));
        g2.setColor(new Color(dc.getRed(), dc.getGreen(), dc.getBlue(), 60));
        g2.drawLine(x + 16, y + 115, x + w - 16, y + 115);

        // Description
        g2.setFont(GameStyle.arabicFont(Font.PLAIN, 12));
        fm = g2.getFontMetrics();
        g2.setColor(GameStyle.TEXT_SECONDARY);
        g2.drawString(d.desc, x + (w - fm.stringWidth(d.desc))/2, y + 135);

        // "اختر" button area at bottom
        Color btnC = hov > 0.3f ? dc : new Color(50, 50, 90);
        g2.setPaint(new GradientPaint(x+20, y+h-50, btnC.darker(), x+20, y+h-20, btnC));
        g2.fillRoundRect(x + 20, y + h - 55, w - 40, 38, 12, 12);
        g2.setFont(GameStyle.arabicFont(Font.BOLD, 13));
        fm = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        String btn = hov > 0.1f ? "← ابدأ" : "اختر";
        g2.drawString(btn, x + (w - fm.stringWidth(btn))/2, y + h - 30);
    }

    private void drawFooter(Graphics2D g2) {
        g2.setFont(GameStyle.arabicFont(Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        String tip = "💡 الوضع الصعب: ذكاء اصطناعي لا يُهزم بخوارزمية Minimax";
        g2.setColor(GameStyle.TEXT_DIM);
        g2.drawString(tip, PANEL_W/2 - fm.stringWidth(tip)/2, PANEL_H - 18);
    }

    private int getCardAt(int mx, int my) {
        int totalW = LEVELS.length * CARD_W + (LEVELS.length - 1) * CARD_GAP;
        int startX = (PANEL_W - totalW) / 2;
        for (int i = 0; i < LEVELS.length; i++) {
            int x = startX + i * (CARD_W + CARD_GAP);
            int y = CARDS_TOP - 12; // account for max hover lift
            if (mx >= x && mx <= x + CARD_W && my >= y && my <= y + CARD_H + 12)
                return i;
        }
        return -1;
    }

    /** Show dialog and return chosen difficulty, or null if cancelled. */
    public static AIPlayer.Difficulty show(JFrame parent) {
        DifficultyDialog d = new DifficultyDialog(parent);
        d.setVisible(true);
        return d.selected;
    }
}
