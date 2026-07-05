package com.example.appboulangeriecongo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

public class EmployeeDashboardActivity extends AppCompatActivity {

    private TextInputEditText etName, etPassword, etEmail, etPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_dashboard);

        ImageView btnLogout = findViewById(R.id.btn_logout);
        etName = findViewById(R.id.etClientName);
        etPassword = findViewById(R.id.etClientPassword);
        etEmail = findViewById(R.id.etClientEmail);
        etPhone = findViewById(R.id.etClientPhone);
        MaterialButton btnRegister = findViewById(R.id.btnRegisterClient);
        MaterialButton btnScanner = findViewById(R.id.btnOpenScanner);

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });

        btnRegister.setOnClickListener(v -> registerClient());

        btnScanner.setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setPrompt("Scannez un QR Code (Commande ou Fidélité)");
            options.setBeepEnabled(true);
            options.setOrientationLocked(true);
            barcodeLauncher.launch(options);
        });
    }

    private void registerClient() {
        String name = etName.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir au moins le nom et le mot de passe", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("BoulangeriePrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        
        // Simplement stocker les infos du client (pour la démo, on utilise le nom comme clé)
        editor.putString("client_" + name + "_pass", pass);
        editor.putString("client_" + name + "_email", email);
        editor.putString("client_" + name + "_phone", phone);
        editor.putFloat("client_" + name + "_cagnotte", 0.0f);
        editor.putBoolean("has_clients", true);
        editor.apply();

        Toast.makeText(this, "Client " + name + " enregistré avec succès !", Toast.LENGTH_LONG).show();
        
        // Vider les champs
        etName.setText("");
        etPassword.setText("");
        etEmail.setText("");
        etPhone.setText("");
    }

    private final ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(new ScanContract(),
            result -> {
                if(result.getContents() == null) {
                    Toast.makeText(this, "Scan annulé", Toast.LENGTH_LONG).show();
                } else {
                    processScanResult(result.getContents());
                }
            });

    private void processScanResult(String data) {
        // Logique de traitement des QR Codes
        if (data.startsWith("ORDER_")) {
            // Contexte A: Commande
            showOrderDialog(data);
        } else if (data.startsWith("FIDELITY_")) {
            // Contexte B: Fidélité
            showFidelityDialog(data);
        } else {
            Toast.makeText(this, "QR Code non reconnu", Toast.LENGTH_SHORT).show();
        }
    }

    private void showOrderDialog(String orderId) {
        // Simulation d'une confirmation de commande
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Validation Commande");
        builder.setMessage("Commande : " + orderId + "\nConfirmer la réception du paiement ?");
        builder.setPositiveButton("Confirmer", (dialog, which) -> {
            Toast.makeText(this, "Paiement validé ! Bonus de 25% ajouté.", Toast.LENGTH_SHORT).show();
            // Ici on ajouterait les 25% à la cagnotte
        });
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void showFidelityDialog(String clientId) {
        String name = clientId.replace("FIDELITY_", "");
        SharedPreferences prefs = getSharedPreferences("BoulangeriePrefs", MODE_PRIVATE);
        float balance = prefs.getFloat("client_" + name + "_cagnotte", 0.0f);

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Fidélité : " + name);
        builder.setMessage("Solde Cagnotte : " + balance + " FCFA\nAppliquer une réduction ?");
        builder.setPositiveButton("Utiliser Solde", (dialog, which) -> {
            Toast.makeText(this, "Réduction appliquée", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Fermer", null);
        builder.show();
    }
}