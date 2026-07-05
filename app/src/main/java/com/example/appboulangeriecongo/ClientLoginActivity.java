package com.example.appboulangeriecongo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ClientLoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_login);

        ImageView btnLogout = findViewById(R.id.btn_logout);
        TextInputEditText etName = findViewById(R.id.etClientName);
        TextInputEditText etPassword = findViewById(R.id.etClientPassword);
        MaterialButton btnLogin = findViewById(R.id.btnClientLogin);

        btnLogout.setOnClickListener(v -> finish());

        btnLogin.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            SharedPreferences prefs = getSharedPreferences("BoulangeriePrefs", MODE_PRIVATE);
            String savedPass = prefs.getString("client_" + name + "_pass", null);

            if (savedPass != null && savedPass.equals(password)) {
                Intent intent = new Intent(this, ClientDashboardActivity.class);
                intent.putExtra("CLIENT_NAME", name);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Identifiants incorrects", Toast.LENGTH_SHORT).show();
            }
        });
    }
}