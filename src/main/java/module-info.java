module com.example.hanoi.towerofhanoi {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens com.example.hanoi.towerofhanoi to javafx.fxml;
    exports com.example.hanoi.towerofhanoi;
}