package studentmangement;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class StudentForm {
    public void display(Stage stage) {
        Label titleLabel = new Label("Student Management System");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField nameField = new TextField();
        TextField rollField = new TextField();
        TextField courseField = new TextField();
        TextField semesterField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();

        nameField.setPromptText("Full name");
        rollField.setPromptText("Roll number");
        courseField.setPromptText("Course");
        semesterField.setPromptText("Semester");
        emailField.setPromptText("Email");
        phoneField.setPromptText("Phone number");

        Button insertButton = new Button("Insert");
        Button searchButton = new Button("Search");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");
        Button clearButton = new Button("Clear");
        Button downloadButton = new Button("Download");

        insertButton.setOnAction(e -> insertStudent(nameField, rollField, courseField, semesterField, emailField, phoneField));
        searchButton.setOnAction(e -> searchStudent(rollField.getText(), nameField, courseField, semesterField, emailField, phoneField));
        updateButton.setOnAction(e -> updateStudent(nameField, rollField, courseField, semesterField, emailField, phoneField));
        deleteButton.setOnAction(e -> deleteStudent(rollField.getText()));
        clearButton.setOnAction(e -> clearFields(nameField, rollField, courseField, semesterField, emailField, phoneField));
        downloadButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Student Data");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            File file = fileChooser.showSaveDialog(stage);
            if (file != null) downloadStudentData(file);
        });

        GridPane formGrid = new GridPane();
        formGrid.setPadding(new Insets(20));
        formGrid.setHgap(10);
        formGrid.setVgap(10);

        formGrid.add(new Label("Name:"), 0, 0);
        formGrid.add(nameField, 1, 0);
        formGrid.add(new Label("Roll Number:"), 0, 1);
        formGrid.add(rollField, 1, 1);
        formGrid.add(new Label("Course:"), 0, 2);
        formGrid.add(courseField, 1, 2);
        formGrid.add(new Label("Semester:"), 0, 3);
        formGrid.add(semesterField, 1, 3);
        formGrid.add(new Label("Email:"), 0, 4);
        formGrid.add(emailField, 1, 4);
        formGrid.add(new Label("Phone:"), 0, 5);
        formGrid.add(phoneField, 1, 5);

        HBox buttonBox = new HBox(10, insertButton, searchButton, updateButton, deleteButton, clearButton, downloadButton);
        buttonBox.setAlignment(Pos.CENTER);

        VBox mainLayout = new VBox(15, titleLabel, formGrid, buttonBox);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setStyle("-fx-background-color: #f0f8ff;");
        mainLayout.setAlignment(Pos.TOP_CENTER);

        Scene scene = new Scene(mainLayout, 700, 400);
        stage.setTitle("Student Management");
        stage.setScene(scene);
        stage.show();
    }

    private void insertStudent(TextField name, TextField roll, TextField course, TextField semester, TextField email, TextField phone) {
        String sql = "INSERT INTO students (name, roll_number, course, semester, email, phone) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name.getText());
            stmt.setString(2, roll.getText());
            stmt.setString(3, course.getText());
            stmt.setString(4, semester.getText());
            stmt.setString(5, email.getText());
            stmt.setString(6, phone.getText());
            stmt.executeUpdate();
            showAlert(Alert.AlertType.INFORMATION, "Success", "Student inserted.");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    private void searchStudent(String roll, TextField name, TextField course, TextField semester, TextField email, TextField phone) {
        String sql = "SELECT * FROM students WHERE roll_number = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, roll);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                name.setText(rs.getString("name"));
                course.setText(rs.getString("course"));
                semester.setText(rs.getString("semester"));
                email.setText(rs.getString("email"));
                phone.setText(rs.getString("phone"));
            } else {
                showAlert(Alert.AlertType.WARNING, "Not Found", "No student found with roll number " + roll);
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    private void updateStudent(TextField name, TextField roll, TextField course, TextField semester, TextField email, TextField phone) {
        String sql = "UPDATE students SET name=?, course=?, semester=?, email=?, phone=? WHERE roll_number=?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name.getText());
            stmt.setString(2, course.getText());
            stmt.setString(3, semester.getText());
            stmt.setString(4, email.getText());
            stmt.setString(5, phone.getText());
            stmt.setString(6, roll.getText());
            int rows = stmt.executeUpdate();
            if (rows > 0) showAlert(Alert.AlertType.INFORMATION, "Updated", "Student updated successfully.");
            else showAlert(Alert.AlertType.WARNING, "Not Found", "No student with roll number " + roll.getText());
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    private void deleteStudent(String roll) {
        String sql = "DELETE FROM students WHERE roll_number = ?";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, roll);
            int rows = stmt.executeUpdate();
            if (rows > 0) showAlert(Alert.AlertType.INFORMATION, "Deleted", "Student deleted successfully.");
            else showAlert(Alert.AlertType.WARNING, "Not Found", "No student found with roll number " + roll);
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    private void downloadStudentData(File file) {
        String sql = "SELECT * FROM students";
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql); FileWriter writer = new FileWriter(file)) {
            writer.write("Name,Roll Number,Course,Semester,Email,Phone\n");
            while (rs.next()) {
                writer.write(String.format("%s,%s,%s,%s,%s,%s\n",
                        rs.getString("name"), rs.getString("roll_number"), rs.getString("course"),
                        rs.getString("semester"), rs.getString("email"), rs.getString("phone")));
            }
        } catch (SQLException | IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    private void clearFields(TextField... fields) {
        for (TextField field : fields) field.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

