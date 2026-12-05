module org.example.examen {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.examen to javafx.fxml;
    exports org.example.examen;
    exports org.example.examen.controlador;
    opens org.example.examen.controlador to javafx.fxml;
    exports org.example.examen.vista;
    opens org.example.examen.vista to javafx.fxml;
}