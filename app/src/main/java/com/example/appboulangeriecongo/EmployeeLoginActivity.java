package com.example.appboulangeriecongo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class EmployeeLoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_login);

        ImageView btnLogout = findViewById(R.id.btn_logout);
        TextInputEditText etPassword = findViewById(R.id.etPassword);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);

        btnLogout.setOnClickListener(v -> finish());

        btnLogin.setOnClickListener(v -> {
            String password = etPassword.getText().toString();
            // Mot de passe par défaut pour le test
            if ("admin123".equals(password)) {
                startActivity(new Intent(this, EmployeeDashboardActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Mot de passe incorrect", Toast.LENGTH_SHORT).show();
            }
        });
    }
}