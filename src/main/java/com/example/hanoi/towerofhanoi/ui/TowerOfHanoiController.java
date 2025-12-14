package com.example.hanoi.towerofhanoi.ui;

import com.example.hanoi.towerofhanoi.model.*;
import com.example.hanoi.towerofhanoi.service.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.time.Duration;
import java.time.LocalDateTime;

public class TowerOfHanoiController {

    // FXML Components (UI only)
    @FXML private TextField playerNameField;
    @FXML private Label diskCountLabel;
    @FXML private ToggleGroup pegToggleGroup;
    @FXML private HBox towerContainer;
    @FXML private TextField moveCountField;
    @FXML private TextField movesInputField;
    @FXML private TextArea solutionTextArea;
    @FXML private Label statusLabel;
    @FXML private Label resultLabel;
    @FXML private Label towerStateLabel;

    // New progress visualization components
    @FXML private ProgressBar gameProgressBar;
    @FXML private Label progressPercentage;
    @FXML private Label completedMovesLabel;
    @FXML private Label totalMovesLabel;
    @FXML private Label timeElapsedLabel;
    @FXML private Label pegAStatus;
    @FXML private Label pegBStatus;
    @FXML private Label pegCStatus;
    @FXML private Label pegDStatus;
    @FXML private VBox pegDContainer;

    // Timer-related variables
    private LocalDateTime gameStartTime;
    private Timer gameTimer;
    private volatile boolean isTimerRunning = false;

    // Backend service
    private final TowerOfHanoiService gameService = new TowerOfHanoiService();
    private final Random random = new Random();
    private final PegVisualizer pegVisualizer = new PegVisualizer();
    private boolean isGameActive = false;

    // Animation variables
    private volatile boolean isAnimating = false;
    private volatile Thread animationThread;

    @FXML
    public void initialize() {
        randomizeDisks();
        moveCountField.setDisable(true);
        movesInputField.setDisable(true);
        statusLabel.setText("Click 'Start New Game' to begin");
        resultLabel.setText("");
        towerStateLabel.setText("No game active");

        // Initialize progress visualization
        gameProgressBar.setProgress(0.0);
        progressPercentage.setText("0%");
        completedMovesLabel.setText("0");
        totalMovesLabel.setText("0");
        timeElapsedLabel.setText("00:00");

        // Update peg status visualization
        updatePegStatus(0, 0, 0, 0);

        // Initially hide peg D container for 3-peg games
        pegDContainer.setVisible(false);
        pegDContainer.setManaged(false);
    }

    @FXML
    private void randomizeDisks() {
        int diskCount = random.nextInt(6) + 5;
        diskCountLabel.setText(String.valueOf(diskCount));
    }

    @FXML
    private void startNewGame() {
        // Stop any running algorithm animation
        stopAlgorithmAnimation();

        if (playerNameField.getText().trim().isEmpty()) {
            showAlert("Please enter your name");
            return;
        }

        RadioButton selected = (RadioButton) pegToggleGroup.getSelectedToggle();
        int pegCount = Integer.parseInt(selected.getUserData().toString());
        int diskCount = Integer.parseInt(diskCountLabel.getText());

        GameConfig config = new GameConfig(
                playerNameField.getText().trim(),
                diskCount,
                pegCount
        );

        GameState initialState = gameService.startNewGame(config);
        updateTowerVisualization(initialState);
        clearResults();
        resetProgress();

        moveCountField.setDisable(false);
        movesInputField.setDisable(false);

        // Show/hide peg D based on peg count
        boolean showPegD = pegCount == 4;
        pegDContainer.setVisible(showPegD);
        pegDContainer.setManaged(showPegD);

        String targetPeg = pegCount == 3 ? "C" : "D";
        statusLabel.setText("Game started! Move all " + diskCount +
                " disks from A to " + targetPeg);
        towerStateLabel.setText("All " + diskCount + " disks are on Peg A");
        resultLabel.setText("");

        // Update initial peg status
        updatePegStatus(diskCount, 0, 0, 0);

        // Start game timer
        startGameTimer();

        isGameActive = true;
    }

    @FXML
    private void submitMoves() {
        if (!isGameActive || !gameService.isGameActive()) {
            showAlert("Please start a game first");
            return;
        }

        try {
            String moveCountText = moveCountField.getText().trim();
            if (moveCountText.isEmpty()) {
                showAlert("Please enter your guess for number of moves");
                return;
            }
            int userMoveCount = Integer.parseInt(moveCountText);

            String movesText = movesInputField.getText().trim();
            if (movesText.isEmpty()) {
                showAlert("Please enter your move sequence");
                return;
            }
            List<Move> moves = parseMoves(movesText);

            ValidationResult result = gameService.validateSolution(userMoveCount, moves);

            resultLabel.setText(result.getMessage());
            if (result.isValid()) {
                resultLabel.setStyle("-fx-text-fill: #2BB673;");
                updateTowerVisualization(gameService.getCurrentGameState());
                moveCountField.setDisable(true);
                movesInputField.setDisable(true);
                stopGameTimer();

                // Update progress to 100%
                updateProgress(moves.size(), moves.size());

            } else {
                resultLabel.setStyle("-fx-text-fill: #FF5252;");
            }

        } catch (NumberFormatException e) {
            showAlert("Please enter a valid number for move count");
        } catch (Exception e) {
            showAlert("Error: " + e.getMessage());
        }
    }

    @FXML
    private void solveWithRecursiveAlgorithm() {
        handleAlgorithmSolution("RECURSIVE_3PEG");
    }

    @FXML
    private void solveWithIterativeAlgorithm() {
        handleAlgorithmSolution("ITERATIVE_3PEG");
    }

    @FXML
    private void solveWithDoubleBufferAlgorithm() {
        handleAlgorithmSolution("DOUBLE_BUFFER_4PEG");
    }

    @FXML
    private void solveWithFrameStewartAlgorithm() {
        handleAlgorithmSolution("FRAME_STEWART_4PEG");
    }

    private void handleAlgorithmSolution(String algorithmType) {
        if (!isGameActive) {
            showAlert("Please start a game first");
            return;
        }

        try {
            GameConfig config = gameService.getCurrentConfig();

            if ((algorithmType.contains("3PEG") && config.getPegCount() != 3) ||
                    (algorithmType.contains("4PEG") && config.getPegCount() != 4)) {
                showAlert("This algorithm only works for " +
                        (algorithmType.contains("3PEG") ? "3" : "4") + " pegs");
                return;
            }

            AlgorithmSolution solution = gameService.getAlgorithmSolution(algorithmType);

            moveCountField.setText(String.valueOf(solution.moveCount()));
            movesInputField.setText(formatMovesForDisplay(solution.moves()));

            animateSolution(solution);

        } catch (Exception e) {
            showAlert("Error using algorithm: " + e.getMessage());
        }
    }

    private void animateSolution(AlgorithmSolution solution) {
        if (isAnimating) {
            // If already animating, stop current animation first
            stopAlgorithmAnimation();
        }

        // Reset game state
        gameService.startNewGame(gameService.getCurrentConfig());
        updateTowerVisualization(gameService.getCurrentGameState());

        // Reset progress
        resetProgress();
        updateTotalMoves(solution.moveCount());

        solutionTextArea.setText(solution.algorithmName() + " Solution\n");
        solutionTextArea.appendText("Total moves: " + solution.moveCount() + "\n\n");

        isAnimating = true;
        startGameTimer();

        animationThread = new Thread(() -> {
            AtomicInteger completedMoves = new AtomicInteger(0);

            try {
                for (int i = 0; i < solution.moves().size(); i++) {
                    // Check if thread was interrupted
                    if (Thread.currentThread().isInterrupted()) {
                        throw new InterruptedException("Animation stopped");
                    }

                    final int moveNumber = i + 1;
                    final Move move = solution.moves().get(i);

                    gameService.applyMove(move);
                    completedMoves.incrementAndGet();

                    Platform.runLater(() -> {
                        updateTowerVisualization(gameService.getCurrentGameState());
                        solutionTextArea.appendText(moveNumber + ". " + move + "\n");
                        towerStateLabel.setText("Move " + moveNumber + ": " + move);

                        // Update progress
                        updateProgress(moveNumber, solution.moves().size());

                        // Update peg status
                        updatePegStatusFromGameState();
                    });

                    // Adaptive speed based on move count
                    int delay = solution.moveCount() > 100 ? 50 :
                            solution.moveCount() > 50 ? 100 :
                                    solution.moveCount() > 20 ? 200 : 400;
                    Thread.sleep(delay);

                }

                Platform.runLater(() -> {
                    statusLabel.setText("Puzzle solved using " + solution.algorithmName());
                    resultLabel.setText("Algorithm completed in " + solution.moveCount() + " moves");
                    resultLabel.setStyle("-fx-text-fill: #4C6FFF;");
                    moveCountField.setDisable(true);
                    movesInputField.setDisable(true);
                    stopGameTimer();

                    // Final progress update
                    updateProgress(solution.moves().size(), solution.moves().size());
                    isAnimating = false;
                });

            } catch (InterruptedException e) {
                // Animation was stopped - this is expected when user starts new game
                Platform.runLater(() -> {
                    solutionTextArea.appendText("\n[Animation stopped]\n");
                    statusLabel.setText("Algorithm animation stopped");
                    resultLabel.setText("Animation stopped - started new game");
                    resultLabel.setStyle("-fx-text-fill: #FF5252;");
                    isAnimating = false;
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert("Animation error: " + e.getMessage());
                    isAnimating = false;
                });
            }
        });

        animationThread.setDaemon(true); // Make it a daemon thread so it won't prevent JVM exit
        animationThread.start();
    }

    private void stopAlgorithmAnimation() {
        if (isAnimating && animationThread != null) {
            animationThread.interrupt();
            isAnimating = false;

            Platform.runLater(() -> {
                if (solutionTextArea != null) {
                    solutionTextArea.appendText("\n[Animation stopped]\n");
                }
                if (statusLabel != null) {
                    statusLabel.setText("Algorithm animation stopped");
                }
                if (resultLabel != null) {
                    resultLabel.setText("Animation stopped - starting new game");
                    resultLabel.setStyle("-fx-text-fill: #FF5252;");
                }
            });

            // Wait a bit for the thread to terminate
            try {
                animationThread.join(500); // Wait up to 500ms for thread to finish
            } catch (InterruptedException e) {
                // Ignore interruption during cleanup
            }
        }
    }

    private void updateTowerVisualization(GameState state) {
        Platform.runLater(() -> {
            towerContainer.getChildren().clear();

            List<String> pegNames = getPegNames();
            for (String pegName : pegNames) {
                Peg peg = state.getPeg(pegName);
                if (peg != null) {
                    towerContainer.getChildren().add(pegVisualizer.createPegVisual(peg));
                }
            }
        });
    }

    // Progress update methods
    public void updateProgress(int completedMoves, int totalMoves) {
        double progress = totalMoves > 0 ? (double) completedMoves / totalMoves : 0.0;
        Platform.runLater(() -> {
            gameProgressBar.setProgress(progress);
            progressPercentage.setText(String.format("%.0f%%", progress * 100));
            completedMovesLabel.setText(String.valueOf(completedMoves));
            totalMovesLabel.setText(String.valueOf(totalMoves));
        });
    }

    public void updateTotalMoves(int totalMoves) {
        Platform.runLater(() -> {
            totalMovesLabel.setText(String.valueOf(totalMoves));
            completedMovesLabel.setText("0");
            gameProgressBar.setProgress(0.0);
            progressPercentage.setText("0%");
        });
    }

    public void updatePegStatus(int pegA, int pegB, int pegC, int pegD) {
        Platform.runLater(() -> {
            pegAStatus.setText(getPegVisualization(pegA));
            pegBStatus.setText(getPegVisualization(pegB));
            pegCStatus.setText(getPegVisualization(pegC));
            pegDStatus.setText(getPegVisualization(pegD));
        });
    }

    private void updatePegStatusFromGameState() {
        if (!gameService.isGameActive()) return;

        GameState state = gameService.getCurrentGameState();
        int pegA = state.getPeg("A") != null ? state.getPeg("A").getStack().size() : 0;
        int pegB = state.getPeg("B") != null ? state.getPeg("B").getStack().size() : 0;
        int pegC = state.getPeg("C") != null ? state.getPeg("C").getStack().size() : 0;
        int pegD = gameService.getCurrentConfig().getPegCount() == 4 && state.getPeg("D") != null ?
                state.getPeg("D").getStack().size() : 0;

        updatePegStatus(pegA, pegB, pegC, pegD);
    }

    private String getPegVisualization(int diskCount) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < diskCount; i++) {
            sb.append("● ");
        }
        for (int i = diskCount; i < 3; i++) {
            sb.append("○ ");
        }
        return sb.toString().trim();
    }

    public void updateTimeElapsed(String time) {
        Platform.runLater(() -> timeElapsedLabel.setText(time));
    }

    private void startGameTimer() {
        stopGameTimer(); // Stop any existing timer
        gameStartTime = LocalDateTime.now();
        isTimerRunning = true;

        gameTimer = new Timer(true);
        gameTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (!isTimerRunning) {
                    this.cancel();
                    return;
                }

                Duration duration = Duration.between(gameStartTime, LocalDateTime.now());
                long seconds = duration.getSeconds();
                String timeString = String.format("%02d:%02d", seconds / 60, seconds % 60);
                updateTimeElapsed(timeString);
            }
        }, 0, 1000); // Update every second
    }

    private void stopGameTimer() {
        isTimerRunning = false;
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    private void resetProgress() {
        Platform.runLater(() -> {
            gameProgressBar.setProgress(0.0);
            progressPercentage.setText("0%");
            completedMovesLabel.setText("0");
            totalMovesLabel.setText("0");
            timeElapsedLabel.setText("00:00");
            stopGameTimer();
        });
    }

    private Color getDiskColor(int size) {
        double hue = (size * 30) % 360;
        return Color.hsb(hue, 0.7, 0.8);
    }

    private List<String> getPegNames() {
        if (!gameService.isGameActive()) {
            return Arrays.asList("A", "B", "C");
        }

        int pegCount = gameService.getCurrentConfig().getPegCount();
        return pegCount == 3 ?
                Arrays.asList("A", "B", "C") :
                Arrays.asList("A", "B", "C", "D");
    }

    private List<Move> parseMoves(String movesText) {
        List<Move> moves = new ArrayList<>();
        String[] moveStrings = movesText.split(",");

        for (String moveStr : moveStrings) {
            moveStr = moveStr.trim();
            if (moveStr.isEmpty()) continue;

            String[] parts = moveStr.split("->");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid move format: " + moveStr +
                        "\nUse format: A->B, B->C");
            }

            String from = parts[0].trim().toUpperCase();
            String to = parts[1].trim().toUpperCase();

            List<String> validPegs = getPegNames();
            if (!validPegs.contains(from) || !validPegs.contains(to)) {
                throw new IllegalArgumentException("Invalid peg name. Valid pegs: " + validPegs);
            }

            moves.add(new Move(from, to));
        }

        return moves;
    }

    private String formatMovesForDisplay(List<Move> moves) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < moves.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(moves.get(i).toString());
        }
        return sb.toString();
    }

    private void clearResults() {
        Platform.runLater(() -> {
            resultLabel.setText("");
            solutionTextArea.clear();
            moveCountField.clear();
            movesInputField.clear();
        });
    }

    private void showAlert(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Tower of Hanoi");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}