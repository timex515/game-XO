package src;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.Timer;

public class SplashScreen extends JFrame {
    private float alpha = 0f;
    private int phase = 0; // 0=fade in, 1=show, 2=fade out
    private Timer animTimer;
    private float particleAngle = 0f;
    private int[] particleX = new int[12];
    private int[] particleY = new int[12];
    private Color[] particleColors;

    public SplashScreen() {
        setUndecorated(true);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0));

        // Initialize particles
        particleColors = new Color[]{
            new Color(99, 102, 241), new Color(168, 85, 247),
            new Color(236, 72, 153), new Color(14, 165, 233),
            new Color(34, 197, 94), new Color(251, 191, 36)
        };

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                // Background
                GradientPaint bgGrad = new GradientPaint(0, 0, new Color(10, 10, 30),
                        getWidth(), getHeight(), new Color(20, 10, 50));
                g2.setPaint(bgGrad);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

                // Border glow
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.8f));
                g2.setStroke(new BasicStroke(3f));
                GradientPaint borderGrad = new GradientPaint(0, 0, new Color(99, 102, 241),
                        getWidth(), getHeight(), new Color(236, 72, 153));
                g2.setPaint(borderGrad);
                g2.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 28, 28);

                // Orbiting particles
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.9f));
                int cx = getWidth() / 2, cy = getHeight() / 2;
                for (int i = 0; i < 12; i++) {
                    double angle = Math.toRadians(particleAngle + i * 30);
                    double r = 170 + Math.sin(Math.toRadians(particleAngle * 2 + i * 45)) * 30;
                    int px = (int) (cx + r * Math.cos(angle));
                    int py = (int) (cy + r * Math.sin(angle));
                    Color pc = particleColors[i % particleColors.length];
                    g2.setColor(new Color(pc.getRed(), pc.getGreen(), pc.getBlue(), 150));
                    int size = 6 + (i % 3) * 2;
                    g2.fillOval(px - size / 2, py - size / 2, size, size);
                }

                // Glow circle in back
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * 0.15f));
                g2.setColor(new Color(99, 102, 241));
                g2.fillOval(cx - 120, cy - 120, 240, 240);

                // X and O letters
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                Font bigFont = new Font("Segoe UI", Font.BOLD, 120);
                g2.setFont(bigFont);
                FontMetrics fm = g2.getFontMetrics();

                // X with gradient
                GradientPaint xGrad = new GradientPaint(cx - 100, cy - 80, new Color(99, 102, 241),
                        cx - 20, cy + 60, new Color(168, 85, 247));
                g2.setPaint(xGrad);
                String xStr = "X";
                g2.drawString(xStr, cx - 115, cy + 40);

                // O with gradient
                GradientPaint oGrad = new GradientPaint(cx + 20, cy - 80, new Color(236, 72, 153),
                        cx + 100, cy + 60, new Color(251, 191, 36));
                g2.setPaint(oGrad);
                g2.drawString("O", cx + 10, cy + 40);

                // Title text
                g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
                String title = "لعبة إكس أو الاحترافية";
                fm = g2.getFontMetrics();
                g2.setColor(new Color(200, 200, 255));
                g2.drawString(title, cx - fm.stringWidth(title) / 2, cy + 100);

                // Sub text
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                String sub = "جاري التحميل...";
                fm = g2.getFontMetrics();
                g2.setColor(new Color(130, 130, 200));
                g2.drawString(sub, cx - fm.stringWidth(sub) / 2, cy + 135);

                // Loading bar
                g2.setColor(new Color(40, 40, 80));
                g2.fillRoundRect(cx - 100, cy + 150, 200, 8, 8, 8);
                float progress = Math.min(1f, alpha + (phase == 1 ? 0.3f : 0f));
                GradientPaint barGrad = new GradientPaint(cx - 100, 0, new Color(99, 102, 241),
                        cx + 100, 0, new Color(236, 72, 153));
                g2.setPaint(barGrad);
                g2.fillRoundRect(cx - 100, cy + 150, (int)(200 * progress), 8, 8, 8);

                g2.dispose();
            }
        };
        panel.setOpaque(false);
        setContentPane(panel);
        setVisible(true);

        // Animation timer
        int[] tick = {0};
        animTimer = new Timer(20, e -> {
            tick[0]++;
            particleAngle += 1.5f;

            if (phase == 0) {
                alpha = Math.min(1f, alpha + 0.03f);
                if (alpha >= 1f) phase = 1;
            } else if (phase == 1) {
                if (tick[0] > 120) phase = 2;
            } else {
                alpha = Math.max(0f, alpha - 0.04f);
                if (alpha <= 0f) {
                    animTimer.stop();
                    dispose();
                    new MenuScreen();
                }
            }
            repaint();
        });
        animTimer.start();
    }
}
