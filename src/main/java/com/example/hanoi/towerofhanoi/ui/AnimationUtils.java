package com.example.hanoi.towerofhanoi.ui;

import javafx.animation.*;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class AnimationUtils {

    public static void showSuccessAnimation(String title, String header, String content, int moves) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.TRANSPARENT);

        Pane root = new Pane();
        root.setStyle("-fx-background-color: transparent;");

        // Background with blur effect
        Rectangle background = new Rectangle(400, 300);
        background.setArcWidth(30);
        background.setArcHeight(30);
        background.setFill(new LinearGradient(0, 0, 0, 1, true, null,
                new Stop(0, Color.rgb(43, 182, 115, 0.95)),
                new Stop(1, Color.rgb(30, 157, 95, 0.9))));
        background.setEffect(new DropShadow(40, Color.rgb(43, 182, 115, 0.7)));

        // Create animated trophy cup
        Group trophy = createAnimatedTrophy();
        trophy.setLayoutX(200);
        trophy.setLayoutY(80);

        // Success text
        Text successText = new Text("CONGRATULATIONS!");
        successText.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        successText.setFill(Color.WHITE);
        successText.setLayoutX(200 - successText.getLayoutBounds().getWidth()/2);
        successText.setLayoutY(220);

        Text movesText = new Text("Optimal Solution in " + moves + " moves!");
        movesText.setFont(Font.font("Arial", 16));
        movesText.setFill(Color.WHITE);
        movesText.setLayoutX(200 - movesText.getLayoutBounds().getWidth()/2);
        movesText.setLayoutY(250);

        // Close button
        Circle closeBtn = new Circle(180, 20, 15);
        closeBtn.setFill(Color.rgb(255, 82, 82, 0.8));
        closeBtn.setStroke(Color.WHITE);
        closeBtn.setStrokeWidth(2);
        closeBtn.setOnMouseClicked(e -> stage.close());

        root.getChildren().addAll(background, trophy, successText, movesText, closeBtn);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);
        stage.setX(500);
        stage.setY(200);

        // Start animations
        startTrophyAnimation(trophy, root);

        stage.showAndWait();
    }

    private static Group createAnimatedTrophy() {
        Group trophy = new Group();

        // Cup base
        Arc cupBase = new Arc(0, 30, 40, 15, 0, 180);
        cupBase.setFill(new RadialGradient(0, 0, 0, 0, 40,
                false, null,
                new Stop(0, Color.GOLD),
                new Stop(0.5, Color.GOLDENROD),
                new Stop(1, Color.DARKGOLDENROD)));
        cupBase.setStroke(Color.GOLDENROD);
        cupBase.setStrokeWidth(2);

        // Cup body
        Path cupBody = new Path();
        cupBody.getElements().addAll(
                new MoveTo(-40, 30),
                new CubicCurveTo(-40, 30, -20, -40, 0, -50),
                new CubicCurveTo(0, -50, 20, -40, 40, 30),
                new LineTo(40, 30)
        );
        cupBody.setFill(new LinearGradient(0, -50, 0, 30, false, null,
                new Stop(0, Color.GOLD),
                new Stop(1, Color.GOLDENROD)));
        cupBody.setStroke(Color.GOLDENROD);
        cupBody.setStrokeWidth(2);

        // Cup handles
        CubicCurve leftHandle = new CubicCurve(-40, 10, -60, -20, -60, -30, -40, -30);
        leftHandle.setStroke(Color.GOLDENROD);
        leftHandle.setStrokeWidth(3);
        leftHandle.setFill(Color.TRANSPARENT);

        CubicCurve rightHandle = new CubicCurve(40, 10, 60, -20, 60, -30, 40, -30);
        rightHandle.setStroke(Color.GOLDENROD);
        rightHandle.setStrokeWidth(3);
        rightHandle.setFill(Color.TRANSPARENT);

        // Trophy stem
        Rectangle stem = new Rectangle(-5, 30, 10, 20);
        stem.setFill(new LinearGradient(0, 30, 0, 50, false, null,
                new Stop(0, Color.SILVER),
                new Stop(1, Color.DARKGRAY)));

        trophy.getChildren().addAll(cupBody, cupBase, leftHandle, rightHandle, stem);
        return trophy;
    }

    private static void startTrophyAnimation(Group trophy, Pane parentPane) {
        // Rotate animation
        RotateTransition rotate = new RotateTransition(Duration.seconds(3), trophy);
        rotate.setFromAngle(-10);
        rotate.setToAngle(10);
        rotate.setCycleCount(Animation.INDEFINITE);
        rotate.setAutoReverse(true);

        // Glow effect
        Glow glow = new Glow(0.8);
        trophy.setEffect(glow);

        Timeline glowPulse = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(glow.levelProperty(), 0.3)),
                new KeyFrame(Duration.seconds(1), new KeyValue(glow.levelProperty(), 0.8)),
                new KeyFrame(Duration.seconds(2), new KeyValue(glow.levelProperty(), 0.3))
        );
        glowPulse.setCycleCount(Animation.INDEFINITE);

        // Bounce animation
        TranslateTransition bounce = new TranslateTransition(Duration.seconds(1.5), trophy);
        bounce.setFromY(0);
        bounce.setToY(-10);
        bounce.setCycleCount(Animation.INDEFINITE);
        bounce.setAutoReverse(true);

        // Star particles
        for (int i = 0; i < 10; i++) {
            createStarParticle(parentPane,
                    trophy.getLayoutX() + Math.random() * 100 - 50,
                    trophy.getLayoutY() + Math.random() * 100 - 50);
        }

        rotate.play();
        glowPulse.play();
        bounce.play();
    }

    private static void createStarParticle(Pane parent, double x, double y) {
        Polygon star = new Polygon();
        star.getPoints().addAll(
                0.0, -10.0,
                3.0, -3.0,
                10.0, -3.0,
                5.0, 1.0,
                6.0, 8.0,
                0.0, 4.0,
                -6.0, 8.0,
                -5.0, 1.0,
                -10.0, -3.0,
                -3.0, -3.0
        );
        star.setFill(Color.YELLOW);
        star.setOpacity(0.7);
        star.setLayoutX(x);
        star.setLayoutY(y);
        parent.getChildren().add(star);

        FadeTransition fade = new FadeTransition(Duration.seconds(2), star);
        fade.setFromValue(0.7);
        fade.setToValue(0);
        fade.setOnFinished(e -> parent.getChildren().remove(star));

        TranslateTransition move = new TranslateTransition(Duration.seconds(2), star);
        move.setByX(Math.random() * 100 - 50);
        move.setByY(Math.random() * -100 - 50);

        ParallelTransition pt = new ParallelTransition(fade, move);
        pt.play();
    }

    public static void showFailureAnimation(String title, String header, String content, int userMoves, int optimalMoves) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.TRANSPARENT);

        Pane root = new Pane();
        root.setStyle("-fx-background-color: transparent;");

        // Background with red gradient
        Rectangle background = new Rectangle(400, 350);
        background.setArcWidth(30);
        background.setArcHeight(30);
        background.setFill(new LinearGradient(0, 0, 0, 1, true, null,
                new Stop(0, Color.rgb(255, 82, 82, 0.95)),
                new Stop(1, Color.rgb(200, 40, 40, 0.9))));
        background.setEffect(new DropShadow(40, Color.rgb(255, 82, 82, 0.7)));

        // Create animated snake
        Group snake = createAnimatedSnake();
        snake.setLayoutX(200);
        snake.setLayoutY(100);

        // Failure text
        Text failText = new Text("LOSS!");
        failText.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        failText.setFill(Color.WHITE);
        failText.setLayoutX(200 - failText.getLayoutBounds().getWidth()/2);
        failText.setLayoutY(250);

        Text movesText = new Text("Your moves: " + userMoves + " | Optimal: " + optimalMoves);
        movesText.setFont(Font.font("Arial", 16));
        movesText.setFill(Color.WHITE);
        movesText.setLayoutX(200 - movesText.getLayoutBounds().getWidth()/2);
        movesText.setLayoutY(280);

        Text tryAgainText = new Text("Try again for optimal solution!");
        tryAgainText.setFont(Font.font("Arial", 14));
        tryAgainText.setFill(Color.rgb(255, 255, 255, 0.8));
        tryAgainText.setLayoutX(200 - tryAgainText.getLayoutBounds().getWidth()/2);
        tryAgainText.setLayoutY(310);

        // Close button
        Circle closeBtn = new Circle(180, 20, 15);
        closeBtn.setFill(Color.rgb(76, 111, 255, 0.8));
        closeBtn.setStroke(Color.WHITE);
        closeBtn.setStrokeWidth(2);
        closeBtn.setOnMouseClicked(e -> stage.close());

        root.getChildren().addAll(background, snake, failText, movesText, tryAgainText, closeBtn);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        stage.setScene(scene);
        stage.setX(500);
        stage.setY(150);

        // Start snake animation
        startSnakeAnimation(snake, root);

        stage.showAndWait();
    }

    private static Group createAnimatedSnake() {
        Group snake = new Group();

        // Snake body segments
        for (int i = 0; i < 8; i++) {
            Circle segment = new Circle(0, i * -15, 15 - i * 0.5);

            // Create green gradient with patterns
            RadialGradient fill = new RadialGradient(
                    0, 0, 0, 0, 15,
                    false, null,
                    new Stop(0, Color.rgb(0, 200 - i * 10, 0)),
                    new Stop(0.7, Color.rgb(0, 150 - i * 10, 0)),
                    new Stop(1, Color.rgb(0, 100 - i * 10, 0))
            );
            segment.setFill(fill);
            segment.setStroke(Color.rgb(0, 100, 0));
            segment.setStrokeWidth(1);

            // Add pattern to some segments
            if (i % 3 == 0) {
                Rectangle pattern = new Rectangle(-5, i * -15 - 5, 10, 10);
                pattern.setFill(Color.rgb(255, 255, 0, 0.5));
                pattern.setRotate(45);
                snake.getChildren().add(pattern);
            }

            snake.getChildren().add(segment);
        }

        // Snake head
        Circle head = new Circle(0, -120, 20);
        head.setFill(new LinearGradient(0, -20, 0, 20, false, null,
                new Stop(0, Color.rgb(0, 255, 0)),
                new Stop(1, Color.rgb(0, 180, 0))));
        head.setStroke(Color.rgb(0, 100, 0));
        head.setStrokeWidth(2);

        // Snake eyes
        Circle leftEye = new Circle(-6, -125, 4);
        leftEye.setFill(Color.WHITE);
        Circle rightEye = new Circle(6, -125, 4);
        rightEye.setFill(Color.WHITE);
        Circle leftPupil = new Circle(-6, -125, 2);
        leftPupil.setFill(Color.BLACK);
        Circle rightPupil = new Circle(6, -125, 2);
        rightPupil.setFill(Color.BLACK);

        // Snake tongue
        Path tongue = new Path();
        tongue.getElements().addAll(
                new MoveTo(0, -110),
                new CubicCurveTo(0, -110, 5, -100, 10, -90),
                new CubicCurveTo(10, -90, 15, -95, 10, -100),
                new CubicCurveTo(10, -100, 5, -105, 0, -110)
        );
        tongue.setFill(Color.rgb(255, 0, 0));
        tongue.setStroke(Color.rgb(200, 0, 0));

        snake.getChildren().addAll(head, leftEye, rightEye, leftPupil, rightPupil, tongue);

        return snake;
    }

    private static void startSnakeAnimation(Group snake, Pane parentPane) {
        // Wiggle animation
        Timeline wiggle = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(snake.rotateProperty(), -10)),
                new KeyFrame(Duration.seconds(0.5), new KeyValue(snake.rotateProperty(), 10)),
                new KeyFrame(Duration.seconds(1), new KeyValue(snake.rotateProperty(), -10))
        );
        wiggle.setCycleCount(Animation.INDEFINITE);

        // Move animation
        TranslateTransition move = new TranslateTransition(Duration.seconds(2), snake);
        move.setFromX(-50);
        move.setToX(50);
        move.setCycleCount(Animation.INDEFINITE);
        move.setAutoReverse(true);

        // Tongue flicker animation
        Path tongue = (Path) snake.getChildren().get(snake.getChildren().size() - 1);
        ScaleTransition tongueFlick = new ScaleTransition(Duration.seconds(0.3), tongue);
        tongueFlick.setFromX(1);
        tongueFlick.setToX(1.2);
        tongueFlick.setFromY(1);
        tongueFlick.setToY(1.2);
        tongueFlick.setCycleCount(Animation.INDEFINITE);
        tongueFlick.setAutoReverse(true);

        // Eye blink animation
        Circle leftPupil = (Circle) snake.getChildren().get(snake.getChildren().size() - 4);
        Circle rightPupil = (Circle) snake.getChildren().get(snake.getChildren().size() - 3);

        Timeline blink = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    leftPupil.setVisible(true);
                    rightPupil.setVisible(true);
                }),
                new KeyFrame(Duration.seconds(1.1), e -> {
                    leftPupil.setVisible(false);
                    rightPupil.setVisible(false);
                }),
                new KeyFrame(Duration.seconds(1.2), e -> {
                    leftPupil.setVisible(true);
                    rightPupil.setVisible(true);
                })
        );
        blink.setCycleCount(Animation.INDEFINITE);

        // Body wave effect
        for (int i = 0; i < snake.getChildren().size(); i++) {
            if (snake.getChildren().get(i) instanceof Circle) {
                Circle segment = (Circle) snake.getChildren().get(i);
                if (segment.getRadius() < 20) { // Skip head
                    TranslateTransition segmentMove = new TranslateTransition(
                            Duration.seconds(0.5 + i * 0.1), segment);
                    segmentMove.setFromY(0);
                    segmentMove.setToY(5);
                    segmentMove.setCycleCount(Animation.INDEFINITE);
                    segmentMove.setAutoReverse(true);
                    segmentMove.setDelay(Duration.seconds(i * 0.05));
                    segmentMove.play();
                }
            }
        }

        wiggle.play();
        move.play();
        tongueFlick.play();
        blink.play();

        // Add hissing sound effect indicator
        Text hissText = new Text("HISS!");
        hissText.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        hissText.setFill(Color.WHITE);
        hissText.setOpacity(0);
        hissText.setLayoutX(40);
        hissText.setLayoutY(50);
        parentPane.getChildren().add(hissText);

        Timeline hiss = new Timeline(
                new KeyFrame(Duration.seconds(0), new KeyValue(hissText.opacityProperty(), 0)),
                new KeyFrame(Duration.seconds(0.5), new KeyValue(hissText.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(1), new KeyValue(hissText.opacityProperty(), 0))
        );
        hiss.setCycleCount(Animation.INDEFINITE);
        hiss.setDelay(Duration.seconds(1));
        hiss.play();
    }
}