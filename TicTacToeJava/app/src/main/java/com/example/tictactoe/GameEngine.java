package com.example.tictactoe;

import java.util.Arrays;

/**
 * ═══════════════════════════════════════════════════════════════
 *  TicTacToe GameEngine  –  Pure Java, zero Android dependencies
 *  Fully testable with plain JUnit.
 *
 *  Validation rules enforced by validateInput():
 *    EMPTY_INPUT    – null, "", "   ", "\t", "\n", "\r\n"
 *    INVALID_TYPE   – letters, symbols, unicode digits, scientific
 *                     notation (1e1), Infinity, NaN, true floats (3.5)
 *                     mixed strings ("2a"), emoji, very long strings
 *    NEGATIVE       – any value whose integer part < 0  (e.g. -1, -99)
 *    OUT_OF_RANGE   – 0, ≥10, Integer.MAX_VALUE, Long overflow
 *    NONE           – valid integer 1-9
 *                     "1.0" accepted as 1  (whole-float UX choice)
 *                     "+5" accepted as 5
 *                     " 5 " (padded spaces) accepted as 5
 *
 *  makeMove() rules:
 *    - GAME_OVER    – move rejected if game already finished
 *    - OUT_OF_RANGE – position < 1 or > 9
 *    - CELL_OCCUPIED– cell already has X or O
 *    - Win check runs BEFORE draw check (last-move win beats draw)
 *    - Turn advances ONLY on a successful move
 *    - Move count increments ONLY on a successful move
 * ═══════════════════════════════════════════════════════════════
 */
public class GameEngine {

    // ── Constants ────────────────────────────────────────────────────────────

    public static final String PLAYER_X  = "X";
    public static final String PLAYER_O  = "O";
    public static final String EMPTY     = "";
    public static final int    BOARD_SIZE = 9;

    /** All 8 winning combinations (0-indexed board positions). */
    public static final int[][] WIN_COMBINATIONS = {
        {0, 1, 2},   // Row 1
        {3, 4, 5},   // Row 2
        {6, 7, 8},   // Row 3
        {0, 3, 6},   // Col 1
        {1, 4, 7},   // Col 2
        {2, 5, 8},   // Col 3
        {0, 4, 8},   // Diagonal TL→BR
        {2, 4, 6}    // Diagonal TR→BL
    };

    // ── Enumerations ─────────────────────────────────────────────────────────

    public enum GameState {
        IN_PROGRESS,
        X_WINS,
        O_WINS,
        DRAW
    }

    public enum InputError {
        NONE,
        OUT_OF_RANGE,    // value < 1 or > 9 (including 0)
        NEGATIVE,        // value < 0
        INVALID_TYPE,    // non-integer, float, symbol, letter, scientific, Infinity, NaN
        EMPTY_INPUT,     // blank / whitespace-only / null
        CELL_OCCUPIED,   // cell already filled
        GAME_OVER        // game has finished, no more moves
    }

    // ── Inner Result Classes ──────────────────────────────────────────────────

    /** Result returned by validateInput(). */
    public static class ValidationResult {
        public final InputError error;
        public final int        value;   // -1 if not NONE

        public ValidationResult(InputError error, int value) {
            this.error = error;
            this.value = value;
        }

        public boolean isValid() { return error == InputError.NONE; }
    }

    /** Result returned by makeMove(). */
    public static class MoveResult {
        public final boolean    success;
        public final String     errorMessage;
        public final GameState  gameState;
        public final int[]      winningCombination;  // null if no win yet
        public final String     currentPlayer;
        public final String[]   board;               // snapshot copy

        public MoveResult(boolean success,
                          String errorMessage,
                          GameState gameState,
                          int[] winningCombination,
                          String currentPlayer,
                          String[] board) {
            this.success            = success;
            this.errorMessage       = errorMessage;
            this.gameState          = gameState;
            // Defensive copy so callers cannot mutate engine state
            this.winningCombination = (winningCombination != null)
                                       ? Arrays.copyOf(winningCombination, winningCombination.length)
                                       : null;
            this.currentPlayer      = currentPlayer;
            this.board              = Arrays.copyOf(board, board.length);
        }
    }

    // ── Internal State ────────────────────────────────────────────────────────

    private final String[] board = new String[BOARD_SIZE];
    private String    currentPlayer;
    private GameState gameState;
    private int       moveCount;
    private int[]     winningCombination;

    // ── Constructor ───────────────────────────────────────────────────────────

    public GameEngine() {
        reset();
    }

    // ── Public Accessors ─────────────────────────────────────────────────────

    /** Full board reset — TC4, TC45, TC46. */
    public void reset() {
        Arrays.fill(board, EMPTY);
        currentPlayer      = PLAYER_X;
        gameState          = GameState.IN_PROGRESS;
        moveCount          = 0;
        winningCombination = null;
    }

    /** Defensive copy of board (callers cannot tamper with internal state). */
    public String[] getBoard() {
        return Arrays.copyOf(board, BOARD_SIZE);
    }

    public String    getCurrentPlayer()    { return currentPlayer; }
    public GameState getGameState()        { return gameState; }
    public int       getMoveCount()        { return moveCount; }

    /** Returns a defensive copy of the winning combination, or null. */
    public int[] getWinningCombination() {
        return (winningCombination != null)
               ? Arrays.copyOf(winningCombination, winningCombination.length)
               : null;
    }

    public boolean isBoardFull() { return moveCount == BOARD_SIZE; }

    /** Returns true only for positions 1-9 that are currently empty. */
    public boolean isCellEmpty(int position) {
        return position >= 1 && position <= 9 && board[position - 1].equals(EMPTY);
    }

    /** Returns cell value at position 1-9, or EMPTY for out-of-range. */
    public String getCellValue(int position) {
        return (position >= 1 && position <= 9) ? board[position - 1] : EMPTY;
    }

    /** Returns true if the given player currently satisfies a win combo. */
    public boolean hasPlayerWon(String player) {
        return checkWin(player) != null;
    }

    // ── Input Validation ─────────────────────────────────────────────────────

    /**
     * Validates a raw String input coming from the UI / user.
     *
     * Handles every edge-case:
     *   null                → EMPTY_INPUT
     *   ""  "   " "\t" "\n" → EMPTY_INPUT
     *   "A" "#" "hello"     → INVALID_TYPE
     *   "1e1" "2E3"         → INVALID_TYPE  (scientific notation)
     *   "Infinity" "-Inf"   → INVALID_TYPE
     *   "NaN"               → INVALID_TYPE
     *   "3.5" "0.5"         → INVALID_TYPE  (true fractional float)
     *   "1.0" "2.0"         → NONE / value=1  (whole float → accepted)
     *   "+5"                → NONE / value=5  (leading plus)
     *   " 5 " "\t5"         → NONE / value=5  (whitespace padding)
     *   "09"                → NONE / value=9  (leading zero)
     *   "-1" "-99"          → NEGATIVE
     *   "0"  "10" "100"     → OUT_OF_RANGE
     *   "2147483648"        → OUT_OF_RANGE   (Long overflow guard)
     *   "٥" (arabic-5)      → INVALID_TYPE
     *   "a".repeat(1000)    → INVALID_TYPE
     */
    public ValidationResult validateInput(String input) {

        // ── 1. Null / empty / whitespace-only ────────────────────────────────
        if (input == null || input.trim().isEmpty()) {
            return new ValidationResult(InputError.EMPTY_INPUT, -1);
        }

        String trimmed = input.trim();

        // ── 2. Reject scientific notation BEFORE trying to parse ─────────────
        //   "1e1", "2E3", "1.5e2" etc.
        if (trimmed.toLowerCase().contains("e")) {
            return new ValidationResult(InputError.INVALID_TYPE, -1);
        }

        // ── 3. Reject "Infinity", "-Infinity", "+Infinity" ───────────────────
        if (trimmed.equalsIgnoreCase("infinity")     ||
            trimmed.equalsIgnoreCase("+infinity")    ||
            trimmed.equalsIgnoreCase("-infinity")    ||
            trimmed.equalsIgnoreCase("inf")          ||
            trimmed.equalsIgnoreCase("+inf")         ||
            trimmed.equalsIgnoreCase("-inf")) {
            return new ValidationResult(InputError.INVALID_TYPE, -1);
        }

        // ── 4. Reject "NaN" ──────────────────────────────────────────────────
        if (trimmed.equalsIgnoreCase("nan")) {
            return new ValidationResult(InputError.INVALID_TYPE, -1);
        }

        // ── 5. Attempt numeric parse via Double.parseDouble ──────────────────
        //   Catches: letters, symbols, unicode digits (٥), mixed (2a), emoji
        double number;
        try {
            number = Double.parseDouble(trimmed);
        } catch (NumberFormatException ex) {
            return new ValidationResult(InputError.INVALID_TYPE, -1);
        }

        // ── 6. Guard against Infinity / NaN surviving parseDouble ─────────────
        //   (e.g. MAX_VALUE * 2 overflow, though already caught above)
        if (Double.isInfinite(number) || Double.isNaN(number)) {
            return new ValidationResult(InputError.INVALID_TYPE, -1);
        }

        // ── 7. Reject true fractional floats (3.5, 0.5, 9.9) ─────────────────
        //      Accept whole floats: 1.0 → 1, 5.0 → 5
        if (number != Math.floor(number)) {
            return new ValidationResult(InputError.INVALID_TYPE, -1);
        }

        // ── 8. Convert to long to handle values beyond Integer.MAX_VALUE ───────
        long longVal = (long) number;

        // ── 9. Negative check ─────────────────────────────────────────────────
        if (longVal < 0) {
            return new ValidationResult(InputError.NEGATIVE, -1);
        }

        // ── 10. Range check: must be 1–9 ──────────────────────────────────────
        if (longVal < 1 || longVal > 9) {
            return new ValidationResult(InputError.OUT_OF_RANGE, -1);
        }

        // ── 11. Valid ─────────────────────────────────────────────────────────
        return new ValidationResult(InputError.NONE, (int) longVal);
    }

    // ── Move Execution ────────────────────────────────────────────────────────

    /**
     * Attempts to place the current player's symbol at the given position (1-9).
     *
     * @param position 1-indexed board position
     * @return MoveResult with success flag, error message, new game state, etc.
     */
    public MoveResult makeMove(int position) {

        // ── Game already over (win or draw) ───────────────────────────────────
        if (gameState != GameState.IN_PROGRESS) {
            return new MoveResult(
                false,
                "Game is already over. Please restart.",
                gameState,
                winningCombination,
                currentPlayer,
                getBoard()
            );
        }

        // ── Out-of-range position ─────────────────────────────────────────────
        int index = position - 1;
        if (index < 0 || index >= BOARD_SIZE) {
            return new MoveResult(
                false,
                "Position " + position + " is out of range. Choose 1–9.",
                gameState,
                null,
                currentPlayer,
                getBoard()
            );
        }

        // ── Cell already occupied ─────────────────────────────────────────────
        if (!board[index].equals(EMPTY)) {
            return new MoveResult(
                false,
                "Cell " + position + " is already taken. Choose another.",
                gameState,
                null,
                currentPlayer,
                getBoard()
            );
        }

        // ── Place the symbol ──────────────────────────────────────────────────
        board[index] = currentPlayer;
        moveCount++;

        // ── Win check — MUST run before draw check ────────────────────────────
        int[] winCombo = checkWin(currentPlayer);
        if (winCombo != null) {
            winningCombination = winCombo;
            gameState = currentPlayer.equals(PLAYER_X) ? GameState.X_WINS : GameState.O_WINS;
            return new MoveResult(true, "", gameState, winningCombination, currentPlayer, getBoard());
        }

        // ── Draw check ────────────────────────────────────────────────────────
        if (moveCount == BOARD_SIZE) {
            gameState = GameState.DRAW;
            return new MoveResult(true, "", GameState.DRAW, null, currentPlayer, getBoard());
        }

        // ── Advance turn ──────────────────────────────────────────────────────
        currentPlayer = currentPlayer.equals(PLAYER_X) ? PLAYER_O : PLAYER_X;
        return new MoveResult(true, "", GameState.IN_PROGRESS, null, currentPlayer, getBoard());
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    /**
     * Checks whether the given player has completed any win combination.
     * @return the winning combo (0-indexed) or null.
     */
    private int[] checkWin(String player) {
        for (int[] combo : WIN_COMBINATIONS) {
            if (board[combo[0]].equals(player) &&
                board[combo[1]].equals(player) &&
                board[combo[2]].equals(player)) {
                return combo;
            }
        }
        return null;
    }
}
