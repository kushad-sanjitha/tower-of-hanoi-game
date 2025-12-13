package com.example.hanoi.towerofhanoi.ui;

import com.example.hanoi.towerofhanoi.model.*;
import com.example.hanoi.towerofhanoi.service.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

import java.util.*;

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

    // Backend service
    private final TowerOfHanoiService gameService = new TowerOfHanoiService();
    private final Random random = new Random();
    private final PegVisualizer pegVisualizer = new PegVisualizer();
    private boolean isGameActive = false;

    @FXML
    public void initialize() {
        randomizeDisks();
        moveCountField.setDisable(true);
        movesInputField.setDisable(true);
        statusLabel.setText("Click 'Start New Game' to begin");
        resultLabel.setText("");
        towerStateLabel.setText("No game active");
    }

    @FXML
    private void randomizeDisks() {
        int diskCount = random.nextInt(6) + 5;
        diskCountLabel.setText(String.valueOf(diskCount));
    }

    @FXML
    private void startNewGame() {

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
        statusLabel.setText("Game started! Move all " + diskCount +
                " disks from A to " + targetPeg);
        towerStateLabel.setText("All " + diskCount + " disks are on Peg A");
        resultLabel.setText("");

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
                resultLabel.setStyle("-fx-text-fill: green;");
                updateTowerVisualization(gameService.getCurrentGameState());
                moveCountField.setDisable(true);
                movesInputField.setDisable(true);
            } else {
                resultLabel.setStyle("-fx-text-fill: red;");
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
        gameService.startNewGame(gameService.getCurrentConfig());
        updateTowerVisualization(gameService.getCurrentGameState());

        solutionTextArea.setText(solution.algorithmName() + " Solution\n");
        solutionTextArea.appendText("Total moves: " + solution.moveCount() + "\n\n");

        new Thread(() -> {
            for (int i = 0; i < solution.moves().size(); i++) {
                final int moveNumber = i + 1;
                final Move move = solution.moves().get(i);

                try {
                    gameService.applyMove(move);

                    Platform.runLater(() -> {
                        updateTowerVisualization(gameService.getCurrentGameState());
                        solutionTextArea.appendText(moveNumber + ". " + move + "\n");
                        towerStateLabel.setText("Move " + moveNumber + ": " + move);
                    });

                    Thread.sleep(solution.moveCount() > 50 ? 100 : 300);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            Platform.runLater(() -> {
                statusLabel.setText("Puzzle solved using " + solution.algorithmName());
                resultLabel.setText("Algorithm completed in " + solution.moveCount() + " moves");
                resultLabel.setStyle("-fx-text-fill: blue;");
                moveCountField.setDisable(true);
                movesInputField.setDisable(true);
            });
        }).start();
    }

    private void updateTowerVisualization(GameState state) {
        towerContainer.getChildren().clear();

        List<String> pegNames = getPegNames();
        for (String pegName : pegNames) {
            Peg peg = state.getPeg(pegName);
            if (peg != null) {
                towerContainer.getChildren().add(pegVisualizer.createPegVisual(peg));
            }
        }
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
        resultLabel.setText("");
        solutionTextArea.clear();
        moveCountField.clear();
        movesInputField.clear();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Tower of Hanoi");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}