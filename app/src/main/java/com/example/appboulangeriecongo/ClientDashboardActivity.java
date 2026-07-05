package com.example.appboulangeriecongo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class ClientDashboardActivity extends AppCompatActivity {

    private String clientName;
    private TextView tvCardName, tvCardBonus, tvTotal, tvBonusInfo;
    private TextInputEditText etQuantity;
    private AutoCompleteTextView spinnerProduct, spinnerTime;
    private ImageView ivQRCode;
    
    private final String[] products = {"Baguette Classique (200 FCFA)", "Pain de Mie (500 FCFA)", "Croissant (300 FCFA)", "Pain au Chocolat (350 FCFA)"};
    private final int[] prices = {200, 500, 300, 350};
    private final String[] times = {"08h00 - 09h00", "12h00 - 13h00", "17h00 - 18h00"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_dashboard);

        clientName = getIntent().getStringExtra("CLIENT_NAME");
        
        setupToolbar();
        initViews();
        setupPickers();
        generateFidelityQRCode();
        loadClientData();

        etQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateTotal();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnSubmitOrder).setOnClickListener(v -> submitOrder());
    }

    private void setupToolbar() {
        ImageView btnLogout = findViewById(R.id.btn_logout);
        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finishAffinity();
        });
    }

    private void initViews() {
        tvCardName = findViewById(R.id.tvCardClientName);
        tvCardBonus = findViewById(R.id.tvCardBonus);
        tvTotal = findViewById(R.id.tvTotalCalculated);
        tvBonusInfo = findViewById(R.id.tvBonusCalculated);
        etQuantity = findViewById(R.id.etQuantity);
        spinnerProduct = findViewById(R.id.spinnerProduct);
        spinnerTime = findViewById(R.id.spinnerTime);
        ivQRCode = findViewById(R.id.ivQRCodeFidelity);
        
        tvCardName.setText(clientName);
    }

    private void setupPickers() {
        ArrayAdapter<String> productAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, products);
        spinnerProduct.setAdapter(productAdapter);
        spinnerProduct.setOnItemClickListener((parent, view, position, id) -> calculateTotal());

        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, times);
        spinnerTime.setAdapter(timeAdapter);
    }

    private void loadClientData() {
        SharedPreferences prefs = getSharedPreferences("BoulangeriePrefs", MODE_PRIVATE);
        float bonus = prefs.getFloat("client_" + clientName + "_cagnotte", 0.0f);
        tvCardBonus.setText("Solde: " + bonus + " FCFA");
    }

    private void generateFidelityQRCode() {
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap("FIDELITY_" + clientName, BarcodeFormat.QR_CODE, 400, 400);
            ivQRCode.setImageBitmap(bitmap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void calculateTotal() {
        String selected = spinnerProduct.getText().toString();
        String qtyStr = etQuantity.getText().toString();
        
        if (selected.isEmpty() || qtyStr.isEmpty()) return;

        int price = 0;
        for (int i = 0; i < products.length; i++) {
            if (products[i].equals(selected)) {
                price = prices[i];
                break;
            }
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            int total = price * qty;
            double bonus = total * 0.25;
            
            tvTotal.setText("Total à payer: " + total + " FCFA");
            tvBonusInfo.setText("Bonus à gagner (25%): " + bonus + " FCFA");
        } catch (NumberFormatException e) {
            tvTotal.setText("Total: 0 FCFA");
        }
    }

    private void submitOrder() {
        if (spinnerProduct.getText().toString().isEmpty() || etQuantity.getText().toString().isEmpty() || spinnerTime.getText().toString().isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // Simuler la génération d'un QR code de commande que l'employé scannera
        String orderData = "ORDER_" + clientName + "_" + System.currentTimeMillis();
        
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Précommande Confirmée");
        
        ImageView qrView = new ImageView(this);
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap(orderData, BarcodeFormat.QR_CODE, 500, 500);
            qrView.setImageBitmap(bitmap);
        } catch (Exception e) {}
        
        builder.setView(qrView);
        builder.setMessage("Montrez ce QR Code à la caisse lors du retrait.");
        builder.setPositiveButton("OK", (dialog, which) -> {
            etQuantity.setText("");
            spinnerProduct.setText("", false);
            spinnerTime.setText("", false);
            tvTotal.setText("Total: 0 FCFA");
        });
        builder.show();
    }
}