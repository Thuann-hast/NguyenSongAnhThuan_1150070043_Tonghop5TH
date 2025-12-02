package com.example.lab55;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText emailEditText;
    private EditText fullNameEditText;
    private EditText phoneEditText;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button registerButton;
    private ImageButton backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Khởi tạo các view
        usernameEditText = findViewById(R.id.usernameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        fullNameEditText = findViewById(R.id.fullNameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        registerButton = findViewById(R.id.registerButton);
        backButton = findViewById(R.id.backButton);

        // Xử lý sự kiện nút Register
        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = usernameEditText.getText().toString().trim();
                String email = emailEditText.getText().toString().trim();
                String fullName = fullNameEditText.getText().toString().trim();
                String phone = phoneEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();
                String confirmPassword = confirmPasswordEditText.getText().toString().trim();

                // Validate input
                if (username.isEmpty() || email.isEmpty() || fullName.isEmpty() ||
                        phone.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                } else if (!password.equals(confirmPassword)) {
                    Toast.makeText(RegisterActivity.this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show();
                } else if (password.length() < 6) {
                    Toast.makeText(RegisterActivity.this, "Mật khẩu phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT)
                            .show();
                } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(RegisterActivity.this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
                } else {
                    // Tạo User object và thực hiện đăng ký
                    User newUser = new User(username, password, fullName, email, phone);
                    new RegisterTask().execute(newUser);
                }
            }
        });

        // Xử lý sự kiện nút Back
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Quay lại màn hình trước
            }
        });
    }

    /**
     * AsyncTask để thực hiện đăng ký trên background thread
     */
    private class RegisterTask extends AsyncTask<User, Void, Boolean> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // Disable nút register khi đang xử lý
            registerButton.setEnabled(false);
            registerButton.setText("Đang đăng ký...");
        }

        @Override
        protected Boolean doInBackground(User... params) {
            User user = params[0];

            // Gọi DatabaseHelper để đăng ký
            return DatabaseHelper.registerUser(user);
        }

        @Override
        protected void onPostExecute(Boolean success) {
            super.onPostExecute(success);

            // Enable lại nút register
            registerButton.setEnabled(true);
            registerButton.setText("Đăng ký");

            if (success) {
                // Đăng ký thành công
                Toast.makeText(RegisterActivity.this,
                        "Đăng ký thành công! Vui lòng đăng nhập.",
                        Toast.LENGTH_SHORT).show();
                finish(); // Quay lại màn hình đăng nhập
            } else {
                // Đăng ký thất bại
                Toast.makeText(RegisterActivity.this,
                        "Đăng ký thất bại! Username hoặc Email đã tồn tại.",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}
