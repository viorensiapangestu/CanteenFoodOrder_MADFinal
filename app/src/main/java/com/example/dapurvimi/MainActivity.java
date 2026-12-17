
package com.example.dapurvimi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    private TextView tvWelcome, tvEmail;
    private Button btnLogout, btnGoOrder;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        tvWelcome = findViewById(R.id.tvWelcome);
        tvEmail = findViewById(R.id.tvEmail);
        btnLogout = findViewById(R.id.btnLogout);
        btnGoOrder = findViewById(R.id.btnGoOrder);

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if (currentUser == null) {
            goToLogin();
            return;
        }

        tvEmail.setText(currentUser.getEmail());

        // Get user's name from Firestore
        firestore.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {
                        String name = document.getString("fullName");

                        if (name != null && !name.isEmpty()) {
                            tvWelcome.setText("Hi, " + name + "!");
                        } else {
                            tvWelcome.setText("Welcome to Dapur Vimi!");
                        }
                    } else {
                        tvWelcome.setText("Welcome to Dapur Vimi!");
                    }
                })
                .addOnFailureListener(e ->
                        tvWelcome.setText("Welcome to Dapur Vimi!")
                );

        // Go to Order Page
        btnGoOrder.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    OrderActivity.class
            );
            startActivity(intent);
        });

        // Logout
        btnLogout.setOnClickListener(v -> {

            firebaseAuth.signOut();

            Toast.makeText(this,
                    "Logged out successfully",
                    Toast.LENGTH_SHORT).show();

            goToLogin();
        });
    }

    private void goToLogin() {
        Intent intent = new Intent(
                MainActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
