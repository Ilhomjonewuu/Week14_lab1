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

public class TitlesBrowser extends Application {

    private TableView<AuthorBook> tableView = new TableView<>();
    private TextField searchField = new TextField();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {


        TableColumn<AuthorBook, String> firstNameCol = new TableColumn<>("First Name");
        firstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<AuthorBook, String> lastNameCol = new TableColumn<>("Last Name");
        lastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        TableColumn<AuthorBook, String> isbnCol = new TableColumn<>("ISBN");
        isbnCol.setCellValueFactory(new PropertyValueFactory<>("isbn"));

        TableColumn<AuthorBook, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(230); // required

        tableView.getColumns().addAll(firstNameCol, lastNameCol, isbnCol, titleCol);


        searchField.setPromptText("Last-name prefix");

        Button searchBtn = new Button("Search");
        searchBtn.setOnAction(e -> {
            String prefix = searchField.getText().trim();
            if (prefix.isEmpty()) {
                loadData("%");
            } else {
                loadData(prefix + "%");
            }
        });

        HBox searchBox = new HBox(10, searchField, searchBtn);

        VBox root = new VBox(10, tableView, searchBox);
        root.setPadding(new Insets(15));


        loadData("%");

        stage.setTitle("Titles Browser");
        stage.setScene(new Scene(root, 640, 400));
        stage.show();
    }


    private void loadData(String pattern) {
        String sql = """
                SELECT a.FirstName, a.LastName, t.ISBN, t.Title
                FROM Authors a
                INNER JOIN AuthorISBN ai ON a.AuthorID = ai.AuthorID
                INNER JOIN Titles t ON ai.ISBN = t.ISBN
                WHERE a.LastName LIKE ?
                ORDER BY a.LastName, a.FirstName
                """;

        List<AuthorBook> list = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new AuthorBook(
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getString("ISBN"),
                        rs.getString("Title")
                ));
            }

            tableView.getItems().setAll(list);

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}