package hu.krizsan.tetris;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/**
 * Coordinates the game logic, keyboard controls, gravity and piece locking.
 * Updates the score and piece previews and submits the player's score when the game ends.
 */
public class GameManager {
    /** Delay in milliseconds before a grounded piece locks. */
    private final int LOCK_DELAY = 500;
    /** Maximum lock timer restarts allowed by moves or rotations for one active piece. */
    private final int MAX_LOCK_RESETS = 15;

    private final Board board;
    private PiecePanel nextPiecePanel;
    private PiecePanel heldPiecePanel;
    private GamePanel gamePanel;
    private final JLabel scoreLabel;
    private final HighScoreManager highScoreManager;

    /** Repeating gravity timer, accelerated while soft dropping. */
    private final Timer timer;
    /** One-shot timer that locks the grounded piece and spawns the next piece. */
    private final Timer lockTimer;

    private final PieceBag pieceBag = new PieceBag();
    private Piece nextPiece;
    /** Stored piece in its held orientation, or {@code null} when the hold slot is empty. */
    private Piece holdPiece = null;

    private boolean running;
    /** Whether the Down key is held, enabling faster gravity and soft drop points. */
    private boolean softDropping;
    /** Whether holding is allowed; disabled after holding and restored after the active piece locks. */
    private boolean holdAvailable = true;
    /** Number of lock timer restarts used by moves or rotations for the active piece. */
    private int resets = 0;

    private final ScoreManager scoreManager = new ScoreManager();

    /**
     * Connects the game components and initializes timers and keyboard controls.
     * @param nextPiecePanel preview for the next piece
     * @param heldPiecePanel preview for the held piece
     * @param gamePanel panel displaying the board and receiving controls
     * @param board shared game board
     * @param scoreLabel label displaying the current score
     * @param highScoreManager leaderboard receiving completed scores
     */
    public GameManager(PiecePanel nextPiecePanel, PiecePanel heldPiecePanel, GamePanel gamePanel, Board board, JLabel scoreLabel, HighScoreManager highScoreManager) {
        this.gamePanel = gamePanel;
        this.nextPiecePanel = nextPiecePanel;
        this.heldPiecePanel = heldPiecePanel;
        this.board = board;
        this.scoreLabel = scoreLabel;
        this.highScoreManager = highScoreManager;

        this.timer = new Timer(calculateFallTime(1), e -> update());
        this.lockTimer = new Timer(LOCK_DELAY, e -> newPiece());
        this.lockTimer.setRepeats(false);

        keybindsSetup();
    }

    /** Resets the board, score, hold slot and bag, then starts a new game. */
    public void start() {
        timer.stop();
        lockTimer.stop();
        timer.setDelay(calculateFallTime(1));
        timer.setInitialDelay(calculateFallTime(1));
        board.reset();
        scoreManager.reset();
        updateScoreLabel();
        softDropping = false;
        holdPiece = null;
        heldPiecePanel.setPiece(null);
        setHoldAvailable(true);
        pieceBag.reset();

        nextPiece = new Piece(pieceBag.pop());
        running = true;
        newPiece();
    }

    /**
     * Processes a gravity tick, awarding soft drop points or starting the lock delay.
     * Does nothing when the game is stopped.
     */
    public void update() {
        if (!running) {
            return;
        }
        if (!board.hasCollision(0, 1)) {
            board.down();
            if (softDropping) {
                scoreManager.addSoftDrop();
            }
        } else {
            lockTimer.start();
            timer.stop();
        }
        gamePanel.repaint();
        updateScoreLabel();
    }

    /**
     * Stores the active piece and spawns the held or next piece when holding is allowed.
     * Ends the game if the replacement cannot spawn.
     */
    public void holdPiece() {
        if (!running || !holdAvailable) {
            return;
        }

        boolean emptyHold = holdPiece == null;
        Piece pieceToSpawn = emptyHold ? nextPiece : holdPiece;
        holdPiece = board.getCurrentPiece();
        heldPiecePanel.setPiece(holdPiece);

        if (!board.spawnPiece(pieceToSpawn)) {
            gameOver();
            return;
        }

        setHoldAvailable(false);

        if (emptyHold) {
            nextPiece = new Piece(pieceBag.pop());
            nextPiecePanel.setPiece(nextPiece);
        }

        lockTimer.stop();
        resets = 0;
        updateTimer();
        gamePanel.repaint();
    }

    public boolean isRunning() {
        return running;
    }

    /**
     * Runs an action with gravity and locking paused and soft drop disabled.
     * Restarts previously active timers afterward if the game is still running,
     * even if the action throws an exception.
     *
     * @param action action to run while paused, such as displaying a modal dialog
     */
    public void withTimersPaused(Runnable action) {
        boolean gravityWasRunning = timer.isRunning();
        boolean lockWasRunning = lockTimer.isRunning();
        timer.stop();
        lockTimer.stop();
        try {
            softDropping = false;
            setTimerDelay(calculateTimerDelay());
            action.run();
        } finally {
            if (running) {
                if (gravityWasRunning) {
                    timer.start();
                }
                if (lockWasRunning) {
                    lockTimer.start();
                }
            }
        }
    }

    /**
     * Calculates the normal gravity interval for a level.
     * @param level game level, starting at one
     * @return rounded interval in milliseconds
     */
    public int calculateFallTime(int level) {
        double seconds = Math.pow(0.8 - ((level - 1) * 0.007), level - 1);
        return (int) Math.round(seconds * 1000);
    }

    /** Restarts gravity with the current level and soft drop delay if the game is running. */
    public void updateTimer() {
        if (!running) {
            return;
        }
        int delay = calculateTimerDelay();
        timer.setDelay(delay);
        timer.setInitialDelay(delay);
        timer.restart();
    }

    /**
     * Locks the active piece, scores cleared rows and spawns the next piece.
     * Restores holding and ends the game if spawning fails; does nothing when stopped.
     */
    public void newPiece() {
        if (!running) {
            return;
        }
        lockTimer.stop();
        resets = 0;
        board.lock();

        int cleared = board.clearRows();
        scoreManager.clearRows(cleared, board.checkAllClear());
        updateScoreLabel();

        if (!holdAvailable) {
            setHoldAvailable(true);
        }

        if (board.spawnPiece(nextPiece)) {
            updateTimer();

            gamePanel.repaint();
            nextPiece = new Piece(pieceBag.pop());
            nextPiecePanel.setPiece(nextPiece);
        } else {
            gameOver();
        }
    }

    /** Stops play and asks for a player name to submit the score, does not save if player cancels. */
    public void gameOver() {
        running = false;
        timer.stop();
        lockTimer.stop();
        gamePanel.repaint();

        String name = "";
        while (name.isEmpty()) {
            name = JOptionPane.showInputDialog(
                    gamePanel,
                    "Game over!\n Score: " + scoreManager.getScore() + "\nEnter your name to save your score:",
                    "Game Over",
                    JOptionPane.QUESTION_MESSAGE
                    );
            if (name == null) {
                return;
            }
        }

        Score highScore = new Score(name, scoreManager.getScore());
        highScoreManager.add(highScore);
    }

    /**
     * Changes gravity's repeat and initial delays, restarting an active timer if changed.
     * @param delay interval in milliseconds
     */
    private void setTimerDelay(int delay) {
        if (timer.getDelay() == delay) {
            return;
        }

        timer.setDelay(delay);
        timer.setInitialDelay(delay);
        if (timer.isRunning()) {
            timer.restart();
        }
    }

    /**
     * Updates hold availability and the hold preview label color.
     * @param available whether the active piece may be held
     */
    private void setHoldAvailable(boolean available) {
        holdAvailable = available;
        heldPiecePanel.setLabelColor(available ? Palette.LABEL : Palette.HOLD_UNAVAILABLE);
    }

    /** Refreshes the score label from the score manager. */
    private void updateScoreLabel() {
        scoreLabel.setText("Score: " + scoreManager.getScore());
    }

    /** Cancels locking and resumes gravity if the active piece is no longer grounded. */
    private void resumeFallingIfUnsupported() {
        if (lockTimer.isRunning() && !board.hasCollision(0, 1)) {
            lockTimer.stop();
            timer.start();
        }
    }

    /**
     * Calculates the gravity delay, applying soft drop acceleration when active.
     * @return interval in milliseconds, with soft drop clamped to at least one
     */
    private int calculateTimerDelay() {
        int delay = calculateFallTime(scoreManager.getLevel());
        return softDropping ? Math.max(1, delay / 20) : delay;
    }

    /** Installs movement, rotation, drop and hold actions and their keyboard bindings. */
    private void keybindsSetup() {
        gamePanel.getGameInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "left");
        gamePanel.getGameInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "right");
        gamePanel.getGameInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "speedUp");
        gamePanel.getGameInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0, true), "slowDown");
        gamePanel.getGameInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "hardDrop");
        gamePanel.getGameInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_X, 0), "cw");
        gamePanel.getGameInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, 0), "ccw");
        gamePanel.getGameInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_C, 0), "hold");

        gamePanel.getGameActionMap().put("hold", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                holdPiece();
            }
        });

        gamePanel.getGameActionMap().put("cw", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) {
                    return;
                }
                if (lockTimer.isRunning() && resets >= MAX_LOCK_RESETS) {
                    return;
                }
                if (!board.cw()) {
                    return;
                }
                if (lockTimer.isRunning()) {
                    resets++;
                    lockTimer.restart();
                }
                resumeFallingIfUnsupported();
                gamePanel.repaint();
            }
        });
        gamePanel.getGameActionMap().put("ccw", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) {
                    return;
                }
                if (lockTimer.isRunning() && resets >= MAX_LOCK_RESETS) {
                    return;
                }
                if (!board.ccw()) {
                    return;
                }
                if (lockTimer.isRunning()) {
                    resets++;
                    lockTimer.restart();
                }
                resumeFallingIfUnsupported();
                gamePanel.repaint();
            }
        });
        gamePanel.getGameActionMap().put("left", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) {
                    return;
                }
                if (lockTimer.isRunning() && resets >= MAX_LOCK_RESETS) {
                    return;
                }
                if (!board.left()) {
                    return;
                }
                if (lockTimer.isRunning()) {
                    resets++;
                    lockTimer.restart();
                }
                resumeFallingIfUnsupported();
                gamePanel.repaint();
            }
        });
        gamePanel.getGameActionMap().put("right", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) {
                    return;
                }
                if (lockTimer.isRunning() && resets >= MAX_LOCK_RESETS) {
                    return;
                }
                if (!board.right()) {
                    return;
                }
                if (lockTimer.isRunning()) {
                    resets++;
                    lockTimer.restart();
                }
                resumeFallingIfUnsupported();
                gamePanel.repaint();
            }
        });
        gamePanel.getGameActionMap().put("speedUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) {
                    return;
                }
                softDropping = true;
                setTimerDelay(calculateTimerDelay());
            }
        });
        gamePanel.getGameActionMap().put("slowDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) {
                    return;
                }
                softDropping = false;
                setTimerDelay(calculateTimerDelay());
            }
        });
        gamePanel.getGameActionMap().put("hardDrop", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) {
                    return;
                }
                scoreManager.addHardDrop(board.hardDrop());
                newPiece();
            }
        });
    }
}
