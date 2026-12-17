package com.example.dapurvimi;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.Locale;

public class OrderSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_success);

        TextView tvOrderId = findViewById(R.id.tvOrderId);
        TextView tvSuccessTotal = findViewById(R.id.tvSuccessTotal);
        Button btnBackHome = findViewById(R.id.btnBackHome);

        String orderId = getIntent().getStringExtra("orderId");
        int totalPrice = getIntent().getIntExtra("totalPrice", 0);

        tvOrderId.setText("Order ID: " + orderId);

        NumberFormat formatter = NumberFormat.getCurrencyInstance(
                new Locale("id", "ID")
        );
        formatter.setMaximumFractionDigits(0);

        tvSuccessTotal.setText(
                "Total: " + formatter.format(totalPrice)
        );

        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(
                    OrderSuccessActivity.this,
                    MainActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
            );

            startActivity(intent);
            finish();
        });
    }
}
