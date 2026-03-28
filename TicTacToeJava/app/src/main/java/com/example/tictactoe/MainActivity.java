package com.example.tictactoe;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Main Activity — purely delegates to GameEngine for all logic.
 * Handles screen-rotation via onSaveInstanceState.
 */
public class MainActivity extends AppCompatActivity {

    // ── Saved-state keys ─────────────────────────────────────────────────────
    private static final String KEY_SCORE_X    = "score_x";
    private static final String KEY_SCORE_O    = "score_o";
    private static final String KEY_SCORE_DRAW = "score_draw";

    // ── Views ─────────────────────────────────────────────────────────────────
    private TextView tvStatus;
    private TextView tvScore;
    private Button   btnRestart;
    private Button[] cells;      // cells[0] = btn1 … cells[8] = btn9

    // ── State ─────────────────────────────────────────────────────────────────
    private GameEngine engine;
    private int scoreX    = 0;
    private int scoreO    = 0;
    private int scoreDraw = 0;

    // ─────────────────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        engine = new GameEngine();

        // Restore scoreboard across screen rotations
        if (savedInstanceState != null) {
            scoreX    = savedInstanceState.getInt(KEY_SCORE_X,    0);
            scoreO    = savedInstanceState.getInt(KEY_SCORE_O,    0);
            scoreDraw = savedInstanceState.getInt(KEY_SCORE_DRAW, 0);
        }

        setupViews();
        updateStatusDisplay();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_SCORE_X,    scoreX);
        outState.putInt(KEY_SCORE_O,    scoreO);
        outState.putInt(KEY_SCORE_DRAW, scoreDraw);
    }

    // ── Setup ─────────────────────────────────────────────────────────────────

    private void setupViews() {
        tvStatus   = findViewById(R.id.tvStatus);
        tvScore    = findViewById(R.id.tvScore);
        btnRestart = findViewById(R.id.btnRestart);

        cells = new Button[9];
        for (int i = 0; i < 9; i++) {
            final int position = i + 1;
            int resId = getResources().getIdentifier("btn" + position, "id", getPackageName());
            cells[i] = findViewById(resId);
            cells[i].setContentDescription("Cell " + position);
            cells[i].setOnClickListener(v -> onCellClicked(position));
        }

        btnRestart.setOnClickListener(v -> restartGame());
        updateScoreDisplay();
    }

    // ── Game interaction ──────────────────────────────────────────────────────

    private void onCellClicked(int position) {
        if (engine.getGameState() != GameEngine.GameState.IN_PROGRESS) return;

        GameEngine.MoveResult result = engine.makeMove(position);
        if (!result.success) return;   // occupied / invalid — UI already shows value

        updateCellDisplay(position - 1, engine.getCellValue(position));

        switch (result.gameState) {
            case X_WINS:
                scoreX++;
                highlightWinningCells(result.winningCombination);
                showStatus("🎉 Player X Wins!", "#4CAF50");
                updateScoreDisplay();
                disableAllCells();
                break;

            case O_WINS:
                scoreO++;
                highlightWinningCells(result.winningCombination);
                showStatus("🎉 Player O Wins!", "#F44336");
                updateScoreDisplay();
                disableAllCells();
                break;

            case DRAW:
                scoreDraw++;
                showStatus("🤝 It's a Draw!", "#FF9800");
                updateScoreDisplay();
                disableAllCells();
                break;

            case IN_PROGRESS:
            default:
                updateStatusDisplay();
                break;
        }
    }

    private void restartGame() {
        engine.reset();
        for (int i = 0; i < 9; i++) {
            cells[i].setText(String.valueOf(i + 1));
            cells[i].setContentDescription("Cell " + (i + 1));
            cells[i].setEnabled(true);
            cells[i].setTextColor(Color.parseColor("#9E9E9E"));
            cells[i].setBackgroundResource(R.drawable.cell_background);
        }
        updateStatusDisplay();
    }

    // ── Display helpers ───────────────────────────────────────────────────────

    private void updateStatusDisplay() {
        String player = engine.getCurrentPlayer();
        String color  = GameEngine.PLAYER_X.equals(player) ? "#2196F3" : "#E91E63";
        showStatus("Player " + player + "'s Turn", color);
    }

    private void showStatus(String message, String colorHex) {
        tvStatus.setText(message);
        tvStatus.setTextColor(Color.parseColor(colorHex));
    }

    private void updateCellDisplay(int index, String value) {
        cells[index].setText(value);
        cells[index].setContentDescription("Cell " + (index + 1) + ": " + value);
        String color = GameEngine.PLAYER_X.equals(value) ? "#2196F3" : "#E91E63";
        cells[index].setTextColor(Color.parseColor(color));
    }

    private void highlightWinningCells(int[] combo) {
        if (combo == null) return;
        for (int idx : combo) {
            cells[idx].setBackgroundColor(Color.parseColor("#C8E6C9"));
        }
    }

    private void disableAllCells() {
        for (Button cell : cells) cell.setEnabled(false);
    }

    private void updateScoreDisplay() {
        tvScore.setText("X: " + scoreX + "  |  Draw: " + scoreDraw + "  |  O: " + scoreO);
    }
}
