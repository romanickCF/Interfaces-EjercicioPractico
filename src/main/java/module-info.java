module org.example.interfacesejerciciopractico {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.interfacesejerciciopractico to javafx.fxml;
    exports org.example.interfacesejerciciopractico;
}