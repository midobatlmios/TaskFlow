package com.dwfsd.taskflow.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.dwfsd.taskflow.R;
import com.dwfsd.taskflow.controller.AuthController;
import com.dwfsd.taskflow.model.User;

public class LoginActivity extends AppCompatActivity {

    private EditText      etUsername, etPassword;
    private Button        btnLogin;
    private TextView      tvRegister;
    private AuthController authController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Init controller
        authController = new AuthController(this);

        // Bind views
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin   = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        // Login button
        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show();
                return;
            }

            User user = authController.login(username, password);
            if (user != null) {
                Intent intent = new Intent(LoginActivity.this, TaskListActivity.class);
                intent.putExtra("userId", user.getId());
                intent.putExtra("username", user.getUsername());
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, getString(R.string.error_invalid_credentials), Toast.LENGTH_SHORT).show();
            }
        });

        // Register link (placeholder for now)
        tvRegister.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.feature_coming_soon), Toast.LENGTH_SHORT).show();
        });
    }
}