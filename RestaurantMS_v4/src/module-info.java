module restaurant.management {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;

    opens restaurant.gui to javafx.graphics;
}
