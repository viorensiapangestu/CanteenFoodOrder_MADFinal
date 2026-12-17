
package com.example.dapurvimi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.Locale;

public class OrderActivity extends AppCompatActivity {

    private Spinner spMenu;
    private SeekBar seekQuantity;
    private CheckBox cbBoba;
    private EditText etAddress;
    private TextView tvItemPrice, tvQuantity, tvOrderSummary;
    private Button btnContinueCheckout;

    private final String[] menuNames = {
            "Rice Miso Soup Tofu",
            "Hainan Chicken Rice",
            "Charsiu Chicken Rice",
            "Japanese Curry Rice",
            "Iced Drink"
    };

    private final int[] menuPrices = {
            20000, 25000, 25000, 30000, 15000
    };

    private int quantity = 1;
    private int selectedPrice = 20000;
    private boolean addBoba = false;
    private int totalPrice = 20000;

    private final int bobaPrice = 5000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        spMenu = findViewById(R.id.spMenu);
        seekQuantity = findViewById(R.id.seekQuantity);
        cbBoba = findViewById(R.id.cbBoba);
        etAddress = findViewById(R.id.etAddress);
        tvItemPrice = findViewById(R.id.tvItemPrice);
        tvQuantity = findViewById(R.id.tvQuantity);
        tvOrderSummary = findViewById(R.id.tvOrderSummary);
        btnContinueCheckout = findViewById(R.id.btnContinueCheckout);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                menuNames
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spMenu.setAdapter(adapter);

        spMenu.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id) {

                        selectedPrice = menuPrices[position];
                        updateSummary();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        seekQuantity.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        quantity = progress + 1;
                        tvQuantity.setText("Quantity: " + quantity);
                        updateSummary();
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        cbBoba.setOnCheckedChangeListener((buttonView, isChecked) -> {
            addBoba = isChecked;
            updateSummary();
        });

        btnContinueCheckout.setOnClickListener(v -> continueToCheckout());

        updateSummary();
    }

    private void updateSummary() {

        int subtotal = selectedPrice * quantity;
        int toppingTotal = addBoba ? bobaPrice * quantity : 0;

        totalPrice = subtotal + toppingTotal;

        tvItemPrice.setText(
                "Price: " + formatRupiah(selectedPrice)
        );

        tvOrderSummary.setText(
                "Subtotal: " + formatRupiah(subtotal) +
                        "\nBoba: " + formatRupiah(toppingTotal) +
                        "\nTotal: " + formatRupiah(totalPrice)
        );
    }

    private void continueToCheckout() {

        String address = etAddress.getText().toString().trim();

        if (address.isEmpty()) {
            etAddress.setError("Please enter your delivery address");
            etAddress.requestFocus();
            return;
        }

        Intent intent = new Intent(
                OrderActivity.this,
                CheckoutActivity.class
        );

        intent.putExtra("menuName",
                menuNames[spMenu.getSelectedItemPosition()]);
        intent.putExtra("quantity", quantity);
        intent.putExtra("unitPrice", selectedPrice);
        intent.putExtra("addBoba", addBoba);
        intent.putExtra("totalPrice", totalPrice);
        intent.putExtra("address", address);

        startActivity(intent);
    }

    private String formatRupiah(int amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(
                new Locale("id", "ID")
        );

        formatter.setMaximumFractionDigits(0);
        return formatter.format(amount);
    }
}
