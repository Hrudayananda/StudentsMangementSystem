module student {
	requires javafx.controls;
	requires javafx.fxml;
    requires java.sql;
    opens studentmangement to javafx.fxml;
    exports studentmangement;
}
