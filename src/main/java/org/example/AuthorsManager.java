package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthorsManager extends Application {

    private TableView<Author> tableView = new TableView<>();
    private TextField firstNameField = new TextField();
    private TextField lastNameField = new TextField();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        TableColumn<Author, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("authorID"));

        TableColumn<Author, String> firstNameCol = new TableColumn<>("First Name");
        firstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<Author, String> lastNameCol = new TableColumn<>("Last Name");
        lastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        tableView.getColumns().addAll(idCol, firstNameCol, lastNameCol);


        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");


        addBtn.setOnAction(e -> addAuthor());


        updateBtn.setOnAction(e -> updateAuthor());


        deleteBtn.setOnAction(e -> deleteAuthor());


        HBox form = new HBox(10,
                new Label("First:"), firstNameField,
                new Label("Last:"), lastNameField,
                addBtn, updateBtn, deleteBtn
        );

        VBox root = new VBox(10, tableView, form);
        root.setPadding(new Insets(15));

        loadAuthors();

        stage.setTitle("Authors Manager");
        stage.setScene(new Scene(root, 550, 400));
        stage.show();


        tableView.setOnMouseClicked(e -> {
            Author a = tableView.getSelectionModel().getSelectedItem();
            if (a != null) {
                firstNameField.setText(a.getFirstName());
                lastNameField.setText(a.getLastName());
            }
        });
    }


    private void loadAuthors() {
        String sql = "SELECT * FROM Authors";
        List<Author> list = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Author(
                        rs.getInt("AuthorID"),
                        rs.getString("FirstName"),
                        rs.getString("LastName")
                ));
            }

            tableView.getItems().setAll(list);

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }


    private void addAuthor() {
        String sql = "INSERT INTO Authors (FirstName, LastName) VALUES (?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, firstNameField.getText());
            ps.setString(2, lastNameField.getText());
            ps.executeUpdate();

            clearFields();
            loadAuthors();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }


    private void updateAuthor() {
        Author selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String sql = "UPDATE Authors SET FirstName=?, LastName=? WHERE AuthorID=?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, firstNameField.getText());
            ps.setString(2, lastNameField.getText());
            ps.setInt(3, selected.getAuthorID());

            ps.executeUpdate();

            loadAuthors();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }


    private void deleteAuthor() {
        Author selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String sql = "DELETE FROM Authors WHERE AuthorID=?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selected.getAuthorID());
            ps.executeUpdate();

            loadAuthors();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void clearFields() {
        firstNameField.clear();
        lastNameField.clear();
    }
}