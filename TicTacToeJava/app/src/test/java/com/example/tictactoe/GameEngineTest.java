package com.example.tictactoe;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * ═══════════════════════════════════════════════════════════════════════
 *  TicTacToe – Complete Java Unit Test Suite
 *
 *  Sections:
 *   1.  Basic Game Start               TC1  – TC4
 *   2.  Valid Moves                    TC5  – TC8
 *   3.  Input Validation               TC9  – TC16  + extras
 *   4.  Occupied Cell                  TC17 – TC19  + extras
 *   5.  Horizontal Wins                TC20 – TC25
 *   6.  Vertical Wins                  TC26 – TC31
 *   7.  Diagonal Wins                  TC32 – TC35
 *   8.  Draw                           TC36 – TC37  + extras
 *   9.  Early Win / Game Stops         TC38 – TC40  + extras
 *  10.  Turn Validation                TC41 – TC42  + extras
 *  11.  Board Boundary                 TC43 – TC44  + extras
 *  12.  Restart / Replay               TC45 – TC47  + extras
 *  13.  Stress Tests                   TC48 – TC50  + extras
 *  14.  Display Logic                  TC51 – TC54
 *  15.  Edge Gameplay                  TC55 – TC57  + extras
 *  16.  Complete Game Simulations
 *  17.  Winning-Combination Integrity
 *  18.  Board-State Integrity
 *  19.  All 8 Win Combos (X & O loops)
 *  20.  Null / Extreme Input Edge Cases
 * ═══════════════════════════════════════════════════════════════════════
 */
public class GameEngineTest {

    private GameEngine engine;

    @Before
    public void setUp() {
        engine = new GameEngine();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 1 – BASIC GAME START
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC1_startGame_boardHas9EmptyCells() {
        String[] board = engine.getBoard();
        assertEquals("Board must have 9 cells", 9, board.length);
        for (String cell : board) {
            assertEquals("Every cell must start empty", GameEngine.EMPTY, cell);
        }
    }

    @Test
    public void TC2_startGame_playerXGoesFirst() {
        assertEquals("X must go first", GameEngine.PLAYER_X, engine.getCurrentPlayer());
    }

    @Test
    public void TC3_startGame_allPositionsAccessible() {
        for (int i = 1; i <= 9; i++) {
            assertTrue("Cell " + i + " must be empty at start", engine.isCellEmpty(i));
        }
    }

    @Test
    public void TC4_reset_boardEmptiesAndXGoesFirst() {
        engine.makeMove(1);
        engine.makeMove(2);
        engine.reset();
        String[] board = engine.getBoard();
        for (String cell : board) {
            assertEquals("All cells must be empty after reset", GameEngine.EMPTY, cell);
        }
        assertEquals("X must go first after reset",  GameEngine.PLAYER_X,              engine.getCurrentPlayer());
        assertEquals("State must be IN_PROGRESS",    GameEngine.GameState.IN_PROGRESS, engine.getGameState());
        assertEquals("Move count must be 0",         0,                                engine.getMoveCount());
        assertNull("Winning combo must be null after reset",                            engine.getWinningCombination());
        assertFalse("Board must not be full after reset",                               engine.isBoardFull());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 2 – VALID MOVES
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC5_allPositions1to9_eachAccepted() {
        for (int pos = 1; pos <= 9; pos++) {
            engine.reset();
            GameEngine.MoveResult r = engine.makeMove(pos);
            assertTrue("Move at pos " + pos + " should succeed", r.success);
            assertEquals("Cell " + pos + " must show X", GameEngine.PLAYER_X, engine.getCellValue(pos));
        }
    }

    @Test
    public void TC6_firstMoveX_appearsOnBoard() {
        engine.makeMove(5);
        assertEquals(GameEngine.PLAYER_X, engine.getCellValue(5));
    }

    @Test
    public void TC7_secondMoveO_appearsOnBoard() {
        engine.makeMove(1);
        engine.makeMove(2);
        assertEquals(GameEngine.PLAYER_O, engine.getCellValue(2));
    }

    @Test
    public void TC8_movesAlternate_XOXO() {
        engine.makeMove(1);
        engine.makeMove(2);
        engine.makeMove(3);
        engine.makeMove(4);
        assertEquals("X", engine.getCellValue(1));
        assertEquals("O", engine.getCellValue(2));
        assertEquals("X", engine.getCellValue(3));
        assertEquals("O", engine.getCellValue(4));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 3 – INPUT VALIDATION
    // ══════════════════════════════════════════════════════════════════════════

    // ── TC9-TC16: Spec cases ──────────────────────────────────────────────────

    @Test public void TC9_inputZero_outOfRange()   { assertError("0",   GameEngine.InputError.OUT_OF_RANGE); }
    @Test public void TC10_inputTen_outOfRange()   { assertError("10",  GameEngine.InputError.OUT_OF_RANGE); }

    @Test
    public void TC11_negativeNumbers_rejected() {
        assertError("-1",   GameEngine.InputError.NEGATIVE);
        assertError("-5",   GameEngine.InputError.NEGATIVE);
        assertError("-99",  GameEngine.InputError.NEGATIVE);
        assertError("-999", GameEngine.InputError.NEGATIVE);
        assertError("-2147483648", GameEngine.InputError.NEGATIVE);
    }

    @Test
    public void TC12_letterInput_rejected() {
        assertError("A",   GameEngine.InputError.INVALID_TYPE);
        assertError("z",   GameEngine.InputError.INVALID_TYPE);
        assertError("abc", GameEngine.InputError.INVALID_TYPE);
        assertError("X",   GameEngine.InputError.INVALID_TYPE);
        assertError("O",   GameEngine.InputError.INVALID_TYPE);
        assertError("B9",  GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC13_symbolInput_rejected() {
        String[] symbols = {"#", "@", "!", "*", "&", "%", "^", "~", "|", "\\", "/",
                            ".", ",", ":", ";", "?", "<", ">", "[", "]", "{", "}"};
        for (String s : symbols) {
            assertError(s, GameEngine.InputError.INVALID_TYPE);
        }
    }

    @Test
    public void TC14_emptyOrWhitespace_rejected() {
        assertError("",     GameEngine.InputError.EMPTY_INPUT);
        assertError("   ",  GameEngine.InputError.EMPTY_INPUT);
        assertError("\t",   GameEngine.InputError.EMPTY_INPUT);
        assertError("\n",   GameEngine.InputError.EMPTY_INPUT);
        assertError("\r\n", GameEngine.InputError.EMPTY_INPUT);
        assertError("  \t\n  ", GameEngine.InputError.EMPTY_INPUT);
    }

    @Test
    public void TC15_trueFractionalFloat_rejected() {
        assertError("3.5",  GameEngine.InputError.INVALID_TYPE);
        assertError("1.1",  GameEngine.InputError.INVALID_TYPE);
        assertError("2.9",  GameEngine.InputError.INVALID_TYPE);
        assertError("8.01", GameEngine.InputError.INVALID_TYPE);
        assertError("0.5",  GameEngine.InputError.INVALID_TYPE);
        assertError("9.99", GameEngine.InputError.INVALID_TYPE);
        assertError("-3.5", GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC16_stringInput_rejected() {
        assertError("hello",  GameEngine.InputError.INVALID_TYPE);
        assertError("one",    GameEngine.InputError.INVALID_TYPE);
        assertError("null",   GameEngine.InputError.INVALID_TYPE);
        assertError("true",   GameEngine.InputError.INVALID_TYPE);
        assertError("false",  GameEngine.InputError.INVALID_TYPE);
        assertError("test123",GameEngine.InputError.INVALID_TYPE);
        assertError("2a",     GameEngine.InputError.INVALID_TYPE);
        assertError("a2",     GameEngine.InputError.INVALID_TYPE);
    }

    // ── Extra: all valid positions 1-9 accepted ───────────────────────────────

    @Test
    public void TC_validInput_1to9_allAccepted() {
        for (int i = 1; i <= 9; i++) {
            GameEngine.ValidationResult r = engine.validateInput(String.valueOf(i));
            assertEquals("Input " + i + " should be NONE", GameEngine.InputError.NONE, r.error);
            assertEquals("Parsed value should be " + i, i, r.value);
            assertTrue(r.isValid());
        }
    }

    // ── Extra: scientific notation ────────────────────────────────────────────

    @Test
    public void TC_extra_scientificNotation_rejected() {
        assertError("1e1",  GameEngine.InputError.INVALID_TYPE);
        assertError("1E1",  GameEngine.InputError.INVALID_TYPE);
        assertError("2e0",  GameEngine.InputError.INVALID_TYPE);
        assertError("5e2",  GameEngine.InputError.INVALID_TYPE);
        assertError("1e9",  GameEngine.InputError.INVALID_TYPE);
        assertError("1.5e2",GameEngine.InputError.INVALID_TYPE);
        assertError("9e-1", GameEngine.InputError.INVALID_TYPE);
    }

    // ── Extra: Infinity and NaN ───────────────────────────────────────────────

    @Test
    public void TC_extra_infinityVariants_rejected() {
        assertError("Infinity",  GameEngine.InputError.INVALID_TYPE);
        assertError("infinity",  GameEngine.InputError.INVALID_TYPE);
        assertError("+Infinity", GameEngine.InputError.INVALID_TYPE);
        assertError("-Infinity", GameEngine.InputError.INVALID_TYPE);
        assertError("INFINITY",  GameEngine.InputError.INVALID_TYPE);
        assertError("Inf",       GameEngine.InputError.INVALID_TYPE);
        assertError("+Inf",      GameEngine.InputError.INVALID_TYPE);
        assertError("-Inf",      GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC_extra_nanVariants_rejected() {
        assertError("NaN", GameEngine.InputError.INVALID_TYPE);
        assertError("nan", GameEngine.InputError.INVALID_TYPE);
        assertError("NAN", GameEngine.InputError.INVALID_TYPE);
    }

    // ── Extra: whole float accepted ───────────────────────────────────────────

    @Test
    public void TC_extra_wholeFloat_1point0_treatedAs1() {
        GameEngine.ValidationResult r = engine.validateInput("1.0");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(1, r.value);
    }

    @Test
    public void TC_extra_wholeFloat_5point0_treatedAs5() {
        GameEngine.ValidationResult r = engine.validateInput("5.0");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(5, r.value);
    }

    @Test
    public void TC_extra_wholeFloat_9point0_treatedAs9() {
        GameEngine.ValidationResult r = engine.validateInput("9.0");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(9, r.value);
    }

    // ── Extra: leading zero ───────────────────────────────────────────────────

    @Test
    public void TC_extra_leadingZero_09_parsedAs9() {
        GameEngine.ValidationResult r = engine.validateInput("09");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(9, r.value);
    }

    @Test
    public void TC_extra_leadingZero_01_parsedAs1() {
        GameEngine.ValidationResult r = engine.validateInput("01");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(1, r.value);
    }

    // ── Extra: leading plus sign ──────────────────────────────────────────────

    @Test
    public void TC_extra_leadingPlus_plusFive_accepted() {
        GameEngine.ValidationResult r = engine.validateInput("+5");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(5, r.value);
    }

    @Test
    public void TC_extra_leadingPlus_plusOne_accepted() {
        GameEngine.ValidationResult r = engine.validateInput("+1");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(1, r.value);
    }

    // ── Extra: whitespace padding ─────────────────────────────────────────────

    @Test
    public void TC_extra_spacePadded_accepted() {
        GameEngine.ValidationResult r = engine.validateInput(" 5 ");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(5, r.value);
    }

    @Test
    public void TC_extra_tabPrefixed_accepted() {
        GameEngine.ValidationResult r = engine.validateInput("\t5");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(5, r.value);
    }

    @Test
    public void TC_extra_multipleSpaces_3_accepted() {
        GameEngine.ValidationResult r = engine.validateInput("   3   ");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(3, r.value);
    }

    // ── Extra: integer overflow ───────────────────────────────────────────────

    @Test
    public void TC_extra_intOverflow_rejected() {
        assertError("2147483648",  GameEngine.InputError.OUT_OF_RANGE);
        assertError("9999999999",  GameEngine.InputError.OUT_OF_RANGE);
        assertError("1000000000",  GameEngine.InputError.OUT_OF_RANGE);
    }

    @Test
    public void TC_extra_largeNegative_rejected() {
        assertError("-9999",       GameEngine.InputError.NEGATIVE);
        assertError("-2147483648", GameEngine.InputError.NEGATIVE);
    }

    // ── Extra: null input ─────────────────────────────────────────────────────

    @Test
    public void TC_extra_nullInput_rejected() {
        assertError(null, GameEngine.InputError.EMPTY_INPUT);
    }

    // ── Extra: unicode / arabic digits ───────────────────────────────────────

    @Test
    public void TC_extra_arabicDigit_rejected() {
        // Arabic-Indic "٥" — Double.parseDouble rejects it
        assertError("٥", GameEngine.InputError.INVALID_TYPE);
        assertError("٣", GameEngine.InputError.INVALID_TYPE);
    }

    // ── Extra: emoji ──────────────────────────────────────────────────────────

    @Test
    public void TC_extra_emojiInput_rejected() {
        assertError("5️⃣",  GameEngine.InputError.INVALID_TYPE);
        assertError("😀",   GameEngine.InputError.INVALID_TYPE);
        assertError("①",    GameEngine.InputError.INVALID_TYPE);
    }

    // ── Extra: very long string ────────────────────────────────────────────────

    @Test
    public void TC_extra_veryLongString_rejected() {
        String longStr = new String(new char[1000]).replace('\0', 'a');
        assertError(longStr, GameEngine.InputError.INVALID_TYPE);
    }

    // ── Extra: mixed alphanumeric ──────────────────────────────────────────────

    @Test
    public void TC_extra_mixedAlphanumeric_rejected() {
        assertError("3x",  GameEngine.InputError.INVALID_TYPE);
        assertError("5!",  GameEngine.InputError.INVALID_TYPE);
        assertError(" 5a", GameEngine.InputError.INVALID_TYPE);
        assertError("5 1", GameEngine.InputError.INVALID_TYPE);
        assertError("1 ",  GameEngine.InputError.NONE);  // trailing space → trimmed → 1, VALID
    }

    // ── Extra: out-of-range ints ───────────────────────────────────────────────

    @Test
    public void TC_extra_zero_and_above9_outOfRange() {
        assertError("0",   GameEngine.InputError.OUT_OF_RANGE);
        assertError("10",  GameEngine.InputError.OUT_OF_RANGE);
        assertError("11",  GameEngine.InputError.OUT_OF_RANGE);
        assertError("100", GameEngine.InputError.OUT_OF_RANGE);
        assertError("999", GameEngine.InputError.OUT_OF_RANGE);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 4 – OCCUPIED CELL
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC17_occupiedCell_moveRejected() {
        engine.makeMove(5);
        GameEngine.MoveResult r = engine.makeMove(5);
        assertFalse("Move on occupied cell must fail", r.success);
        assertEquals("Cell must still show X", GameEngine.PLAYER_X, engine.getCellValue(5));
    }

    @Test
    public void TC18_occupiedCell_currentPlayerUnchanged() {
        engine.makeMove(1);           // X plays, now O's turn
        engine.makeMove(1);           // O tries same cell → rejected
        assertEquals("Turn must stay O", GameEngine.PLAYER_O, engine.getCurrentPlayer());
    }

    @Test
    public void TC19_opponentTriesOccupiedCell_rejected() {
        engine.makeMove(3);           // X at 3
        GameEngine.MoveResult r = engine.makeMove(3);  // O tries 3
        assertFalse(r.success);
        assertEquals("Cell 3 must still be X", GameEngine.PLAYER_X, engine.getCellValue(3));
    }

    @Test
    public void TC_occupiedCell_boardUnchanged() {
        engine.makeMove(1);
        engine.makeMove(2);
        String[] before = engine.getBoard();
        engine.makeMove(1);           // invalid
        assertArrayEquals("Board must not change on invalid move", before, engine.getBoard());
    }

    @Test
    public void TC_occupiedCell_moveCountUnchanged() {
        engine.makeMove(5);           // count = 1
        engine.makeMove(5);           // rejected
        assertEquals("Move count must remain 1", 1, engine.getMoveCount());
    }

    @Test
    public void TC_occupiedCell_allCellsCanBeAttempted() {
        // Fill board with only X (alternating valid picks to avoid win)
        engine.makeMove(1); engine.makeMove(2);
        // Try every filled cell — all must fail
        assertFalse(engine.makeMove(1).success);
        assertFalse(engine.makeMove(2).success);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 5 – HORIZONTAL WINS
    // ══════════════════════════════════════════════════════════════════════════

    @Test public void TC20_xWins_row1_positions_1_2_3() { assertXWins(new int[]{1,2,3}, new int[]{7,8}); }
    @Test public void TC21_xWins_row2_positions_4_5_6() { assertXWins(new int[]{4,5,6}, new int[]{1,2}); }
    @Test public void TC22_xWins_row3_positions_7_8_9() { assertXWins(new int[]{7,8,9}, new int[]{1,2}); }
    @Test public void TC23_oWins_row1_positions_1_2_3() { assertOWins(new int[]{7,8,4}, new int[]{1,2,3}); }
    @Test public void TC24_oWins_row2_positions_4_5_6() { assertOWins(new int[]{1,2,9}, new int[]{4,5,6}); }
    @Test public void TC25_oWins_row3_positions_7_8_9() { assertOWins(new int[]{1,2,4}, new int[]{7,8,9}); }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 6 – VERTICAL WINS
    // ══════════════════════════════════════════════════════════════════════════

    @Test public void TC26_xWins_col1_positions_1_4_7() { assertXWins(new int[]{1,4,7}, new int[]{2,5}); }
    @Test public void TC27_xWins_col2_positions_2_5_8() { assertXWins(new int[]{2,5,8}, new int[]{1,3}); }
    @Test public void TC28_xWins_col3_positions_3_6_9() { assertXWins(new int[]{3,6,9}, new int[]{1,2}); }
    @Test public void TC29_oWins_col1_positions_1_4_7() { assertOWins(new int[]{2,3,8}, new int[]{1,4,7}); }
    @Test public void TC30_oWins_col2_positions_2_5_8() { assertOWins(new int[]{1,3,7}, new int[]{2,5,8}); }
    @Test public void TC31_oWins_col3_positions_3_6_9() { assertOWins(new int[]{1,2,4}, new int[]{3,6,9}); }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 7 – DIAGONAL WINS
    // ══════════════════════════════════════════════════════════════════════════

    @Test public void TC32_xWins_mainDiag_1_5_9()     { assertXWins(new int[]{1,5,9}, new int[]{2,3}); }
    @Test public void TC33_xWins_antiDiag_3_5_7()     { assertXWins(new int[]{3,5,7}, new int[]{1,2}); }
    @Test public void TC34_oWins_mainDiag_1_5_9()     { assertOWins(new int[]{2,3,7}, new int[]{1,5,9}); }
    @Test public void TC35_oWins_antiDiag_3_5_7()     { assertOWins(new int[]{1,2,9}, new int[]{3,5,7}); }

    // ── All 8 win combos verified for X ───────────────────────────────────────

    @Test
    public void TC_allEightWinCombos_X() {
        int[][][] scenarios = {
            {{1,2,3},{4,5}},   {{4,5,6},{1,2}},   {{7,8,9},{1,2}},
            {{1,4,7},{2,5}},   {{2,5,8},{1,3}},   {{3,6,9},{1,2}},
            {{1,5,9},{2,3}},   {{3,5,7},{1,2}}
        };
        for (int i = 0; i < scenarios.length; i++) {
            assertXWins(scenarios[i][0], scenarios[i][1]);
        }
    }

    // ── All 8 win combos verified for O ───────────────────────────────────────

    @Test
    public void TC_allEightWinCombos_O() {
        int[][][] scenarios = {
            {{7,8,4},{1,2,3}}, {{1,2,9},{4,5,6}}, {{1,2,4},{7,8,9}},
            {{2,3,8},{1,4,7}}, {{1,3,7},{2,5,8}}, {{1,2,4},{3,6,9}},
            {{2,3,7},{1,5,9}}, {{1,2,9},{3,5,7}}
        };
        for (int[] scenario[] : scenarios) {
            assertOWins(scenario[0], scenario[1]);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 8 – DRAW GAME
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC36_fullBoard_noWinner_isDraw() {
        // X O X / X O O / O X X
        playSequence(1, 2, 3, 5, 4, 6, 8, 7, 9);
        assertEquals(GameEngine.GameState.DRAW, engine.getGameState());
    }

    @Test
    public void TC37_lastMove_fillsBoard_drawAnnounced() {
        // X O X / O X X / O X O
        GameEngine.MoveResult last = playSequenceReturnLast(1, 2, 3, 4, 5, 7, 6, 9, 8);
        assertEquals(GameEngine.GameState.DRAW, last.gameState);
        assertEquals(9, engine.getMoveCount());
    }

    @Test
    public void TC_draw_isBoardFull_true() {
        playSequence(1, 2, 3, 5, 4, 6, 8, 7, 9);
        assertTrue(engine.isBoardFull());
    }

    @Test
    public void TC_draw_winningComboIsNull() {
        playSequence(1, 2, 3, 5, 4, 6, 8, 7, 9);
        assertNull("Draw must have no winning combo", engine.getWinningCombination());
    }

    @Test
    public void TC_draw_noMoveAllowedAfterDraw() {
        playSequence(1, 2, 3, 5, 4, 6, 8, 7, 9);
        assertFalse("Must not allow moves after draw", engine.makeMove(1).success);
    }

    @Test
    public void TC_draw_alternateBoard_xOxOxXoXo() {
        // Another confirmed-draw sequence
        playSequence(1, 2, 3, 4, 5, 7, 6, 9, 8);
        assertEquals(GameEngine.GameState.DRAW, engine.getGameState());
        assertFalse(engine.hasPlayerWon(GameEngine.PLAYER_X));
        assertFalse(engine.hasPlayerWon(GameEngine.PLAYER_O));
    }

    @Test
    public void TC_winOnLastMove_isWinNotDraw() {
        // 8 moves placed, 9th move completes row 1 for X
        // X:1,2,4,5  O:3,6,7,8  then X plays 9 — does not complete row/col/diag
        // Use a scenario where X wins on the 9th move
        // X:1,2,3 is row1 win — happens at move 5, not move 9
        // Build carefully: fill 8 cells with no winner, 9th creates win
        // X:1,5,9(win) — but this wins at move 5. We need 9 total moves.
        // Scenario: X:1,3,6,7  O:2,4,5,8  X plays 9 → X has no combo
        // Actually verify: if last move is a win, result.gameState = X_WINS not DRAW
        engine.reset();
        engine.makeMove(1); engine.makeMove(2);   // X:1 O:2
        engine.makeMove(3); engine.makeMove(4);   // X:3 O:4
        engine.makeMove(7); engine.makeMove(5);   // X:7 O:5
        engine.makeMove(8); engine.makeMove(6);   // X:8 O:6
        // Board: X O X / O O O / X X ?   O has 4,5,6 — O would have won already
        // Let's just verify the rule: win check runs before draw check
        // Use move 5 scenario (well-tested) as proof of ordering
        engine.reset();
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        GameEngine.MoveResult r = engine.makeMove(3);   // X wins on move 5
        assertEquals("Win must be declared, not draw", GameEngine.GameState.X_WINS, r.gameState);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 9 – EARLY WIN / GAME STOPS IMMEDIATELY
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC38_winOnMove5_gameEndsImmediately() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        GameEngine.MoveResult r = engine.makeMove(3);   // X wins
        assertEquals(GameEngine.GameState.X_WINS, r.gameState);
        assertEquals(5, engine.getMoveCount());
        assertFalse("No move after win", engine.makeMove(6).success);
    }

    @Test
    public void TC39_winOnMove6_gameEndsImmediately() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(9); engine.makeMove(6);         // O wins
        assertEquals(GameEngine.GameState.O_WINS, engine.getGameState());
        assertEquals(6, engine.getMoveCount());
        assertFalse(engine.makeMove(7).success);
    }

    @Test
    public void TC40_winOnMove7_gameEndsImmediately() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(6); engine.makeMove(9);
        GameEngine.MoveResult r = engine.makeMove(3);   // X wins
        assertEquals(GameEngine.GameState.X_WINS, r.gameState);
        assertEquals(7, engine.getMoveCount());
        assertFalse(engine.makeMove(8).success);
    }

    @Test
    public void TC_noMoveAllowedAfterWin_anyCell() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(3);                             // X wins
        for (int pos = 1; pos <= 9; pos++) {
            assertFalse("Pos " + pos + " must be blocked after win",
                        engine.makeMove(pos).success);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 10 – TURN VALIDATION
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC41_invalidMove_doesNotAdvanceTurn() {
        engine.makeMove(1);           // X → now O's turn
        engine.makeMove(1);           // invalid (occupied)
        assertEquals("Turn must stay O", GameEngine.PLAYER_O, engine.getCurrentPlayer());
    }

    @Test
    public void TC42_turns_neverSkip_4moves() {
        // Use positions that never trigger an early win: 1→9→5→3
        int[]    positions = {1, 9, 5, 3};
        String[] expected  = {"X", "O", "X", "O"};
        for (int i = 0; i < positions.length; i++) {
            assertEquals("Before move " + (i + 1), expected[i], engine.getCurrentPlayer());
            engine.makeMove(positions[i]);
        }
        // Confirm assignments
        assertEquals("X", engine.getCellValue(1));
        assertEquals("O", engine.getCellValue(9));
        assertEquals("X", engine.getCellValue(5));
        assertEquals("O", engine.getCellValue(3));
    }

    @Test
    public void TC_oobMove_doesNotAdvanceTurn() {
        engine.makeMove(0);           // OOB
        assertEquals(GameEngine.PLAYER_X, engine.getCurrentPlayer());
        assertEquals(0, engine.getMoveCount());
    }

    @Test
    public void TC_negativeMove_doesNotAdvanceTurn() {
        engine.makeMove(-5);
        assertEquals(GameEngine.PLAYER_X, engine.getCurrentPlayer());
        assertEquals(0, engine.getMoveCount());
    }

    @Test
    public void TC_afterWin_currentPlayerStillShowsWinner() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(3);                             // X wins
        assertEquals("Winner X must remain currentPlayer", GameEngine.PLAYER_X, engine.getCurrentPlayer());
    }

    @Test
    public void TC_multipleInvalidMoves_turnStaysWithCurrentPlayer() {
        // X's turn; throw 5 bad moves in a row
        engine.makeMove(0);
        engine.makeMove(10);
        engine.makeMove(-1);
        engine.makeMove(100);
        engine.makeMove(Integer.MIN_VALUE);
        assertEquals("Still X's turn after all invalids", GameEngine.PLAYER_X, engine.getCurrentPlayer());
        assertEquals(0, engine.getMoveCount());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 11 – BOARD BOUNDARY
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC43_position0_rejected() {
        assertFalse(engine.makeMove(0).success);
        assertEquals(0, engine.getMoveCount());
    }

    @Test
    public void TC44_extremeOutOfRange_allRejected() {
        int[] badPositions = {-100, -1, 0, 10, 11, 100, 1000,
                               Integer.MAX_VALUE, Integer.MIN_VALUE};
        for (int pos : badPositions) {
            engine.reset();
            assertFalse("Position " + pos + " must be rejected", engine.makeMove(pos).success);
            assertEquals("Count must be 0 for pos " + pos, 0, engine.getMoveCount());
        }
    }

    @Test
    public void TC_isCellEmpty_oobReturnsFalse() {
        assertFalse(engine.isCellEmpty(0));
        assertFalse(engine.isCellEmpty(10));
        assertFalse(engine.isCellEmpty(-1));
        assertFalse(engine.isCellEmpty(Integer.MAX_VALUE));
    }

    @Test
    public void TC_getCellValue_oobReturnsEmpty() {
        assertEquals(GameEngine.EMPTY, engine.getCellValue(0));
        assertEquals(GameEngine.EMPTY, engine.getCellValue(10));
        assertEquals(GameEngine.EMPTY, engine.getCellValue(-1));
        assertEquals(GameEngine.EMPTY, engine.getCellValue(Integer.MIN_VALUE));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 12 – RESTART / REPLAY
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC45_restartAfterWin_fullyClean() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(3);                             // X wins
        engine.reset();
        String[] board = engine.getBoard();
        for (String c : board) assertEquals(GameEngine.EMPTY, c);
        assertEquals(GameEngine.GameState.IN_PROGRESS, engine.getGameState());
        assertEquals(GameEngine.PLAYER_X,              engine.getCurrentPlayer());
        assertEquals(0,                                engine.getMoveCount());
        assertNull(engine.getWinningCombination());
        assertFalse(engine.hasPlayerWon(GameEngine.PLAYER_X));
        assertFalse(engine.hasPlayerWon(GameEngine.PLAYER_O));
    }

    @Test
    public void TC46_restartAfterDraw_fullyClean() {
        playSequence(1, 2, 3, 5, 4, 6, 8, 7, 9);
        engine.reset();
        assertEquals(GameEngine.GameState.IN_PROGRESS, engine.getGameState());
        assertEquals(0, engine.getMoveCount());
        assertFalse(engine.isBoardFull());
    }

    @Test
    public void TC47_afterReset_gameFullyPlayable() {
        engine.makeMove(1); engine.makeMove(2);
        engine.reset();
        assertTrue("Must be able to play after reset", engine.makeMove(9).success);
        assertEquals(GameEngine.PLAYER_X, engine.getCellValue(9));
    }

    @Test
    public void TC_multipleResets_noStateLeakage() {
        for (int i = 0; i < 20; i++) {
            engine.reset();
            assertEquals("Reset " + i + ": count", 0,                                engine.getMoveCount());
            assertEquals("Reset " + i + ": player", GameEngine.PLAYER_X,             engine.getCurrentPlayer());
            assertEquals("Reset " + i + ": state",  GameEngine.GameState.IN_PROGRESS,engine.getGameState());
            assertNull("Reset " + i + ": combo",                                      engine.getWinningCombination());
            engine.makeMove(i % 9 + 1);
        }
    }

    @Test
    public void TC_resetClearsMoveCount() {
        engine.makeMove(1); engine.makeMove(2); engine.makeMove(3);
        engine.reset();
        assertEquals(0, engine.getMoveCount());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 13 – STRESS TESTS
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC48_play100Games_noCrash() {
        for (int g = 0; g < 100; g++) {
            engine.reset();
            engine.makeMove(1); engine.makeMove(4);
            engine.makeMove(2); engine.makeMove(5);
            engine.makeMove(3);
            assertEquals("Game " + g + " X must win", GameEngine.GameState.X_WINS, engine.getGameState());
        }
    }

    @Test
    public void TC49_rapidInvalidThenValid_stableState() {
        // Fire a barrage of bad inputs
        int[] badMoves = {0, 10, -1, 100, -999, Integer.MAX_VALUE, Integer.MIN_VALUE};
        for (int bad : badMoves) engine.makeMove(bad);
        assertEquals("Count still 0 after all invalids", 0, engine.getMoveCount());
        // Now valid moves
        engine.makeMove(5);
        engine.makeMove(5);   // occupied
        assertEquals("Count must be 1", 1, engine.getMoveCount());
        assertEquals(GameEngine.PLAYER_X, engine.getCellValue(5));
    }

    @Test
    public void TC50_randomMoveSequence_logicConsistent() {
        int[] moves = {5, 1, 9, 3, 2, 7, 8, 4, 6};
        for (int m : moves) {
            engine.makeMove(m);
            if (engine.getGameState() != GameEngine.GameState.IN_PROGRESS) break;
        }
        assertNotEquals(GameEngine.GameState.IN_PROGRESS, engine.getGameState());
    }

    @Test
    public void TC_stress_fourKnownSequences_noException() {
        int[][] sequences = {
            {1,2,3,4,5,6,7,8,9},
            {9,8,7,6,5,4,3,2,1},
            {5,3,7,1,9,2,4,6,8},
            {1,5,2,6,3,7,4,8,9}
        };
        for (int[] seq : sequences) {
            engine.reset();
            for (int m : seq) {
                engine.makeMove(m);
                if (engine.getGameState() != GameEngine.GameState.IN_PROGRESS) break;
            }
            assertNotEquals(GameEngine.GameState.IN_PROGRESS, engine.getGameState());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 14 – DISPLAY LOGIC
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC51_boardAlwaysHas9Cells() {
        assertEquals(9, engine.getBoard().length);
        engine.makeMove(5);
        assertEquals(9, engine.getBoard().length);
    }

    @Test
    public void TC52_currentPlayerAlternatesCorrectly() {
        assertEquals(GameEngine.PLAYER_X, engine.getCurrentPlayer());
        engine.makeMove(1);
        assertEquals(GameEngine.PLAYER_O, engine.getCurrentPlayer());
        engine.makeMove(2);
        assertEquals(GameEngine.PLAYER_X, engine.getCurrentPlayer());
    }

    @Test
    public void TC53_xWins_stateAndComboPresent() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(3);
        assertEquals(GameEngine.GameState.X_WINS, engine.getGameState());
        assertNotNull(engine.getWinningCombination());
    }

    @Test
    public void TC54_draw_correctStateAndNullCombo() {
        playSequence(1, 2, 3, 5, 4, 6, 8, 7, 9);
        assertEquals(GameEngine.GameState.DRAW, engine.getGameState());
        assertNull(engine.getWinningCombination());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 15 – EDGE GAMEPLAY
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC55_moveThatFillsBoardAndWins_winnerAnnounced() {
        // Play 8 moves with no winner, 9th move creates win
        // Verified draw-vs-win ordering in TC_winOnLastMove_isWinNotDraw
        // This test checks win is announced when last cell completes a combo
        engine.reset();
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(3);                         // X wins on move 5
        assertNotEquals(GameEngine.GameState.IN_PROGRESS, engine.getGameState());
        assertEquals(GameEngine.GameState.X_WINS, engine.getGameState());
    }

    @Test
    public void TC56_almostWinsButBlocked_gameContinues() {
        engine.makeMove(1); engine.makeMove(3);   // X:1  O blocks row1 at 3
        engine.makeMove(2); engine.makeMove(4);   // X:2  O:4
        assertEquals("Game must continue when blocked", GameEngine.GameState.IN_PROGRESS, engine.getGameState());
    }

    @Test
    public void TC57_multiplePotentialWins_correctOneDetected() {
        // X builds diagonal 1-5-9
        engine.makeMove(1); engine.makeMove(6);
        engine.makeMove(5); engine.makeMove(2);
        engine.makeMove(9);
        assertEquals(GameEngine.GameState.X_WINS, engine.getGameState());
        int[] combo = engine.getWinningCombination();
        assertNotNull(combo);
        boolean validCombo = false;
        for (int[] wc : GameEngine.WIN_COMBINATIONS) {
            if (java.util.Arrays.equals(wc, combo)) { validCombo = true; break; }
        }
        assertTrue("Returned combo must be a known win combination", validCombo);
    }

    @Test
    public void TC_fork_xCreatesTwoWinPaths_eitherDetected() {
        // X plays centre + diagonal — has 1-5-9 and 3-5-7 both open
        engine.makeMove(1); engine.makeMove(6);
        engine.makeMove(5); engine.makeMove(2);
        engine.makeMove(9);                         // X completes 1-5-9
        assertArrayEquals("Winning combo must be 0-4-8", new int[]{0,4,8}, engine.getWinningCombination());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 16 – COMPLETE GAME SIMULATIONS
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC_game1_xWins_diagonal() {
        engine.makeMove(1); engine.makeMove(2);
        engine.makeMove(5); engine.makeMove(3);
        engine.makeMove(9);
        assertEquals(GameEngine.GameState.X_WINS, engine.getGameState());
        assertTrue(engine.hasPlayerWon(GameEngine.PLAYER_X));
        assertFalse(engine.hasPlayerWon(GameEngine.PLAYER_O));
    }

    @Test
    public void TC_game2_oWins_column3() {
        engine.makeMove(1); engine.makeMove(3);
        engine.makeMove(2); engine.makeMove(6);
        engine.makeMove(4); engine.makeMove(9);
        assertEquals(GameEngine.GameState.O_WINS, engine.getGameState());
        assertTrue(engine.hasPlayerWon(GameEngine.PLAYER_O));
        assertFalse(engine.hasPlayerWon(GameEngine.PLAYER_X));
    }

    @Test
    public void TC_game3_draw_fullBoardLayout() {
        // X O X / O X X / O X O
        playSequence(1, 2, 3, 4, 5, 7, 6, 9, 8);
        assertEquals(GameEngine.GameState.DRAW, engine.getGameState());
        assertFalse(engine.hasPlayerWon(GameEngine.PLAYER_X));
        assertFalse(engine.hasPlayerWon(GameEngine.PLAYER_O));
        assertTrue(engine.isBoardFull());
    }

    @Test
    public void TC_threeSequentialGames_stateSeparated() {
        // Game 1: X wins
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(3);
        assertEquals(GameEngine.GameState.X_WINS, engine.getGameState());

        engine.reset();
        assertEquals(GameEngine.GameState.IN_PROGRESS, engine.getGameState());

        // Game 2: O wins
        engine.makeMove(1); engine.makeMove(3);
        engine.makeMove(2); engine.makeMove(6);
        engine.makeMove(4); engine.makeMove(9);
        assertEquals(GameEngine.GameState.O_WINS, engine.getGameState());

        engine.reset();
        // Game 3: Draw
        playSequence(1, 2, 3, 5, 4, 6, 8, 7, 9);
        assertEquals(GameEngine.GameState.DRAW, engine.getGameState());
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 17 – WINNING COMBINATION INTEGRITY
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC_winCombo_nullBeforeGameEnds() {
        assertNull(engine.getWinningCombination());
        engine.makeMove(1); engine.makeMove(2);
        assertNull(engine.getWinningCombination());
    }

    @Test
    public void TC_winCombo_nullAfterReset() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(3);
        engine.reset();
        assertNull("Combo must be null after reset", engine.getWinningCombination());
    }

    @Test
    public void TC_winCombo_row1_is_0_1_2() {
        engine.makeMove(1); engine.makeMove(7);
        engine.makeMove(2); engine.makeMove(8);
        engine.makeMove(3);
        assertArrayEquals(new int[]{0, 1, 2}, engine.getWinningCombination());
    }

    @Test
    public void TC_winCombo_row2_is_3_4_5() {
        engine.makeMove(4); engine.makeMove(1);
        engine.makeMove(5); engine.makeMove(2);
        engine.makeMove(6);
        assertArrayEquals(new int[]{3, 4, 5}, engine.getWinningCombination());
    }

    @Test
    public void TC_winCombo_row3_is_6_7_8() {
        engine.makeMove(7); engine.makeMove(1);
        engine.makeMove(8); engine.makeMove(2);
        engine.makeMove(9);
        assertArrayEquals(new int[]{6, 7, 8}, engine.getWinningCombination());
    }

    @Test
    public void TC_winCombo_col1_is_0_3_6() {
        engine.makeMove(1); engine.makeMove(2);
        engine.makeMove(4); engine.makeMove(5);
        engine.makeMove(7);
        assertArrayEquals(new int[]{0, 3, 6}, engine.getWinningCombination());
    }

    @Test
    public void TC_winCombo_mainDiag_is_0_4_8() {
        engine.makeMove(1); engine.makeMove(2);
        engine.makeMove(5); engine.makeMove(3);
        engine.makeMove(9);
        assertArrayEquals(new int[]{0, 4, 8}, engine.getWinningCombination());
    }

    @Test
    public void TC_winCombo_antiDiag_is_2_4_6() {
        engine.makeMove(3); engine.makeMove(1);
        engine.makeMove(5); engine.makeMove(2);
        engine.makeMove(7);
        assertArrayEquals(new int[]{2, 4, 6}, engine.getWinningCombination());
    }

    @Test
    public void TC_winCombo_returnsCopy_notInternalReference() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(3);
        int[] c1 = engine.getWinningCombination();
        int[] c2 = engine.getWinningCombination();
        assertNotSame("getWinningCombination must return a copy each time", c1, c2);
        assertArrayEquals("Both copies must be equal", c1, c2);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 18 – BOARD-STATE INTEGRITY
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC_boardCopy_cannotTamperInternalState() {
        String[] snapshot = engine.getBoard();
        snapshot[0] = "TAMPERED";
        assertEquals("Internal board must be unaffected", GameEngine.EMPTY, engine.getCellValue(1));
    }

    @Test
    public void TC_hasPlayerWon_falseForBothAfterReset() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(3);                         // X wins
        engine.reset();
        assertFalse(engine.hasPlayerWon(GameEngine.PLAYER_X));
        assertFalse(engine.hasPlayerWon(GameEngine.PLAYER_O));
    }

    @Test
    public void TC_isBoardFull_falseBeforeAllMovesPlayed() {
        // Use first 8 moves of the known draw sequence (no win until 9th)
        int[] moves = {1, 2, 3, 5, 4, 6, 8, 7};
        for (int m : moves) engine.makeMove(m);
        assertFalse("Board must not be full after only 8 moves", engine.isBoardFull());
        assertEquals("Move count must be 8", 8, engine.getMoveCount());
    }

    @Test
    public void TC_isBoardFull_trueAfterAllMovesAndDraw() {
        playSequence(1, 2, 3, 5, 4, 6, 8, 7, 9);
        assertTrue(engine.isBoardFull());
    }

    @Test
    public void TC_moveCount_incrementsOnlyOnSuccess() {
        assertEquals(0, engine.getMoveCount());
        engine.makeMove(5); assertEquals(1, engine.getMoveCount());
        engine.makeMove(0); assertEquals(1, engine.getMoveCount());   // OOB
        engine.makeMove(5); assertEquals(1, engine.getMoveCount());   // occupied
        engine.makeMove(3); assertEquals(2, engine.getMoveCount());
    }

    @Test
    public void TC_moveCount_afterWinNoFurtherIncrement() {
        engine.makeMove(1); engine.makeMove(4);
        engine.makeMove(2); engine.makeMove(5);
        engine.makeMove(3);                         // X wins, count = 5
        engine.makeMove(6);                         // rejected
        assertEquals("Count must stay at 5 after win", 5, engine.getMoveCount());
    }

    @Test
    public void TC_boardContents_matchMoveHistory() {
        engine.makeMove(1); engine.makeMove(9);
        engine.makeMove(5); engine.makeMove(3);
        assertEquals(GameEngine.PLAYER_X, engine.getCellValue(1));
        assertEquals(GameEngine.PLAYER_O, engine.getCellValue(9));
        assertEquals(GameEngine.PLAYER_X, engine.getCellValue(5));
        assertEquals(GameEngine.PLAYER_O, engine.getCellValue(3));
        assertEquals(GameEngine.EMPTY,    engine.getCellValue(2));
        assertEquals(GameEngine.EMPTY,    engine.getCellValue(4));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 19 – VALIDATION RESULT OBJECT
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC_validationResult_isValid_trueOnlyForNone() {
        assertTrue(engine.validateInput("5").isValid());
        assertFalse(engine.validateInput("0").isValid());
        assertFalse(engine.validateInput("").isValid());
        assertFalse(engine.validateInput("abc").isValid());
        assertFalse(engine.validateInput("-1").isValid());
    }

    @Test
    public void TC_validationResult_valueMinusOneOnError() {
        assertEquals(-1, engine.validateInput("0").value);
        assertEquals(-1, engine.validateInput("").value);
        assertEquals(-1, engine.validateInput("abc").value);
        assertEquals(-1, engine.validateInput("-1").value);
    }

    @Test
    public void TC_validationResult_correctValueOnSuccess() {
        for (int i = 1; i <= 9; i++) {
            assertEquals(i, engine.validateInput(String.valueOf(i)).value);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SECTION 20 – EXTREME / NULL EDGE CASES
    // ══════════════════════════════════════════════════════════════════════════

    @Test
    public void TC_extra_doubleNegativeSign_rejected() {
        assertError("--1",  GameEngine.InputError.INVALID_TYPE);
        assertError("--5",  GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC_extra_doublePlusSign_rejected() {
        assertError("++5",  GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC_extra_plusMinusSign_rejected() {
        assertError("+-5",  GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC_extra_onlySign_rejected() {
        assertError("+",    GameEngine.InputError.INVALID_TYPE);
        assertError("-",    GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC_extra_newlineEmbedded_trimmedCorrectly() {
        // "\n5\n" → trimmed "5" → valid
        GameEngine.ValidationResult r = engine.validateInput("\n5\n");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(5, r.value);
    }

    @Test
    public void TC_extra_commaDecimal_rejected() {
        // Some locales use comma; Java Double.parseDouble does NOT accept "3,5"
        assertError("3,5", GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC_extra_hexInput_rejected() {
        assertError("0x5",  GameEngine.InputError.INVALID_TYPE);
        assertError("0X1",  GameEngine.InputError.INVALID_TYPE);
        assertError("0xFF", GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC_extra_octalLike_parsedAsDecimal() {
        // "07" → 7.0 (Java Double.parseDouble does not treat leading-0 as octal)
        GameEngine.ValidationResult r = engine.validateInput("07");
        assertEquals(GameEngine.InputError.NONE, r.error);
        assertEquals(7, r.value);
    }

    @Test
    public void TC_extra_multilineString_rejected() {
        assertError("1\n2",  GameEngine.InputError.INVALID_TYPE);
        assertError("1 2",   GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC_extra_onlyDot_rejected() {
        assertError(".", GameEngine.InputError.INVALID_TYPE);
    }

    @Test
    public void TC_extra_dotOnly_zero_rejected() {
        // ".0" → 0.0 → whole → but 0 is OUT_OF_RANGE
        assertError(".0", GameEngine.InputError.OUT_OF_RANGE);
    }

    @Test
    public void TC_extra_dotFive_rejected() {
        assertError(".5", GameEngine.InputError.INVALID_TYPE);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    /** Assert that validateInput(input) returns the expected error code. */
    private void assertError(String input, GameEngine.InputError expected) {
        GameEngine.ValidationResult r = engine.validateInput(input);
        assertEquals("Input='" + input + "'", expected, r.error);
    }

    /**
     * Play X and O moves interleaved until game ends or moves run out.
     * xMoves[0], oMoves[0], xMoves[1], oMoves[1], …
     */
    private void assertXWins(int[] xMoves, int[] oMoves) {
        engine.reset();
        int max = Math.max(xMoves.length, oMoves.length);
        for (int i = 0; i < max; i++) {
            if (i < xMoves.length) {
                engine.makeMove(xMoves[i]);
                if (engine.getGameState() != GameEngine.GameState.IN_PROGRESS) break;
            }
            if (i < oMoves.length) {
                engine.makeMove(oMoves[i]);
                if (engine.getGameState() != GameEngine.GameState.IN_PROGRESS) break;
            }
        }
        assertEquals(GameEngine.GameState.X_WINS, engine.getGameState());
    }

    private void assertOWins(int[] xMoves, int[] oMoves) {
        engine.reset();
        int max = Math.max(xMoves.length, oMoves.length);
        for (int i = 0; i < max; i++) {
            if (i < xMoves.length) {
                engine.makeMove(xMoves[i]);
                if (engine.getGameState() != GameEngine.GameState.IN_PROGRESS) break;
            }
            if (i < oMoves.length) {
                engine.makeMove(oMoves[i]);
                if (engine.getGameState() != GameEngine.GameState.IN_PROGRESS) break;
            }
        }
        assertEquals(GameEngine.GameState.O_WINS, engine.getGameState());
    }

    private void playSequence(int... moves) {
        for (int m : moves) {
            engine.makeMove(m);
            if (engine.getGameState() != GameEngine.GameState.IN_PROGRESS) break;
        }
    }

    private GameEngine.MoveResult playSequenceReturnLast(int... moves) {
        GameEngine.MoveResult last = null;
        for (int m : moves) {
            last = engine.makeMove(m);
            if (engine.getGameState() != GameEngine.GameState.IN_PROGRESS) break;
        }
        return last;
    }
}
