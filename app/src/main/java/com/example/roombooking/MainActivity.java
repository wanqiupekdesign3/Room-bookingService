package com.example.roombooking;

import android.os.Bundle;
import android.content.Intent;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.EditText;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText emailField = findViewById(R.id.etUsername);
        EditText passwordField = findViewById(R.id.etPassword);

        findViewById(R.id.btnLogin).setOnClickListener(view -> {
            String email = emailField.getText().toString().trim();
            String password = passwordField.getText().toString();

            Class<?> dashboard;
            if ("employee@.com".equalsIgnoreCase(email)
                    && "".equals(password)) {
                dashboard = EmployeeDashboardActivity.class;
            } else if ("manager@.com".equalsIgnoreCase(email)
                    && "".equals(password)) {
                dashboard = ManagerDashboardActivity.class;
            } else {
                passwordField.setError("Incorrect email or password");
                return;
            }

            passwordField.getText().clear();
            startActivity(new Intent(MainActivity.this, dashboard));
        });
    }
}