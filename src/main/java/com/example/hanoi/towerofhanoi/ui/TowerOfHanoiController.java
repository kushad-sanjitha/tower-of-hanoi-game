package com.example.hanoi.towerofhanoi.ui;

import com.example.hanoi.towerofhanoi.enums.GameStatus;
import com.example.hanoi.towerofhanoi.model.*;
import com.example.hanoi.towerofhanoi.service.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Timer;

public class TowerOfHanoiController {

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

    // Progress visualization components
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

    private LocalDateTime gameStartTime;
    private Timer gameTimer;
    private volatile boolean isTimerRunning = false;
    private volatile boolean isAnimating = false;
    private Thread animationThread;

    private final TowerOfHanoiService gameService = new TowerOfHanoiService();
    private final Random random = new Random();
    private final PegVisualizer pegVisualizer = new PegVisualizer();
    private boolean isGameActive = false;

    @FXML
    public void initialize() {
        randomizeDisks();
        moveCountField.setDisable(true);
        movesInputField.setDisable(true);
        statusLabel.setText(GameStatus.CLICK_TO_BEGIN.getMessage());
        resultLabel.setText("");
        towerStateLabel.setText(GameStatus.NO_GAME_ACTIVE.getMessage());

        // Initialize progress
        updateProgress(0, 0);
        updatePegStatus(0, 0, 0, 0);
    }

    @FXML
    private void randomizeDisks() {
        int diskCount = random.nextInt(6) + 5;
        diskCountLabel.setText(String.valueOf(diskCount));
    }

    @FXML
    private void startNewGame() {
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

        moveCountField.setDisable(false);
        movesInputField.setDisable(false);

        String targetPeg = pegCount == 3 ? "C" : "D";
        statusLabel.setText(GameStatus.GAME_STARTED.getFormattedMessage(diskCount, targetPeg));
        towerStateLabel.setText(GameStatus.ALL_DISKS_ON_PEG_A.getFormattedMessage(diskCount));
        resultLabel.setText("");

        updatePegStatus(diskCount, 0, 0, 0);

        // Show/hide peg D
        pegDContainer.setVisible(pegCount == 4);
        pegDContainer.setManaged(pegCount == 4);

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

            if (result.isValid()) {
                if (GameStatus.OPTIMAL_SOLUTION_LABEL.name().equals(result.getMessage())) {
                    resultLabel.setText(GameStatus.OPTIMAL_SOLUTION_LABEL.getFormattedMessage(moves.size()));
                    resultLabel.setStyle("-fx-text-fill: #2BB673;");

                    // Show animated trophy popup
                    Platform.runLater(() -> {
                        AnimationUtils.showSuccessAnimation(
                                GameStatus.OPTIMAL_SOLUTION_TITLE.getMessage(),
                                GameStatus.OPTIMAL_SOLUTION_HEADER.getMessage(),
                                GameStatus.OPTIMAL_SOLUTION_CONTENT.getFormattedMessage(moves.size()),
                                moves.size()
                        );
                    });

                } else {
                    int optimalMoveCount = gameService.getOptimalMoveCount();
                    resultLabel.setText(GameStatus.NON_OPTIMAL_SOLUTION_LABEL.getFormattedMessage(
                            moves.size(), optimalMoveCount));
                    resultLabel.setStyle("-fx-text-fill: #FF5252;");

                    // Show animated snake popup
                    Platform.runLater(() -> {
                        AnimationUtils.showFailureAnimation(
                                GameStatus.NON_OPTIMAL_SOLUTION_TITLE.getMessage(),
                                GameStatus.NON_OPTIMAL_SOLUTION_HEADER.getMessage(),
                                GameStatus.NON_OPTIMAL_SOLUTION_CONTENT.getFormattedMessage(
                                        userMoveCount, optimalMoveCount),
                                userMoveCount,
                                optimalMoveCount
                        );
                    });
                }

                updateTowerVisualization(gameService.getCurrentGameState());
                moveCountField.setDisable(true);
                movesInputField.setDisable(true);
                stopGameTimer();
                updateProgress(moves.size(), moves.size());

            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Validation Error");
                alert.setHeaderText(null);
                alert.setContentText(result.getMessage());
                alert.showAndWait();

                resultLabel.setText(result.getMessage());
                resultLabel.setStyle("-fx-text-fill: #FF5252;");
            }

        } catch (NumberFormatException e) {
            showAlert("Please enter a valid number for move count");
        } catch (Exception e) {
            showAlert("Error: " + e.getMessage());
        }
    }

    // Rest of the controller methods remain exactly the same...
    // Only the submitMoves method was modified

    // Keep all other methods exactly as they were:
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
            stopAlgorithmAnimation();
        }

        gameService.startNewGame(gameService.getCurrentConfig());
        updateTowerVisualization(gameService.getCurrentGameState());

        solutionTextArea.setText(solution.algorithmName() + " Solution\n");
        solutionTextArea.appendText("Total moves: " + solution.moveCount() + "\n\n");

        isAnimating = true;
        startGameTimer();

        animationThread = new Thread(() -> {
            try {
                for (int i = 0; i < solution.moves().size(); i++) {
                    if (Thread.currentThread().isInterrupted()) {
                        throw new InterruptedException("Animation stopped");
                    }

                    final int moveNumber = i + 1;
                    final Move move = solution.moves().get(i);

                    gameService.applyMove(move);

                    Platform.runLater(() -> {
                        updateTowerVisualization(gameService.getCurrentGameState());
                        solutionTextArea.appendText(moveNumber + ". " + move + "\n");
                        towerStateLabel.setText("Move " + moveNumber + ": " + move);
                        updateProgress(moveNumber, solution.moveCount());
                        updatePegStatusFromGameState();
                    });

                    int delay = solution.moveCount() > 100 ? 50 :
                            solution.moveCount() > 50 ? 100 :
                                    solution.moveCount() > 20 ? 200 : 400;
                    Thread.sleep(delay);
                }

                Platform.runLater(() -> {
                    statusLabel.setText("Puzzle solved using " + solution.algorithmName());
                    resultLabel.setText(GameStatus.ALGORITHM_COMPLETED_LABEL.getFormattedMessage(solution.moveCount()));
                    resultLabel.setStyle("-fx-text-fill: #4C6FFF;");
                    moveCountField.setDisable(true);
                    movesInputField.setDisable(true);
                    stopGameTimer();
                    isAnimating = false;
                });

            } catch (InterruptedException e) {
                Platform.runLater(() -> {
                    solutionTextArea.appendText(GameStatus.ANIMATION_STOPPED_TEXT.getMessage());
                    statusLabel.setText(GameStatus.ALGORITHM_ANIMATION_STOPPED.getMessage());
                    resultLabel.setText(GameStatus.ANIMATION_STOPPED.getMessage());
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

        animationThread.setDaemon(true);
        animationThread.start();
    }

    private void stopAlgorithmAnimation() {
        if (isAnimating && animationThread != null) {
            animationThread.interrupt();
            isAnimating = false;

            Platform.runLater(() -> {
                if (solutionTextArea != null) {
                    solutionTextArea.appendText(GameStatus.ANIMATION_STOPPED_TEXT.getMessage());
                }
                if (statusLabel != null) {
                    statusLabel.setText(GameStatus.ALGORITHM_ANIMATION_STOPPED.getMessage());
                }
                if (resultLabel != null) {
                    resultLabel.setText(GameStatus.ANIMATION_STOPPED.getMessage());
                    resultLabel.setStyle("-fx-text-fill: #FF5252;");
                }
            });

            try {
                animationThread.join(500);
            } catch (InterruptedException e) {
            }
        }
    }

    private void startGameTimer() {
        stopGameTimer();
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
                Platform.runLater(() -> timeElapsedLabel.setText(timeString));
            }
        }, 0, 1000);
    }

    private void stopGameTimer() {
        isTimerRunning = false;
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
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

    private void updateProgress(int completedMoves, int totalMoves) {
        Platform.runLater(() -> {
            double progress = totalMoves > 0 ? (double) completedMoves / totalMoves : 0.0;
            gameProgressBar.setProgress(progress);
            progressPercentage.setText(String.format("%.0f%%", progress * 100));
            completedMovesLabel.setText(String.valueOf(completedMoves));
            totalMovesLabel.setText(String.valueOf(totalMoves));
        });
    }

    private void updatePegStatus(int pegA, int pegB, int pegC, int pegD) {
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