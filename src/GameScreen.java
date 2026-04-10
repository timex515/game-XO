package src;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameScreen extends JFrame {
    // Game state
    private char[] board = new char[9];
    private boolean xTurn = true;
    private boolean vsAI;
    private AIPlayer aiPlayer;
    private boolean gameOver = false;
    private int[] winCombo = null;

    // Score
    private int scoreX = 0, scoreO = 0, scoreDraw = 0;

    // Animation
    private float[] cellAlpha = new float[9];
    private float[] cellScale = new float[9];
    private float winLineAlpha = 0f;
    private float resultAlpha = 0f;
    private String resultText = "";
    private Color resultColor = Color.WHITE;
    private Timer animTimer;
    private List<Particle> particles = new ArrayList<>();
    private Random rng = new Random();

    // Cells area
    private static final int BOARD_X = 150, BOARD_Y = 210;
    private static final int CELL_SIZE = 130;
    private static final int CELL_GAP = 8;

    // UI
    private JPanel boardPanel;
    private JButton restartBtn, menuBtn;
    private JLabel turnLabel, scoreXLabel, scoreOLabel, scoreDrawLabel;

    public GameScreen(boolean vsAI, AIPlayer.Difficulty difficulty) {
        this.vsAI = vsAI;
        if (vsAI) {
            AIPlayer.Difficulty d = (difficulty != null) ? difficulty : AIPlayer.Difficulty.MEDIUM;
            this.aiPlayer = new AIPlayer(d);
        }

        for (int i = 0; i < 9; i++) { board[i] = ' '; cellAlpha[i] = 0f; cellScale[i] = 1f; }

        String modeLabel = vsAI
                ? "🤖 ضد الذكاء الاصطناعي - " + aiPlayer.getDifficulty().label
                : "⚔️ لاعبَان";
        setTitle("لعبة إكس أو - " + modeLabel);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(740, 735);
        setLocationRelativeTo(null);
        setResizable(false);

        boardPanel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GameStyle.applyHints(g2);
                drawBackground(g2);
                drawHeader(g2);
                drawScoreBar(g2);
                drawBoard(g2);
                drawWinLine(g2);
                drawResult(g2);
                drawParticles(g2);
                g2.dispose();
            }
        };
        boardPanel.setBackground(GameStyle.BG_DARK);

        // Turn label
        turnLabel = new JLabel();
        turnLabel.setFont(GameStyle.arabicFont(Font.BOLD, 16));
        turnLabel.setForeground(GameStyle.TEXT_PRIMARY);
        turnLabel.setBounds(0, 170, 740, 35);
        turnLabel.setHorizontalAlignment(SwingConstants.CENTER);
        boardPanel.add(turnLabel);
        updateTurnLabel();

        // Score labels
        scoreXLabel = makeScoreLabel("0");
        scoreXLabel.setBounds(80, 103, 100, 40);
        boardPanel.add(scoreXLabel);

        scoreOLabel = makeScoreLabel("0");
        scoreOLabel.setBounds(560, 103, 100, 40);
        boardPanel.add(scoreOLabel);

        scoreDrawLabel = makeScoreLabel("0");
        scoreDrawLabel.setBounds(320, 103, 100, 40);
        boardPanel.add(scoreDrawLabel);

        // Difficulty badge (AI mode only)
        if (vsAI) {
            JLabel diffBadge = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    GameStyle.applyHints(g2);
                    AIPlayer.Difficulty d = aiPlayer.getDifficulty();
                    Color dc = d.color;

                    g2.setColor(new Color(dc.getRed(), dc.getGreen(), dc.getBlue(), 40));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.setColor(new Color(dc.getRed(), dc.getGreen(), dc.getBlue(), 120));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);

                    g2.setFont(GameStyle.arabicFont(Font.BOLD, 13));
                    FontMetrics fm = g2.getFontMetrics();
                    String txt = d.emoji + " " + d.label;
                    g2.setColor(dc.brighter());
                    g2.drawString(txt, getWidth()/2 - fm.stringWidth(txt)/2, getHeight()/2 + fm.getAscent()/3);
                    g2.dispose();
                }
            };
            diffBadge.setBounds(295, 167, 150, 30);
            boardPanel.add(diffBadge);
            // Move turn label up a bit to avoid overlap - already positioned above
        }

        // Restart button
        restartBtn = createButton("🔄 جولة جديدة");
        restartBtn.setBounds(170, 645, 175, 45);
        restartBtn.addActionListener(e -> resetGame());
        boardPanel.add(restartBtn);

        // Menu button
        menuBtn = createButton("🏠 القائمة");
        menuBtn.setBounds(395, 645, 175, 45);
        menuBtn.addActionListener(e -> goToMenu());
        boardPanel.add(menuBtn);

        // Mouse listener for board clicks
        boardPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (gameOver) return;
                if (vsAI && !xTurn) return;
                int cell = getCellAt(e.getX(), e.getY());
                if (cell >= 0 && board[cell] == ' ') {
                    makeMove(cell);
                }
            }
        });

        boardPanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) { boardPanel.repaint(); }
        });

        setContentPane(boardPanel);

        // Animation timer
        animTimer = new Timer(20, e -> {
            for (int i = 0; i < 9; i++) {
                if (board[i] != ' ' && cellAlpha[i] < 1f)
                    cellAlpha[i] = Math.min(1f, cellAlpha[i] + 0.08f);
                if (cellScale[i] > 1f) cellScale[i] = Math.max(1f, cellScale[i] - 0.05f);
            }
            if (gameOver) {
                winLineAlpha = Math.min(1f, winLineAlpha + 0.05f);
                resultAlpha  = Math.min(1f, resultAlpha  + 0.04f);
            }
            particles.removeIf(p -> !p.update());
            boardPanel.repaint();
        });
        animTimer.start();

        setVisible(true);
    }

    // ─── Drawing ─────────────────────────────────────────────────────────────

    private void drawBackground(Graphics2D g2) {
        int w = boardPanel.getWidth(), h = boardPanel.getHeight();
        g2.setPaint(GameStyle.bgGradient(w, h));
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(99, 102, 241, 8));
        g2.setStroke(new BasicStroke(1));
        for (int x = 0; x < w; x += 50) g2.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 50) g2.drawLine(0, y, w, y);

        RadialGradientPaint rg = new RadialGradientPaint(w / 2f, 0, 300,
                new float[]{0f, 1f}, new Color[]{new Color(99, 102, 241, 40), new Color(0, 0, 0, 0)});
        g2.setPaint(rg);
        g2.fillRect(0, 0, w, 300);
    }

    private void drawHeader(Graphics2D g2) {
        int w = boardPanel.getWidth();
        g2.setFont(GameStyle.arabicFont(Font.BOLD, 24));
        FontMetrics fm = g2.getFontMetrics();

        String modeStr = vsAI ? "🤖 ضد الذكاء الاصطناعي" : "⚔️ لاعبَان";
        GradientPaint grad = new GradientPaint(w/2f-100, 0, GameStyle.PURPLE_PRIMARY, w/2f+100, 0, GameStyle.PINK_ACCENT);
        g2.setPaint(grad);
        g2.drawString(modeStr, w/2 - fm.stringWidth(modeStr)/2, 48);
    }

    private void drawScoreBar(Graphics2D g2) {
        int w = boardPanel.getWidth();

        // Card bg
        g2.setColor(GameStyle.BG_CARD);
        g2.fillRoundRect(50, 70, w - 100, 85, 18, 18);
        g2.setColor(GameStyle.BORDER_COLOR);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(50, 70, w - 100, 85, 18, 18);

        // Colored strips at top of score sections
        g2.setPaint(new GradientPaint(50, 70, GameStyle.X_COLOR, 50+200, 70, new Color(0,0,0,0)));
        g2.fillRoundRect(50, 70, 5, 85, 5, 5);
        g2.setPaint(new GradientPaint(w-50-5, 70, new Color(0,0,0,0), w-50, 70, GameStyle.O_COLOR));
        g2.fillRoundRect(w-55, 70, 5, 85, 5, 5);

        // X label + score
        g2.setFont(GameStyle.arabicFont(Font.BOLD, 13));
        g2.setColor(GameStyle.X_COLOR);
        String xName = vsAI ? "أنت (X)" : "اللاعب X";
        g2.drawString(xName, 80, 93);

        // Draw label
        g2.setColor(GameStyle.GOLD_ACCENT);
        g2.setFont(GameStyle.arabicFont(Font.PLAIN, 12));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("تعادل", w/2 - fm.stringWidth("تعادل")/2, 93);

        // O label
        g2.setColor(GameStyle.O_COLOR);
        g2.setFont(GameStyle.arabicFont(Font.BOLD, 13));
        fm = g2.getFontMetrics();
        String oName = vsAI
                ? aiPlayer.getDifficulty().emoji + " الذكاء (O)"
                : "اللاعب O";
        g2.drawString(oName, w - 60 - fm.stringWidth(oName), 93);

        // VS divider
        g2.setFont(GameStyle.font(Font.BOLD, 14));
        g2.setColor(new Color(60, 60, 100));
        g2.drawString("VS", w/2 - 10, 128);
    }

    private void drawBoard(Graphics2D g2) {
        Point mousePos = boardPanel.getMousePosition();

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int i = row * 3 + col;
                int x = BOARD_X + col * (CELL_SIZE + CELL_GAP);
                int y = BOARD_Y + row * (CELL_SIZE + CELL_GAP);

                boolean isHovered = mousePos != null && getCellAt(mousePos.x, mousePos.y) == i;
                boolean isWinCell = winCombo != null && contains(winCombo, i);

                Color bgColor = isWinCell
                        ? new Color(40, 30, 80)
                        : isHovered && board[i] == ' ' && !gameOver && !(vsAI && !xTurn)
                        ? new Color(35, 35, 75)
                        : new Color(18, 18, 42);

                g2.setColor(bgColor);
                g2.fillRoundRect(x, y, CELL_SIZE, CELL_SIZE, 18, 18);

                if (isWinCell) {
                    g2.setPaint(new GradientPaint(x, y, GameStyle.PURPLE_PRIMARY, x+CELL_SIZE, y+CELL_SIZE, GameStyle.PINK_ACCENT));
                    g2.setStroke(new BasicStroke(2.5f));
                } else {
                    g2.setColor(isHovered && board[i] == ' ' && !gameOver
                            ? new Color(80, 80, 160) : GameStyle.BORDER_COLOR);
                    g2.setStroke(new BasicStroke(1.5f));
                }
                g2.drawRoundRect(x, y, CELL_SIZE, CELL_SIZE, 18, 18);

                // Ghost hover (only player's turn)
                if (isHovered && board[i] == ' ' && !gameOver && !(vsAI && !xTurn)) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.18f));
                    g2.setFont(GameStyle.font(Font.BOLD, 64));
                    FontMetrics fm = g2.getFontMetrics();
                    String ghost = xTurn ? "X" : "O";
                    g2.setColor(xTurn ? GameStyle.X_COLOR : GameStyle.O_COLOR);
                    g2.drawString(ghost, x + (CELL_SIZE - fm.stringWidth(ghost))/2, y + CELL_SIZE/2 + fm.getAscent()/2 - 10);
                    g2.setComposite(AlphaComposite.SrcOver);
                }

                if (board[i] != ' ') {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, cellAlpha[i]));
                    int cx = x + CELL_SIZE / 2;
                    int cy = y + CELL_SIZE / 2;
                    if (board[i] == 'X') drawX(g2, cx, cy, (int)(45 * cellScale[i]));
                    else                 drawO(g2, cx, cy, (int)(40 * cellScale[i]));
                    g2.setComposite(AlphaComposite.SrcOver);
                }
            }
        }
    }

    private void drawX(Graphics2D g2, int cx, int cy, int size) {
        g2.setColor(GameStyle.X_GLOW);
        g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx-size, cy-size, cx+size, cy+size);
        g2.drawLine(cx+size, cy-size, cx-size, cy+size);
        g2.setPaint(new GradientPaint(cx-size, cy-size, new Color(99,102,241), cx+size, cy+size, new Color(139,92,246)));
        g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx-size, cy-size, cx+size, cy+size);
        g2.drawLine(cx+size, cy-size, cx-size, cy+size);
    }

    private void drawO(Graphics2D g2, int cx, int cy, int radius) {
        g2.setColor(GameStyle.O_GLOW);
        g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(cx-radius, cy-radius, radius*2, radius*2);
        g2.setPaint(new GradientPaint(cx-radius, cy-radius, new Color(236,72,153), cx+radius, cy+radius, new Color(251,191,36)));
        g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(cx-radius, cy-radius, radius*2, radius*2);
    }

    private void drawWinLine(Graphics2D g2) {
        if (winCombo == null || winLineAlpha <= 0) return;
        int i0 = winCombo[0], i2 = winCombo[2];
        int x0 = BOARD_X + (i0%3)*(CELL_SIZE+CELL_GAP) + CELL_SIZE/2;
        int y0 = BOARD_Y + (i0/3)*(CELL_SIZE+CELL_GAP) + CELL_SIZE/2;
        int x2 = BOARD_X + (i2%3)*(CELL_SIZE+CELL_GAP) + CELL_SIZE/2;
        int y2 = BOARD_Y + (i2/3)*(CELL_SIZE+CELL_GAP) + CELL_SIZE/2;
        int xEnd = (int)(x0 + (x2-x0)*winLineAlpha);
        int yEnd = (int)(y0 + (y2-y0)*winLineAlpha);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, winLineAlpha));
        g2.setColor(new Color(255,255,255,40));
        g2.setStroke(new BasicStroke(20, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x0, y0, xEnd, yEnd);
        g2.setPaint(new GradientPaint(x0, y0, GameStyle.PURPLE_PRIMARY, xEnd, yEnd, GameStyle.PINK_ACCENT));
        g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x0, y0, xEnd, yEnd);
        g2.setComposite(AlphaComposite.SrcOver);
    }

    private void drawResult(Graphics2D g2) {
        if (!gameOver || resultAlpha <= 0) return;
        int w = boardPanel.getWidth();

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, resultAlpha));
        g2.setFont(GameStyle.arabicFont(Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(0,0,0,120));
        g2.drawString(resultText, w/2 - fm.stringWidth(resultText)/2 + 2, 620);
        g2.setColor(resultColor);
        g2.drawString(resultText, w/2 - fm.stringWidth(resultText)/2, 618);
        g2.setComposite(AlphaComposite.SrcOver);
    }

    private void drawParticles(Graphics2D g2) {
        for (Particle p : particles) p.draw(g2);
    }

    // ─── Game Logic ───────────────────────────────────────────────────────────

    private void makeMove(int cell) {
        board[cell] = xTurn ? 'X' : 'O';
        cellAlpha[cell] = 0f;
        cellScale[cell] = 1.4f;
        spawnParticles(cell, board[cell]);

        int[] win = checkWin();
        if (win != null) {
            winCombo = win;
            gameOver = true;
            if (xTurn) {
                resultText = vsAI ? "🎉 لقد فزت!" : "🎉 اللاعب X فاز!";
                resultColor = GameStyle.X_COLOR;
                scoreX++; scoreXLabel.setText(String.valueOf(scoreX));
            } else {
                resultText = vsAI
                        ? "🤖 الذكاء الاصطناعي فاز! [" + aiPlayer.getDifficulty().label + "]"
                        : "🎉 اللاعب O فاز!";
                resultColor = vsAI ? aiPlayer.getDifficulty().color : GameStyle.O_COLOR;
                scoreO++; scoreOLabel.setText(String.valueOf(scoreO));
            }
            spawnWinParticles(win);
        } else if (isBoardFull()) {
            gameOver = true;
            resultText = "🤝 تعادل!";
            resultColor = GameStyle.GOLD_ACCENT;
            scoreDraw++; scoreDrawLabel.setText(String.valueOf(scoreDraw));
        } else {
            xTurn = !xTurn;
            updateTurnLabel();
            if (vsAI && !xTurn) {
                // Show "thinking" delay based on difficulty
                int delay = switch (aiPlayer.getDifficulty()) {
                    case EASY   -> 300;
                    case MEDIUM -> 500;
                    case HARD   -> 750;
                };
                new Timer(delay, e -> {
                    aiMove();
                    ((Timer)e.getSource()).stop();
                }).start();
            }
        }
    }

    private void aiMove() {
        if (gameOver) return;
        int cell = aiPlayer.getMove(board);
        if (cell >= 0) makeMove(cell);
    }

    private static final int[][] WIN_COMBOS = {
        {0,1,2},{3,4,5},{6,7,8},
        {0,3,6},{1,4,7},{2,5,8},
        {0,4,8},{2,4,6}
    };

    private int[] checkWin() {
        for (int[] combo : WIN_COMBOS) {
            char c = board[combo[0]];
            if (c != ' ' && c == board[combo[1]] && c == board[combo[2]]) return combo;
        }
        return null;
    }

    private boolean isBoardFull() {
        for (char c : board) if (c == ' ') return false;
        return true;
    }

    private void resetGame() {
        board = new char[9];
        for (int i = 0; i < 9; i++) { board[i] = ' '; cellAlpha[i] = 0f; cellScale[i] = 1f; }
        winCombo = null; gameOver = false;
        winLineAlpha = 0f; resultAlpha = 0f; resultText = "";
        xTurn = true;
        particles.clear();
        updateTurnLabel();
    }

    private void goToMenu() {
        animTimer.stop();
        dispose();
        new MenuScreen();
    }

    private void updateTurnLabel() {
        if (gameOver) { turnLabel.setText(""); return; }
        if (xTurn) {
            turnLabel.setForeground(GameStyle.X_COLOR);
            turnLabel.setText("▶ " + (vsAI ? "دورك أنت (X)" : "دور اللاعب X"));
        } else {
            turnLabel.setForeground(GameStyle.O_COLOR);
            String aiLabel = vsAI ? "🤖 الذكاء الاصطناعي يفكر... (" + aiPlayer.getDifficulty().label + ")" : "دور اللاعب O";
            turnLabel.setText("▶ " + aiLabel);
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private int getCellAt(int mx, int my) {
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 3; col++) {
                int x = BOARD_X + col*(CELL_SIZE+CELL_GAP);
                int y = BOARD_Y + row*(CELL_SIZE+CELL_GAP);
                if (mx>=x && mx<=x+CELL_SIZE && my>=y && my<=y+CELL_SIZE)
                    return row*3+col;
            }
        return -1;
    }

    private boolean contains(int[] arr, int val) {
        for (int v : arr) if (v == val) return true;
        return false;
    }

    private void spawnParticles(int cell, char sym) {
        int cx = BOARD_X + (cell%3)*(CELL_SIZE+CELL_GAP) + CELL_SIZE/2;
        int cy = BOARD_Y + (cell/3)*(CELL_SIZE+CELL_GAP) + CELL_SIZE/2;
        Color c = sym == 'X' ? GameStyle.X_COLOR : GameStyle.O_COLOR;
        for (int i = 0; i < 8; i++) particles.add(new Particle(cx, cy, c, rng));
    }

    private void spawnWinParticles(int[] combo) {
        for (int idx : combo) {
            int cx = BOARD_X + (idx%3)*(CELL_SIZE+CELL_GAP) + CELL_SIZE/2;
            int cy = BOARD_Y + (idx/3)*(CELL_SIZE+CELL_GAP) + CELL_SIZE/2;
            for (int i = 0; i < 20; i++) particles.add(new Particle(cx, cy, GameStyle.GOLD_ACCENT, rng));
        }
    }

    private JLabel makeScoreLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(GameStyle.font(Font.BOLD, 30));
        l.setForeground(Color.WHITE);
        return l;
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text) {
            float hov = 0f;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) {
                        new Timer(16, ae -> { hov=Math.min(1f,hov+0.12f); repaint(); if(hov>=1)((Timer)ae.getSource()).stop(); }).start();
                    }
                    public void mouseExited(MouseEvent e) {
                        new Timer(16, ae -> { hov=Math.max(0f,hov-0.12f); repaint(); if(hov<=0)((Timer)ae.getSource()).stop(); }).start();
                    }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                GameStyle.applyHints(g2);
                int w=getWidth(), h=getHeight();
                Color c1 = lerp(new Color(40,40,90), GameStyle.PURPLE_PRIMARY, hov);
                Color c2 = lerp(new Color(60,60,130), GameStyle.PURPLE_LIGHT, hov);
                g2.setPaint(new GradientPaint(0,0,c1,0,h,c2));
                g2.fillRoundRect(0,0,w,h,14,14);
                g2.setColor(new Color(99,102,241,(int)(80+hov*120)));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0,0,w-1,h-1,14,14);
                g2.setFont(GameStyle.arabicFont(Font.BOLD,14));
                FontMetrics fm=g2.getFontMetrics();
                g2.setColor(Color.WHITE);
                g2.drawString(getText(),w/2-fm.stringWidth(getText())/2,h/2+fm.getAscent()/2-2);
                g2.dispose();
            }
            Color lerp(Color a, Color b, float t) {
                return new Color(
                    (int)(a.getRed()  +(b.getRed()  -a.getRed())  *t),
                    (int)(a.getGreen()+(b.getGreen()-a.getGreen())*t),
                    (int)(a.getBlue() +(b.getBlue() -a.getBlue()) *t));
            }
        };
        btn.setOpaque(false); btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ─── Particle ─────────────────────────────────────────────────────────────
    static class Particle {
        float x, y, vx, vy, life = 1f, size;
        Color color;
        Particle(int cx, int cy, Color c, Random rng) {
            x=cx; y=cy;
            double a=rng.nextDouble()*Math.PI*2;
            float spd=rng.nextFloat()*5+1;
            vx=(float)(Math.cos(a)*spd); vy=(float)(Math.sin(a)*spd);
            size=rng.nextFloat()*6+3; color=c;
        }
        boolean update() { x+=vx; y+=vy; vy+=0.15f; life-=0.022f; return life>0; }
        void draw(Graphics2D g2) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0,life)));
            g2.setColor(color);
            g2.fillOval((int)(x-size/2),(int)(y-size/2),(int)size,(int)size);
            g2.setComposite(AlphaComposite.SrcOver);
        }
    }
}
