module com.example.petcare {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
    requires java.sql;

    exports it.uniroma2.petcare;
    opens it.uniroma2.petcare to javafx.fxml;
}