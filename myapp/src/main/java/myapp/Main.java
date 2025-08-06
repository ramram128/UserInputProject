package myapp;

import static spark.Spark.*;
import java.sql.*;
import java.util.*;
import com.google.gson.Gson;

public class Main {
    static Connection connection;

    public static void main(String[] args) {
        port(getHerokuAssignedPort());
        staticFiles.location("/public");

        connectToDB();

        post("/add", (req, res) -> {
            String name = req.queryParams("name");
            PreparedStatement stmt = connection.prepareStatement("INSERT INTO people (name) VALUES (?)");
            stmt.setString(1, name);
            stmt.executeUpdate();
            res.redirect("/");
            return null;
        });

        get("/names", (req, res) -> {
            res.type("application/json");
            List<String> names = new ArrayList<>();
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT name FROM people");
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
            return new Gson().toJson(names);
        });
    }

    static void connectToDB() {
        try {
            String dbUrl = System.getenv("DATABASE_URL");
            dbUrl = dbUrl.replace("postgres://", "jdbc:postgresql://");
            connection = DriverManager.getConnection(dbUrl);
            Statement stmt = connection.createStatement();
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS people (id SERIAL PRIMARY KEY, name TEXT NOT NULL)");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static int getHerokuAssignedPort() {
        String port = System.getenv("PORT");
        if (port != null) {
            return Integer.parseInt(port);
        }
        return 4567;
    }
}
