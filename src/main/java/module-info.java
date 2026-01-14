module com.example.paintfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;


    opens com.example.paintfx to javafx.fxml;
    exports com.example.paintfx;
}