package com.example.property.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// SQL Server مبيعملش الداتابيز لوحده زي ما بيعمل الجداول،
// فالكلاس ده بيتصل بالداتابيز الرئيسية (master) وبيعمل الداتابيز بتاعتنا لو مش موجودة.
// بيشتغل قبل ما Spring يبدأ يتعامل مع الداتابيز (شوف PropertyApplication).
public class DatabaseCreator {

    public static void createIfNotExists(String url, String username, String password) {
        // الكلاس ده لـ SQL Server بس. H2 بتعمل نفسها لوحدها.
        if (url == null || !url.startsWith("jdbc:sqlserver")) {
            return;
        }

        // نطلّع اسم الداتابيز من الـ url (الجزء بعد databaseName=)
        Matcher matcher = Pattern.compile("databaseName=([^;]+)").matcher(url);
        if (!matcher.find()) {
            return;
        }
        String dbName = matcher.group(1);

        // أمان: الاسم يبقى حروف وأرقام و _ بس
        if (!dbName.matches("[A-Za-z0-9_]+")) {
            throw new IllegalArgumentException(
                    "Database name can contain only letters, numbers and _ : " + dbName);
        }

        // نتصل بـ master بدل الداتابيز اللي لسه مش موجودة
        String masterUrl = url.replace("databaseName=" + dbName, "databaseName=master");

        try (Connection connection = DriverManager.getConnection(masterUrl, username, password);
             Statement statement = connection.createStatement()) {

            // لو الداتابيز مش موجودة اعملها
            statement.execute("IF DB_ID('" + dbName + "') IS NULL CREATE DATABASE [" + dbName + "]");
            System.out.println("Database '" + dbName + "' is ready.");

        } catch (SQLException e) {
            throw new IllegalStateException("Could not connect to SQL Server or create database '" + dbName
                    + "'. Check that SQL Server is running, TCP/IP is enabled on port 1433, and the "
                    + "username/password in application.properties are correct. Details: " + e.getMessage(), e);
        }
    }
}
