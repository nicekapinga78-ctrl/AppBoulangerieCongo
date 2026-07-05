package com.example.appboulangeriecongo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialButton btnEmployee = findViewById(R.id.btnEmployee);
        MaterialButton btnClient = findViewById(R.id.btnClient);
      


        btnEmployee.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, EmployeeLoginActivity.class));
        });

        btnClient.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("BoulangeriePrefs", MODE_PRIVATE);
            boolean hasClients = prefs.getBoolean("has_clients", false);

            if (hasClients) {
                startActivity(new Intent(MainActivity.this, ClientLoginActivity.class));
            } else {
                Toast.makeText(this, "Accès refusé : Aucun client n'est encore enregistré dans le système.", Toast.LENGTH_LONG).show();
            }
        });
    }
}