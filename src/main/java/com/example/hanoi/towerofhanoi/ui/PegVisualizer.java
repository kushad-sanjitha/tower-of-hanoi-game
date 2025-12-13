package com.example.hanoi.towerofhanoi.ui;

import com.example.hanoi.towerofhanoi.model.*;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.geometry.Pos;

import java.util.*;

public class PegVisualizer {

    // Visualization constants
    private static final int PEG_WIDTH = 150;
    private static final int PEG_HEIGHT = 200;
    private static final int STAND_WIDTH = 120;
    private static final int STAND_HEIGHT = 10;
    private static final int ROD_WIDTH = 5;
    private static final int ROD_HEIGHT = 150;
    private static final int DISK_HEIGHT = 15;
    private static final int DISK_BASE_WIDTH = 20;
    private static final int DISK_WIDTH_INCREMENT = 15;
    private static final int DISK_ARC_SIZE = 10;
    private static final double DISK_SPACING = -12;
    private static final int CONTAINER_HEIGHT = 140;
    private static final int ROD_CONTAINER_HEIGHT = 160;

    // Color constants
    private static final Color STAND_COLOR = Color.GRAY;
    private static final Color ROD_COLOR = Color.SADDLEBROWN;
    private static final Color DISK_STROKE = Color.BLACK;
    private static final double DISK_STROKE_WIDTH = 0.5;
    private static final double DISK_SATURATION = 0.7;
    private static final double DISK_BRIGHTNESS = 0.8;

    // Text constants
    private static final String PEG_LABEL_FORMAT = "Peg %s";
    private static final String PEG_LABEL_STYLE = "-fx-font-weight: bold;";
    private static final String DISK_TEXT_STYLE = "-fx-font-size: 10px; -fx-fill: white; -fx-font-weight: bold;";

    public VBox createPegVisual(Peg peg) {
        VBox pegBox = new VBox(2);
        pegBox.setAlignment(Pos.BOTTOM_CENTER);
        pegBox.setPrefWidth(PEG_WIDTH);
        pegBox.setPrefHeight(PEG_HEIGHT);

        Label pegLabel = new Label(String.format(PEG_LABEL_FORMAT, peg.getName()));
        pegLabel.setStyle(PEG_LABEL_STYLE);

        Rectangle stand = new Rectangle(STAND_WIDTH, STAND_HEIGHT, STAND_COLOR);
        Rectangle rod = new Rectangle(ROD_WIDTH, ROD_HEIGHT, ROD_COLOR);

        VBox disksContainer = new VBox();
        disksContainer.setAlignment(Pos.BOTTOM_CENTER);
        disksContainer.setSpacing(DISK_SPACING);
        disksContainer.setPrefHeight(CONTAINER_HEIGHT);

        List<Disk> disks = new ArrayList<>(peg.getStack());

        System.out.println("Peg " + peg.getName() + " disks (top to bottom in stack):");
        for (Disk disk : disks) {
            System.out.print(disk.getSize() + " ");
        }
        System.out.println();

        for (Disk disk : disks) {
            int size = disk.getSize();
            int diskWidth = DISK_BASE_WIDTH + (size * DISK_WIDTH_INCREMENT);
            Rectangle diskRect = new Rectangle(diskWidth, DISK_HEIGHT, getDiskColor(size));
            diskRect.setArcWidth(DISK_ARC_SIZE);
            diskRect.setArcHeight(DISK_ARC_SIZE);
            diskRect.setStroke(DISK_STROKE);
            diskRect.setStrokeWidth(DISK_STROKE_WIDTH);

            Text diskText = new Text(String.valueOf(size));
            diskText.setStyle(DISK_TEXT_STYLE);

            VBox diskWithLabel = new VBox();
            diskWithLabel.setAlignment(Pos.CENTER);
            diskWithLabel.getChildren().addAll(diskRect, diskText);
            disksContainer.getChildren().add(diskWithLabel);
        }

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

        VBox finalPeg = new VBox();
        finalPeg.setAlignment(Pos.BOTTOM_CENTER);
        finalPeg.setSpacing(0);

        finalPeg.getChildren().addAll(pegLabel, rodAndDisks, stand);

        return finalPeg;
    }

    private Color getDiskColor(int size) {
        double hue = (size * 30) % 360;
        return Color.hsb(hue, DISK_SATURATION, DISK_BRIGHTNESS);
    }
}