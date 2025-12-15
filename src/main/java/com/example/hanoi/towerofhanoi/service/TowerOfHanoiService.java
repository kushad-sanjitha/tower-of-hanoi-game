package com.example.hanoi.towerofhanoi.service;

import com.example.hanoi.towerofhanoi.algorithm.*;
import com.example.hanoi.towerofhanoi.database.DatabaseSetup;
import com.example.hanoi.towerofhanoi.engine.*;
import com.example.hanoi.towerofhanoi.enums.AlgorithmType;
import com.example.hanoi.towerofhanoi.enums.ErrorType;
import com.example.hanoi.towerofhanoi.exception.InvalidMoveException;
import com.example.hanoi.towerofhanoi.model.*;
import com.example.hanoi.towerofhanoi.rules.MoveValidator;
import java.util.*;
import java.util.logging.Logger;

public class TowerOfHanoiService {
    private static final Logger LOGGER = Logger.getLogger(TowerOfHanoiService.class.getName());

    private GameState currentGameState;
    private GameState initialGameState;
    private GameConfig currentConfig;
    private int optimalMoveCount;
    private Random random = new Random();
    private FinalStateChecker finalChecker = new FinalStateChecker();
    private GameEngine gameEngine = new GameEngine();
    private MoveValidator validator = new MoveValidator();

    private PlayerScoreService playerScoreService;
    private long gameStartTime;
    private AlgorithmPerformanceService algorithmPerformanceService;

    public TowerOfHanoiService() {
        this.playerScoreService = new PlayerScoreService();
        this.algorithmPerformanceService = new AlgorithmPerformanceService();
        DatabaseSetup.initializeDatabase();
    }

    public GameState startNewGame(GameConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("GameConfig cannot be null");
        }

        this.currentConfig = config;

        this.gameStartTime = System.currentTimeMillis();

        currentGameState = new GameState(config.getDiskCount(), config.getPegCount());

        String[] pegNames = config.getPegCount() == 3 ?
                new String[]{"A", "B", "C"} :
                new String[]{"A", "B", "C", "D"};

        for (String name : pegNames) {
            Peg peg = new Peg(name);
            currentGameState.addPeg(peg);
        }

        if (config.getDiskCount() > 0) {
            Peg sourcePeg = currentGameState.getPeg("A");
            for (int i = config.getDiskCount(); i >= 1; i--) {
                sourcePeg.push(new Disk(i));
            }
        }

        initialGameState = copyGameState(currentGameState);
        calculateOptimalMoves();
        return currentGameState;
    }

    public ValidationResult validateSolution(int userMoveCount, List<Move> userMoves) {
        ValidationResult result = new ValidationResult();

        if (currentConfig == null) {
            result.setValid(false);
            result.setMessage(ErrorType.VALIDATION_ERROR.getFormattedMessage(
                    "No game active. Please start a game first."));
            result.setErrorType(ErrorType.VALIDATION_ERROR);
            return result;
        }

        if (userMoves == null) {
            result.setValid(false);
            result.setMessage(ErrorType.VALIDATION_ERROR.getFormattedMessage(
                    "Move list cannot be null"));
            result.setErrorType(ErrorType.VALIDATION_ERROR);
            return result;
        }

        if (userMoves.size() != userMoveCount) {
            result.setValid(false);
            result.setMessage(ErrorType.MOVE_COUNT_MISMATCH.getFormattedMessage(
                    userMoves.size(), userMoveCount));
            result.setErrorType(ErrorType.MOVE_COUNT_MISMATCH);
            return result;
        }

        if (userMoveCount != optimalMoveCount) {
            result.setValid(false);
            result.setMessage(ErrorType.WRONG_MOVE_COUNT.getFormattedMessage(optimalMoveCount));
            result.setErrorType(ErrorType.WRONG_MOVE_COUNT);
            return result;
        }

        try {
            GameState testState = copyGameState(initialGameState);

            for (Move move : userMoves) {
                Peg source = testState.getPeg(move.getFromPeg());
                Peg target = testState.getPeg(move.getToPeg());
                validator.validateMove(source, target);
                target.push(source.pop());
            }

            String targetPeg = currentConfig.getPegCount() == 3 ? "C" : "D";
            if (finalChecker.isSolved(testState, targetPeg, currentConfig.getDiskCount())) {
                result.setValid(true);
                result.setMessage("CONGRATULATIONS! You solved it optimally!");
                currentGameState = testState;

                try {
                    long gameDuration = System.currentTimeMillis() - gameStartTime;
                    boolean isOptimal = (userMoveCount == optimalMoveCount);

                    PlayerScore score = new PlayerScore(
                            currentConfig.getPlayerName(),
                            currentConfig.getDiskCount(),
                            currentConfig.getPegCount(),
                            userMoveCount,
                            isOptimal,
                            gameDuration
                    );
                    playerScoreService.savePlayerScore(score);
                    LOGGER.info("Player score saved for: " + currentConfig.getPlayerName());
                } catch (Exception e) {
                    LOGGER.warning("Failed to save player score (game still valid): " + e.getMessage());
                }

            } else {
                result.setValid(false);
                result.setMessage(ErrorType.INCOMPLETE_SOLUTION.getFormattedMessage());
                result.setErrorType(ErrorType.INCOMPLETE_SOLUTION);
            }

        } catch (InvalidMoveException e) {
            result.setValid(false);
            result.setMessage(ErrorType.INVALID_MOVE.getFormattedMessage(e.getMessage()));
            result.setErrorType(ErrorType.INVALID_MOVE);
        } catch (Exception e) {
            result.setValid(false);
            result.setMessage(ErrorType.VALIDATION_ERROR.getFormattedMessage(e.getMessage()));
            result.setErrorType(ErrorType.VALIDATION_ERROR);
        }

        return result;
    }

    public AlgorithmSolution getAlgorithmSolution(AlgorithmType algorithmType) {
        if (currentConfig == null) {
            throw new IllegalStateException("No game active. Please start a game first.");
        }

        if (algorithmType == null) {
            throw new IllegalArgumentException("Algorithm type cannot be null");
        }

        if (!algorithmType.isCompatibleWith(currentConfig.getPegCount())) {
            throw new IllegalArgumentException("Algorithm " + algorithmType.getDisplayName() +
                    " is not compatible with " + currentConfig.getPegCount() + " pegs");
        }

        List<Move> solution = null;

        long startTimeNano = System.nanoTime();

        switch (algorithmType) {
            case RECURSIVE_3PEG:
                solution = RecursiveHanoi3PegSolver.solve(
                        currentConfig.getDiskCount(), "A", "C", "B");
                break;
            case ITERATIVE_3PEG:
                solution = IterativeHanoi3PegSolver.solve(
                        currentConfig.getDiskCount(), "A", "C", "B");
                break;
            case DOUBLE_BUFFER_4PEG:
                solution = DoubleBufferHanoi4PegSolver.solve(
                        currentConfig.getDiskCount(), "A", "D", "B", "C");
                break;
            case FRAME_STEWART_4PEG:
                solution = FrameStewartHanoi4PegSolver.solve(
                        currentConfig.getDiskCount(), "A", "D", "B", "C");
                break;
            default:
                throw new IllegalArgumentException("Unknown algorithm type: " + algorithmType);
        }

        long endTimeNano = System.nanoTime();
        long executionTimeNano = endTimeNano - startTimeNano;

        double executionTimeMs = executionTimeNano / 1_000_000.0;

        try {
            AlgorithmPerformance performance = new AlgorithmPerformance(
                    algorithmType.getDisplayName(),
                    currentConfig.getDiskCount(),
                    currentConfig.getPegCount(),
                    solution.size(),
                    executionTimeMs
            );
            algorithmPerformanceService.saveAlgorithmPerformance(performance);
            LOGGER.info(String.format("Algorithm performance saved: %s - %.3f ms",
                    algorithmType.getDisplayName(), executionTimeMs));
        } catch (Exception e) {
            LOGGER.warning("Failed to save algorithm performance (solution still returned): " + e.getMessage());
        }

        return new AlgorithmSolution(algorithmType, solution);
    }

    public AlgorithmSolution getAlgorithmSolution(String algorithmType) {
        return getAlgorithmSolution(AlgorithmType.fromString(algorithmType));
    }

    public void applyMove(Move move) {
        gameEngine.executeSingleMove(currentGameState, move);
    }

    public void applyMoves(List<Move> moves) {
        gameEngine.applyMoves(currentGameState, moves);
    }

    private void calculateOptimalMoves() {
        if (currentConfig.getDiskCount() == 0) {
            optimalMoveCount = 0;
        } else if (currentConfig.getPegCount() == 3) {
            optimalMoveCount = (int) Math.pow(2, currentConfig.getDiskCount()) - 1;
        } else {
            List<Move> solution = FrameStewartHanoi4PegSolver.solve(
                    currentConfig.getDiskCount(), "A", "D", "B", "C");
            optimalMoveCount = solution.size();
        }
    }

    private GameState copyGameState(GameState original) {
        if (original == null) {
            return null;
        }
        GameState copy = new GameState(original.getTotalDisks(), original.getNumberOfPegs());

        for (Map.Entry<String, Peg> entry : original.getPegs().entrySet()) {
            Peg originalPeg = entry.getValue();
            Peg copyPeg = new Peg(originalPeg.getName());

            List<Disk> disksToCopy = new ArrayList<>();
            for (Disk disk : originalPeg.getStack()) {
                disksToCopy.add(new Disk(disk.getSize()));
            }

            for (Disk disk : disksToCopy) {
                copyPeg.push(disk);
            }

            copy.addPeg(copyPeg);
        }

        return copy;
    }

    public GameState getCurrentGameState() { return currentGameState; }
    public GameState getInitialGameState() { return initialGameState; }
    public int getOptimalMoveCount() { return optimalMoveCount; }
    public GameConfig getCurrentConfig() { return currentConfig; }
    public boolean isGameActive() { return currentConfig != null; }
}