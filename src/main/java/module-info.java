module com.example.hanoi.towerofhanoi {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.kordamp.bootstrapfx.core;
    requires java.desktop;

    opens com.example.hanoi.towerofhanoi to javafx.fxml;
    exports com.example.hanoi.towerofhanoi;
    exports com.example.hanoi.towerofhanoi.engine;
    opens com.example.hanoi.towerofhanoi.engine to javafx.fxml;
    exports com.example.hanoi.towerofhanoi.ui;
    opens com.example.hanoi.towerofhanoi.ui to javafx.fxml;
}