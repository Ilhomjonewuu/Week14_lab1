package org.example;

import java.sql.*;
import java.util.Scanner;

public class AuthorsBrowser {

    public static void main(String[] args) {


        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Authors")) {

            System.out.println("All authors:");

            while (rs.next()) {
                int id = rs.getInt("AuthorID");
                String firstName = rs.getString("FirstName");
                String lastName = rs.getString("LastName");

                System.out.println("ID: " + id + " — " + firstName + " " + lastName);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }


        Scanner scanner = new Scanner(System.in);
        System.out.print("\nEnter last-name prefix to search: ");
        String prefix = scanner.nextLine();

        String query = "SELECT * FROM Authors WHERE LastName LIKE ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, prefix + "%");

            ResultSet rs = pstmt.executeQuery();

            boolean found = false;

            while (rs.next()) {
                found = true;

                int id = rs.getInt("AuthorID");
                String firstName = rs.getString("FirstName");
                String lastName = rs.getString("LastName");

                System.out.println("ID: " + id + " — " + firstName + " " + lastName);
            }

            if (!found) {
                System.out.println("No results found.");
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        scanner.close();
    }
}
