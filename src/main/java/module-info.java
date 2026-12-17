module org.example.sa_street_food {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.sa_street_food to javafx.fxml;
    opens org.example.sa_street_food.controller to javafx.fxml;
    exports org.example.sa_street_food;
}