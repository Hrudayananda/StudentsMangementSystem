package studentmangement;

import javafx.application.Application;
import javafx.stage.Stage;

public class StudentMangementApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        StudentForm form = new StudentForm();
        form.display(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
