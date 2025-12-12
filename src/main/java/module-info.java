module org.example.demo5 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    opens org.example.demo5 to javafx.fxml;
    exports org.example.demo5;
}
