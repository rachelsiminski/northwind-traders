package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        String password = System.getenv("DB_PASSWORD");
        Scanner scanner = new Scanner(System.in);

        if (password == null) {
            System.out.println("DB_PASSWORD is not set");
        }
//        else {
//            System.out.println("DB_PASSWORD is set: " + password.length() + " characters");
//        }

        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
        dataSource.setUsername("root");
        dataSource.setPassword(System.getenv("DB_PASSWORD"));

        String sql = """
                SELECT CategoryName
                FROM categories""";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            System.out.println("~~  Categories  ~~\n");
            int i = 1;
            while (resultSet.next()) {
                String name = resultSet.getString("CategoryName");
                System.out.println(i + ") " + name);
                i++;
            }
        } catch (SQLException e) {
            System.out.println("Error accessing database. Please try again.");
            //e.printStackTrace();
        }

        System.out.println("\nEnter the number for the category you'd like to search: ");
        String categoryIdString = scanner.nextLine().trim();

        int categoryId;
        try {
            categoryId = Integer.parseInt(categoryIdString);
        } catch (NumberFormatException e) {
            System.out.println("Unable to parse category id value, please enter a whole number like 1, 2, 3, etc.");
            //e.printStackTrace();
            return;
        }
        String sql2 = """
                SELECT ProductName, UnitsInStock
                FROM products
                WHERE CategoryID = ?""";

        try (Connection connection2 = dataSource.getConnection();
             PreparedStatement preparedStatement2 = connection2.prepareStatement(sql2);) {
            preparedStatement2.setInt(1, categoryId);
            try (ResultSet resultSet2 = preparedStatement2.executeQuery()) {
                boolean foundAny = false;
                while (resultSet2.next()) {
                    foundAny = true;
                    String name = resultSet2.getString("ProductName");
                    int unitsInStock = resultSet2.getInt("UnitsInStock");
                    System.out.printf("Product: %s | Units in Stock: %d%n", name, unitsInStock);
                }
                if (!foundAny) {
                    System.out.println("No products found for Category ID " + categoryId);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error accessing database. Please try again.");
            //e.printStackTrace();
        }
    }
}
