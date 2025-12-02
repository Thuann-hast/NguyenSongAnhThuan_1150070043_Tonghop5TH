package com.example.lab55;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private TextView registerTextView;
    private TextView forgotPasswordTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Khởi tạo các view
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerTextView = findViewById(R.id.registerTextView);
        forgotPasswordTextView = findViewById(R.id.forgotPasswordTextView);

        // Xử lý sự kiện nút Login
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                } else {
                    // Thực hiện đăng nhập với database
                    new LoginTask().execute(email, password);
                }
            }
        });

        // Xử lý sự kiện chuyển sang màn hình đăng ký
        registerTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        // Xử lý sự kiện quên mật khẩu
        forgotPasswordTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this, "Chức năng quên mật khẩu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * AsyncTask để thực hiện đăng nhập trên background thread
     */
    private class LoginTask extends AsyncTask<String, Void, User> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // Disable nút login khi đang xử lý
            loginButton.setEnabled(false);
            loginButton.setText("Đang đăng nhập...");
        }

        @Override
        protected User doInBackground(String... params) {
            String username = params[0];
            String password = params[1];

            // Gọi DatabaseHelper để đăng nhập
            return DatabaseHelper.loginUser(username, password);
        }

        @Override
        protected void onPostExecute(User user) {
            super.onPostExecute(user);

            // Enable lại nút login
            loginButton.setEnabled(true);
            loginButton.setText("Đăng nhập");

            if (user != null) {
                // Đăng nhập thành công
                Toast.makeText(LoginActivity.this,
                        "Chào mừng " + user.getFullName() + "!",
                        Toast.LENGTH_SHORT).show();

                // Chuyển sang MainActivity hoặc màn hình chính
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("USER_ID", user.getUserID());
                intent.putExtra("USERNAME", user.getUsername());
                intent.putExtra("FULL_NAME", user.getFullName());
                intent.putExtra("ROLE", user.getRole());
                startActivity(intent);
                finish();
            } else {
                // Đăng nhập thất bại
                Toast.makeText(LoginActivity.this,
                        "Đăng nhập thất bại! Sai tên đăng nhập hoặc mật khẩu.",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}
