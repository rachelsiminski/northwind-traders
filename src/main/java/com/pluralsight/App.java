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
        } else {
            System.out.println("DB_PASSWORD is set: " + password.length() + " characters");
        }

        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
        dataSource.setUsername("root");
        dataSource.setPassword(System.getenv("DB_PASSWORD"));

        String sql = """
                SELECT ProductName
                FROM products""";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                String name = resultSet.getString("ProductName");
                System.out.printf("Product: %s%n", name);
            }
        } catch (SQLException e) {
            System.out.println("Error accessing database. Please try again.");
            //e.printStackTrace();
        }
    }
}
