package src;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.Timer;

public class MenuScreen extends JFrame {
    private float hoverAlpha1 = 0f, hoverAlpha2 = 0f, hoverAlpha3 = 0f;
    private boolean hover1, hover2, hover3;
    private float starAngle = 0f;
    private Timer animTimer;
    private JPanel contentPanel;
    private float[] starX = new float[50];
    private float[] starY = new float[50];
    private float[] starSize = new float[50];
    private float[] starBright = new float[50];
    private float[] starSpeed = new float[50];

    public MenuScreen() {
        setTitle("لعبة إكس أو الاحترافية");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        // Initialize star field
        for (int i = 0; i < 50; i++) {
            starX[i] = (float)(Math.random() * 700);
            starY[i] = (float)(Math.random() * 600);
            starSize[i] = (float)(Math.random() * 3 + 0.5f);
            starBright[i] = (float)(Math.random());
            starSpeed[i] = (float)(Math.random() * 0.02 + 0.005f);
        }

        contentPanel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GameStyle.applyHints(g2);
                int w = getWidth(), h = getHeight();

                // Background gradient
                g2.setPaint(GameStyle.bgGradient(w, h));
                g2.fillRect(0, 0, w, h);

                // Animated stars
                for (int i = 0; i < 50; i++) {
                    float bright = (float)(0.4 + 0.6 * Math.abs(Math.sin(starBright[i])));
                    starBright[i] += starSpeed[i];
                    g2.setColor(new Color(1f, 1f, 1f, bright * 0.7f));
                    g2.fillOval((int)starX[i], (int)starY[i], (int)starSize[i], (int)starSize[i]);
                }

                // Decorative grid lines
                g2.setColor(new Color(99, 102, 241, 12));
                g2.setStroke(new BasicStroke(1));
                for (int x = 0; x < w; x += 50) g2.drawLine(x, 0, x, h);
                for (int y = 0; y < h; y += 50) g2.drawLine(0, y, w, y);

                // Top glow arc
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
                RadialGradientPaint radial = new RadialGradientPaint(
                        w / 2f, -50, 400, new float[]{0f, 1f},
                        new Color[]{new Color(99, 102, 241), new Color(0, 0, 0, 0)});
                g2.setPaint(radial);
                g2.fillRect(0, 0, w, h / 2);
                g2.setComposite(AlphaComposite.SrcOver);

                // Logo area - XO big
                g2.setFont(GameStyle.font(Font.BOLD, 80));
                String xStr = "X";
                FontMetrics fm = g2.getFontMetrics();
                int logoX = w / 2 - fm.stringWidth("XO") / 2;
                // Draw X
                GameStyle.drawGlowText(g2, "X", logoX, 130,
                        GameStyle.PURPLE_PRIMARY, GameStyle.PURPLE_PRIMARY,
                        GameStyle.font(Font.BOLD, 80));
                // Draw O
                GameStyle.drawGlowText(g2, "O", logoX + fm.stringWidth("X"), 130,
                        GameStyle.PINK_ACCENT, GameStyle.PINK_ACCENT,
                        GameStyle.font(Font.BOLD, 80));

                // Subtitle line
                g2.setFont(GameStyle.arabicFont(Font.BOLD, 18));
                String subtitle = "لعبة إكس أو الاحترافية";
                fm = g2.getFontMetrics();
                GradientPaint textGrad = new GradientPaint(w/2f - 100, 0, GameStyle.PURPLE_PRIMARY,
                        w/2f + 100, 0, GameStyle.PINK_ACCENT);
                g2.setPaint(textGrad);
                g2.drawString(subtitle, w / 2 - fm.stringWidth(subtitle) / 2, 165);

                // Separator line
                g2.setPaint(new GradientPaint(w/2f - 150, 0, new Color(0,0,0,0),
                        w/2f, 0, GameStyle.PURPLE_PRIMARY));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(w/2 - 150, 185, w/2, 185);
                g2.setPaint(new GradientPaint(w/2f, 0, GameStyle.PINK_ACCENT,
                        w/2f+150, 0, new Color(0,0,0,0)));
                g2.drawLine(w/2, 185, w/2 + 150, 185);

                g2.dispose();
            }
        };

        // Button 1: Two Players
        GlowButton btn1 = createMenuButton("⚔️  لاعبَان", "مواجهة مع صديق", GameStyle.PURPLE_PRIMARY, GameStyle.PURPLE_LIGHT);
        btn1.setBounds(200, 215, 300, 80);
        btn1.addActionListener(e -> startGame(false));
        contentPanel.add(btn1);

        // Button 2: vs AI
        GlowButton btn2 = createMenuButton("🤖  ضد الذكاء الاصطناعي", "اختر مستوى الصعوبة", GameStyle.PINK_ACCENT, new Color(251, 113, 133));
        btn2.setBounds(200, 315, 300, 80);
        btn2.addActionListener(e -> startAIGame());
        contentPanel.add(btn2);

        // Button 3: Exit
        GlowButton btn3 = createMenuButton("🚪  خروج", "إلى اللقاء!", GameStyle.RED_ACCENT, new Color(220, 38, 38));
        btn3.setBounds(200, 415, 300, 80);
        btn3.addActionListener(e -> System.exit(0));
        contentPanel.add(btn3);

        // Version label
        JLabel version = new JLabel("الإصدار 1.0 | XO Pro");
        version.setFont(GameStyle.font(Font.PLAIN, 11));
        version.setForeground(GameStyle.TEXT_DIM);
        version.setBounds(0, 565, 700, 20);
        version.setHorizontalAlignment(SwingConstants.CENTER);
        contentPanel.add(version);

        setContentPane(contentPanel);

        // Star animation
        animTimer = new Timer(40, e -> contentPanel.repaint());
        animTimer.start();

        setVisible(true);
    }

    private GlowButton createMenuButton(String title, String sub, Color c1, Color c2) {
        return new GlowButton(title, sub, c1, c2);
    }

    private void startGame(boolean vsAI) {
        animTimer.stop();
        dispose();
        new GameScreen(vsAI, null);
    }

    private void startAIGame() {
        // Show difficulty picker dialog
        AIPlayer.Difficulty diff = DifficultyDialog.show(this);
        if (diff != null) {
            animTimer.stop();
            dispose();
            new GameScreen(true, diff);
        }
    }

    // Custom glowing button
    static class GlowButton extends JButton {
        private String subtitle;
        private Color c1, c2;
        private float hover = 0f;
        private Timer hoverTimer;

        GlowButton(String title, String subtitle, Color c1, Color c2) {
            super(title);
            this.subtitle = subtitle;
            this.c1 = c1;
            this.c2 = c2;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(Color.WHITE);
            setFont(GameStyle.arabicFont(Font.BOLD, 18));

            hoverTimer = new Timer(16, null);
            hoverTimer.addActionListener(e -> repaint());
            hoverTimer.start();

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    new Timer(16, ae -> {
                        hover = Math.min(1f, hover + 0.1f);
                        repaint();
                        if (hover >= 1f) ((Timer)ae.getSource()).stop();
                    }).start();
                }
                @Override public void mouseExited(MouseEvent e) {
                    new Timer(16, ae -> {
                        hover = Math.max(0f, hover - 0.1f);
                        repaint();
                        if (hover <= 0f) ((Timer)ae.getSource()).stop();
                    }).start();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            GameStyle.applyHints(g2);
            int w = getWidth(), h = getHeight();

            // Glow effect
            if (hover > 0) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hover * 0.3f));
                g2.setColor(c1);
                for (int r = 15; r > 0; r -= 3) {
                    g2.setColor(new Color(c1.getRed(), c1.getGreen(), c1.getBlue(), (int)(hover * 40)));
                    g2.fillRoundRect(-r, -r, w + r*2, h + r*2, 20 + r, 20 + r);
                }
                g2.setComposite(AlphaComposite.SrcOver);
            }

            // Background
            float b = 0.12f + hover * 0.1f;
            g2.setColor(new Color(c1.getRed()/255f * b, c1.getGreen()/255f * b, c1.getBlue()/255f * b, 1f));
            g2.fillRoundRect(0, 0, w, h, 18, 18);

            // Left accent bar
            GradientPaint accentGrad = new GradientPaint(0, 0, c1, 0, h, c2);
            g2.setPaint(accentGrad);
            g2.fillRoundRect(0, 0, 5, h, 5, 5);

            // Border
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f + hover * 0.5f));
            g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(0, 0, w-1, h-1, 18, 18);
            g2.setComposite(AlphaComposite.SrcOver);

            // Title text (right-aligned for Arabic)
            g2.setFont(GameStyle.arabicFont(Font.BOLD, 17));
            FontMetrics fm = g2.getFontMetrics();
            String text = getText();
            g2.setColor(Color.WHITE);
            g2.drawString(text, w - fm.stringWidth(text) - 20, h/2 - 4);

            // Subtitle
            g2.setFont(GameStyle.font(Font.PLAIN, 11));
            fm = g2.getFontMetrics();
            g2.setColor(new Color(180, 180, 220));
            g2.drawString(subtitle, w - fm.stringWidth(subtitle) - 20, h/2 + 14);

            g2.dispose();
        }
    }
}
