import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

String url = "postgresql://localhost:5432";
String name = "ryanhanrui";
String password = "hanrui123";

Connection conn = DriverManager.getConnection(url, name, password);
Statement statement = conn.createStatement();
ResultSet resultSet = statement.executeQuery("");