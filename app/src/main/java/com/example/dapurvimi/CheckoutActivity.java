
package com.example.dapurvimi;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {

    private TextView tvCheckoutDetails, tvCheckoutTotal;
    private Spinner spPayment;
    private Button btnConfirmOrder;

    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;

    private String menuName, address;
    private int quantity, unitPrice, totalPrice;
    private boolean addBoba;

    private static final String TAG = "FIREBASE_ORDER";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();

        tvCheckoutDetails = findViewById(R.id.tvCheckoutDetails);
        tvCheckoutTotal = findViewById(R.id.tvCheckoutTotal);
        spPayment = findViewById(R.id.spPayment);
        btnConfirmOrder = findViewById(R.id.btnConfirmOrder);

        // Receive order data from OrderActivity
        menuName = getIntent().getStringExtra("menuName");
        quantity = getIntent().getIntExtra("quantity", 1);
        unitPrice = getIntent().getIntExtra("unitPrice", 0);
        addBoba = getIntent().getBooleanExtra("addBoba", false);
        totalPrice = getIntent().getIntExtra("totalPrice", 0);
        address = getIntent().getStringExtra("address");

        // Validate order information
        if (menuName == null || address == null) {
            Toast.makeText(this,
                    "Order information is incomplete.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Payment methods
        String[] paymentMethods = {
                "Cash on Delivery (COD)",
                "Bank Transfer",
                "E-Wallet"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                paymentMethods
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spPayment.setAdapter(adapter);

        // Display order details
        String details =
                "Menu: " + menuName +
                        "\nQuantity: " + quantity +
                        "\nUnit Price: " + formatRupiah(unitPrice) +
                        "\nBoba Topping: " + (addBoba ? "Yes" : "No") +
                        "\nDelivery Address: " + address;

        tvCheckoutDetails.setText(details);

        tvCheckoutTotal.setText(
                "Total: " + formatRupiah(totalPrice)
        );

        // Confirm order
        btnConfirmOrder.setOnClickListener(v -> saveOrder());
    }

    private void saveOrder() {

        FirebaseUser user = firebaseAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this,
                    "Please login first.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (spPayment.getSelectedItem() == null) {
            Toast.makeText(this,
                    "Please select a payment method.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnConfirmOrder.setEnabled(false);
        btnConfirmOrder.setText("SAVING ORDER...");

        String paymentMethod =
                spPayment.getSelectedItem().toString();

        // Prepare order data
        Map<String, Object> order = new HashMap<>();

        order.put("userId", user.getUid());
        order.put("email", user.getEmail());
        order.put("menuName", menuName);
        order.put("quantity", quantity);
        order.put("unitPrice", unitPrice);
        order.put("addBoba", addBoba);
        order.put("totalPrice", totalPrice);
        order.put("address", address);
        order.put("paymentMethod", paymentMethod);
        order.put("status", "Pending");
        order.put("createdAt", FieldValue.serverTimestamp());

        Log.d(TAG, "Starting order submission...");
        Log.d(TAG, "User ID: " + user.getUid());
        Log.d(TAG, "Order data: " + order);

        // Save order to Firestore
        firestore.collection("orders")
                .add(order)

                .addOnSuccessListener(documentReference -> {

                    String orderId = documentReference.getId();

                    Log.d(TAG,
                            "Order saved successfully. ID: " + orderId);

                    Toast.makeText(this,
                            "Order placed successfully!",
                            Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(
                            CheckoutActivity.this,
                            OrderSuccessActivity.class
                    );

                    intent.putExtra("orderId", orderId);
                    intent.putExtra("totalPrice", totalPrice);

                    startActivity(intent);
                    finish();
                })

                .addOnFailureListener(e -> {

                    Log.e(TAG,
                            "Failed to save order",
                            e);

                    btnConfirmOrder.setEnabled(true);
                    btnConfirmOrder.setText("CONFIRM ORDER");

                    Toast.makeText(this,
                            "Failed to save order: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // Format price into Indonesian Rupiah
    private String formatRupiah(int amount) {

        NumberFormat formatter =
                NumberFormat.getCurrencyInstance(
                        new Locale("id", "ID")
                );

        formatter.setMaximumFractionDigits(0);

        return formatter.format(amount);
    }
}
