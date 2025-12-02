package com.example.lab55;

import android.os.StrictMode;
import android.util.Log;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseHelper {
    private static final String TAG = "DatabaseHelper";

    // Thông tin kết nối database
    // IP 10.0.2.2 là địa chỉ loopback đặc biệt của Android Emulator để trỏ về máy
    // tính host
    private static final String SERVER = "10.0.2.2";
    // Port của Named Instance MSSQLSERVER1 (User đã cung cấp)
    private static final String PORT = "49728";
    private static final String DATABASE = "ShoeStore";
    private static final String USERNAME = "sa";
    private static final String PASSWORD = "123";

    // Connection string dùng Port trực tiếp (Ổn định hơn dùng Instance name)
    private static final String CONNECTION_URL = "jdbc:jtds:sqlserver://" + SERVER + ":" + PORT + "/" + DATABASE;

    /**
     * Tạo kết nối đến database
     */
    public static Connection getConnection() {
        Connection connection = null;
        try {
            // Cho phép network operations trên main thread (chỉ dùng cho demo, nên dùng
            // AsyncTask trong production)
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder()
                    .permitAll().build();
            StrictMode.setThreadPolicy(policy);

            // Load JTDS driver
            Class.forName("net.sourceforge.jtds.jdbc.Driver");

            // Tạo kết nối
            connection = DriverManager.getConnection(CONNECTION_URL, USERNAME, PASSWORD);
            Log.d(TAG, "Kết nối database thành công!");

        } catch (ClassNotFoundException e) {
            Log.e(TAG, "JTDS Driver không tìm thấy: " + e.getMessage());
        } catch (SQLException e) {
            Log.e(TAG, "Lỗi kết nối database: " + e.getMessage());
        }
        return connection;
    }

    /**
     * Đăng nhập user
     * 
     * @param username Username hoặc Email
     * @param password Mật khẩu
     * @return User object nếu đăng nhập thành công, null nếu thất bại
     */
    public static User loginUser(String username, String password) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        User user = null;

        try {
            connection = getConnection();
            if (connection == null) {
                return null;
            }

            // Query kiểm tra username/email và password
            String query = "SELECT * FROM Users WHERE (Username = ? OR Email = ?) AND Password = ?";
            statement = connection.prepareStatement(query);
            statement.setString(1, username);
            statement.setString(2, username);
            statement.setString(3, password);

            resultSet = statement.executeQuery();

            if (resultSet.next()) {
                // Tạo User object từ kết quả
                user = new User();
                user.setUserID(resultSet.getInt("UserID"));
                user.setUsername(resultSet.getString("Username"));
                user.setPassword(resultSet.getString("Password"));
                user.setFullName(resultSet.getString("FullName"));
                user.setEmail(resultSet.getString("Email"));
                user.setPhone(resultSet.getString("Phone"));
                user.setRole(resultSet.getString("Role"));
                user.setCreatedAt(resultSet.getString("CreatedAt"));

                Log.d(TAG, "Đăng nhập thành công: " + user.getUsername());
            } else {
                Log.d(TAG, "Đăng nhập thất bại: Sai username/email hoặc mật khẩu");
            }

        } catch (SQLException e) {
            Log.e(TAG, "Lỗi khi đăng nhập: " + e.getMessage());
        } finally {
            closeResources(connection, statement, resultSet);
        }

        return user;
    }

    /**
     * Đăng ký user mới
     * 
     * @param user User object chứa thông tin đăng ký
     * @return true nếu đăng ký thành công, false nếu thất bại
     */
    public static boolean registerUser(User user) {
        Connection connection = null;
        PreparedStatement checkStatement = null;
        PreparedStatement insertStatement = null;
        ResultSet resultSet = null;
        boolean success = false;

        try {
            connection = getConnection();
            if (connection == null) {
                return false;
            }

            // Kiểm tra username đã tồn tại chưa
            String checkQuery = "SELECT COUNT(*) FROM Users WHERE Username = ? OR Email = ?";
            checkStatement = connection.prepareStatement(checkQuery);
            checkStatement.setString(1, user.getUsername());
            checkStatement.setString(2, user.getEmail());
            resultSet = checkStatement.executeQuery();

            if (resultSet.next() && resultSet.getInt(1) > 0) {
                Log.d(TAG, "Username hoặc Email đã tồn tại");
                return false;
            }

            // Thêm user mới
            String insertQuery = "INSERT INTO Users (Username, Password, FullName, Email, Phone, Role) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
            insertStatement = connection.prepareStatement(insertQuery);
            insertStatement.setString(1, user.getUsername());
            insertStatement.setString(2, user.getPassword());
            insertStatement.setString(3, user.getFullName());
            insertStatement.setString(4, user.getEmail());
            insertStatement.setString(5, user.getPhone());
            insertStatement.setString(6, user.getRole() != null ? user.getRole() : "user");

            int rowsAffected = insertStatement.executeUpdate();
            success = rowsAffected > 0;

            if (success) {
                Log.d(TAG, "Đăng ký thành công: " + user.getUsername());
            } else {
                Log.d(TAG, "Đăng ký thất bại");
            }

        } catch (SQLException e) {
            Log.e(TAG, "Lỗi khi đăng ký: " + e.getMessage());
        } finally {
            closeResources(connection, checkStatement, resultSet);
            if (insertStatement != null) {
                try {
                    insertStatement.close();
                } catch (SQLException e) {
                    Log.e(TAG, "Lỗi khi đóng statement: " + e.getMessage());
                }
            }
        }

        return success;
    }

    /**
     * Lấy danh sách tất cả giày
     * 
     * @return List<Shoe> danh sách giày
     */
    public static java.util.List<Shoe> getAllShoes() {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        java.util.List<Shoe> shoeList = new java.util.ArrayList<>();

        try {
            connection = getConnection();
            if (connection == null) {
                return shoeList;
            }

            String query = "SELECT * FROM Shoes";
            statement = connection.prepareStatement(query);
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Shoe shoe = new Shoe();
                shoe.setShoeID(resultSet.getInt("ShoeID"));
                shoe.setName(resultSet.getString("Name"));
                shoe.setBrand(resultSet.getString("Brand"));
                shoe.setCategory(resultSet.getString("Category"));
                shoe.setPrice(resultSet.getDouble("Price"));
                shoe.setStock(resultSet.getInt("Stock"));
                shoe.setImageURL(resultSet.getString("ImageURL"));
                shoe.setDescription(resultSet.getString("Description"));

                shoeList.add(shoe);
            }

        } catch (SQLException e) {
            Log.e(TAG, "Lỗi khi lấy danh sách giày: " + e.getMessage());
        } finally {
            closeResources(connection, statement, resultSet);
        }

        return shoeList;
    }

    /**
     * Đóng các resources
     */
    private static void closeResources(Connection connection, PreparedStatement statement, ResultSet resultSet) {
        try {
            if (resultSet != null)
                resultSet.close();
            if (statement != null)
                statement.close();
            if (connection != null)
                connection.close();
        } catch (SQLException e) {
            Log.e(TAG, "Lỗi khi đóng resources: " + e.getMessage());
        }
    }
}
