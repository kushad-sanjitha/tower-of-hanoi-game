package com.example.hanoi.towerofhanoi.ui;

import com.example.hanoi.towerofhanoi.model.*;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;

import java.util.*;

public class PegVisualizer {

    // Visualization constants
    private static final int PEG_WIDTH = 180;
    private static final int PEG_HEIGHT = 250;
    private static final int STAND_WIDTH = 140;
    private static final int STAND_HEIGHT = 15;
    private static final int ROD_WIDTH = 8;
    private static final int ROD_HEIGHT = 180;
    private static final int DISK_HEIGHT = 18;
    private static final int DISK_BASE_WIDTH = 25;
    private static final int DISK_WIDTH_INCREMENT = 18;
    private static final int DISK_ARC_SIZE = 12;
    private static final double DISK_SPACING = -14;
    private static final int CONTAINER_HEIGHT = 160;
    private static final int ROD_CONTAINER_HEIGHT = 190;

    // Color schemes
    private static final LinearGradient ROD_GRADIENT = new LinearGradient(
            0, 0, 0, 1, true, null,
            new Stop(0, Color.rgb(139, 69, 19)),
            new Stop(1, Color.rgb(101, 67, 33))
    );

    private static final LinearGradient STAND_GRADIENT = new LinearGradient(
            0, 0, 0, 1, true, null,
            new Stop(0, Color.rgb(100, 100, 100)),
            new Stop(1, Color.rgb(60, 60, 60))
    );

    // Effects
    private static final DropShadow DISK_SHADOW = new DropShadow(5, Color.BLACK);
    private static final InnerShadow DISK_INNER_SHADOW = new InnerShadow(3, Color.BLACK);
    private static final DropShadow PEG_LABEL_SHADOW = new DropShadow(3, Color.BLACK);

    public VBox createPegVisual(Peg peg) {
        VBox pegBox = new VBox(5);
        pegBox.setAlignment(Pos.BOTTOM_CENTER);
        pegBox.setPrefWidth(PEG_WIDTH);
        pegBox.setPrefHeight(PEG_HEIGHT);

        // Peg label with styling
        Label pegLabel = new Label("PEG " + peg.getName());
        pegLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #4C6FFF;");
        pegLabel.setEffect(PEG_LABEL_SHADOW);

        // Stand with gradient
        Rectangle stand = new Rectangle(STAND_WIDTH, STAND_HEIGHT, STAND_GRADIENT);
        stand.setArcWidth(5);
        stand.setArcHeight(5);
        stand.setEffect(new DropShadow(8, Color.BLACK));

        // Rod with gradient
        Rectangle rod = new Rectangle(ROD_WIDTH, ROD_HEIGHT, ROD_GRADIENT);
        rod.setArcWidth(ROD_WIDTH);
        rod.setArcHeight(ROD_WIDTH);

        // Disk container
        VBox disksContainer = new VBox();
        disksContainer.setAlignment(Pos.BOTTOM_CENTER);
        disksContainer.setSpacing(DISK_SPACING);
        disksContainer.setPrefHeight(CONTAINER_HEIGHT);

        // Get disks from peg (bottom to top in stack - largest at bottom)
        List<Disk> disks = new ArrayList<>(peg.getStack());

        // System.out.println("Peg " + peg.getName() + ": " + disks.size() + " disks, sizes: " +
        //         disks.stream().map(d -> String.valueOf(d.getSize())).collect(Collectors.joining(", ")));

        // Add disks from bottom to top (largest to smallest)
        for (Disk disk : disks) {
            int size = disk.getSize();
            int diskWidth = DISK_BASE_WIDTH + (size * DISK_WIDTH_INCREMENT);

            // Create disk with gradient
            LinearGradient diskGradient = new LinearGradient(
                    0, 0, 0, 1, true, null,
                    new Stop(0, getDiskColor(size).brighter()),
                    new Stop(0.5, getDiskColor(size)),
                    new Stop(1, getDiskColor(size).darker())
            );

            Rectangle diskRect = new Rectangle(diskWidth, DISK_HEIGHT, diskGradient);
            diskRect.setArcWidth(DISK_ARC_SIZE);
            diskRect.setArcHeight(DISK_ARC_SIZE);
            diskRect.setStroke(Color.BLACK);
            diskRect.setStrokeWidth(1);
            diskRect.setEffect(DISK_SHADOW);

            // Disk size label
            Text diskText = new Text(String.valueOf(size));
            diskText.setStyle("-fx-font-size: 10px; -fx-fill: white; -fx-font-weight: bold;");
            diskText.setEffect(new DropShadow(1, Color.BLACK));

            // Container for disk and label
            VBox diskWithLabel = new VBox();
            diskWithLabel.setAlignment(Pos.CENTER);
            diskWithLabel.getChildren().addAll(diskRect, diskText);

            // Add disk to container (top to bottom order)
            disksContainer.getChildren().add(diskWithLabel);
        }

        // Rod and disks container
        StackPane rodAndDisks = new StackPane();
        rodAndDisks.setAlignment(Pos.BOTTOM_CENTER);
        rodAndDisks.setPrefHeight(ROD_CONTAINER_HEIGHT);

        VBox rodContainer = new VBox();
        rodContainer.setAlignment(Pos.BOTTOM_CENTER);
        rodContainer.setPrefHeight(ROD_CONTAINER_HEIGHT);
        rodContainer.getChildren().add(rod);

        rodAndDisks.getChildren().addAll(rodContainer, disksContainer);
        StackPane.setAlignment(disksContainer, Pos.BOTTOM_CENTER);
        StackPane.setAlignment(rodContainer, Pos.BOTTOM_CENTER);

        // Final peg assembly
        VBox finalPeg = new VBox();
        finalPeg.setAlignment(Pos.BOTTOM_CENTER);
        finalPeg.setSpacing(0);
        finalPeg.getChildren().addAll(pegLabel, rodAndDisks, stand);

        return finalPeg;
    }

    private Color getDiskColor(int size) {
        // Create vibrant colors based on disk size
        double hue = (size * 30) % 360;
        switch (size % 6) {
            case 0: return Color.hsb(hue, 0.8, 0.9);
            case 1: return Color.hsb(hue, 0.7, 0.8);
            case 2: return Color.hsb(hue, 0.6, 0.9);
            case 3: return Color.hsb(hue, 0.9, 0.7);
            case 4: return Color.hsb(hue, 0.8, 0.8);
            default: return Color.hsb(hue, 0.7, 0.9);
        }
    }
}