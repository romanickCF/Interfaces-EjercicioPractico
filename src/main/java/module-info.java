module org.example.interfacesejerciciopractico {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.example.interfacesejerciciopractico to javafx.fxml;
    exports org.example.interfacesejerciciopractico;
    exports org.example.interfacesejerciciopractico.common;
    exports org.example.interfacesejerciciopractico.controllers;
    opens org.example.interfacesejerciciopractico.controllers to javafx.fxml;
}
