package src;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * AI Player engine supporting 3 difficulty levels:
 *  EASY   - Fully random moves (makes mistakes constantly)
 *  MEDIUM - Wins/blocks obvious threats, otherwise random (50% smart)
 *  HARD   - Perfect Minimax (unbeatable)
 */
public class AIPlayer {

    public enum Difficulty {
        EASY("سهل", "🟢", "يلعب عشوائياً", new java.awt.Color(34, 197, 94)),
        MEDIUM("متوسط", "🟡", "يفكر أحياناً", new java.awt.Color(251, 191, 36)),
        HARD("صعب", "🔴", "لا يُهزم أبداً", new java.awt.Color(239, 68, 68));

        public final String label;
        public final String emoji;
        public final String desc;
        public final java.awt.Color color;

        Difficulty(String label, String emoji, String desc, java.awt.Color color) {
            this.label = label;
            this.emoji = emoji;
            this.desc = desc;
            this.color = color;
        }
    }

    private final Difficulty difficulty;
    private final Random rng = new Random();

    // Win combinations
    private static final int[][] WIN_COMBOS = {
        {0,1,2},{3,4,5},{6,7,8},
        {0,3,6},{1,4,7},{2,5,8},
        {0,4,8},{2,4,6}
    };

    public AIPlayer(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Difficulty getDifficulty() { return difficulty; }

    /**
     * Returns the best cell index to play for 'O' given the current board state.
     * board[i] = ' ', 'X', or 'O'
     */
    public int getMove(char[] board) {
        return switch (difficulty) {
            case EASY   -> easyMove(board);
            case MEDIUM -> mediumMove(board);
            case HARD   -> hardMove(board);
        };
    }

    // ─── EASY: pure random ───────────────────────────────────────────────────
    private int easyMove(char[] board) {
        List<Integer> empty = emptyCells(board);
        if (empty.isEmpty()) return -1;
        return empty.get(rng.nextInt(empty.size()));
    }

    // ─── MEDIUM: win/block, then 50% smart, 50% random ──────────────────────
    private int mediumMove(char[] board) {
        // Try to win immediately
        int win = findThreat(board, 'O');
        if (win >= 0) return win;

        // Block player from winning
        int block = findThreat(board, 'X');
        if (block >= 0) return block;

        // 50% chance of being smart (center/corners) vs random
        if (rng.nextFloat() > 0.5f) {
            if (board[4] == ' ') return 4;
            int[] corners = {0, 2, 6, 8};
            for (int c : corners) if (board[c] == ' ') return c;
        }

        return easyMove(board);
    }

    // ─── HARD: perfect Minimax with alpha-beta pruning ───────────────────────
    private int hardMove(char[] board) {
        int bestScore = Integer.MIN_VALUE;
        int bestMove = -1;
        char[] b = board.clone();

        for (int i = 0; i < 9; i++) {
            if (b[i] == ' ') {
                b[i] = 'O';
                int score = minimax(b, false, Integer.MIN_VALUE, Integer.MAX_VALUE, 0);
                b[i] = ' ';
                if (score > bestScore) {
                    bestScore = score;
                    bestMove = i;
                }
            }
        }
        return bestMove;
    }

    private int minimax(char[] board, boolean isMaximizing, int alpha, int beta, int depth) {
        int result = evaluate(board);
        if (result != 0) return result - depth * (result > 0 ? 1 : -1);
        if (emptyCells(board).isEmpty()) return 0;

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == ' ') {
                    board[i] = 'O';
                    best = Math.max(best, minimax(board, false, alpha, beta, depth + 1));
                    board[i] = ' ';
                    alpha = Math.max(alpha, best);
                    if (beta <= alpha) break;
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == ' ') {
                    board[i] = 'X';
                    best = Math.min(best, minimax(board, true, alpha, beta, depth + 1));
                    board[i] = ' ';
                    beta = Math.min(beta, best);
                    if (beta <= alpha) break;
                }
            }
            return best;
        }
    }

    /** Returns +10 if O wins, -10 if X wins, 0 otherwise */
    private int evaluate(char[] board) {
        for (int[] combo : WIN_COMBOS) {
            char c = board[combo[0]];
            if (c != ' ' && c == board[combo[1]] && c == board[combo[2]]) {
                return c == 'O' ? 10 : -10;
            }
        }
        return 0;
    }

    /** Finds a cell that gives 'sym' an immediate win. Returns -1 if none. */
    private int findThreat(char[] board, char sym) {
        char[] b = board.clone();
        for (int i = 0; i < 9; i++) {
            if (b[i] == ' ') {
                b[i] = sym;
                if (evaluate(b) != 0) { b[i] = ' '; return i; }
                b[i] = ' ';
            }
        }
        return -1;
    }

    private List<Integer> emptyCells(char[] board) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 9; i++) if (board[i] == ' ') list.add(i);
        return list;
    }
}
