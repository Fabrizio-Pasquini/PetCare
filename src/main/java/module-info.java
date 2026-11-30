module com.example.petcare {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.petcare to javafx.fxml;
    exports com.example.petcare;
}