package com.example.primeconsultapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin, btnGoRegister;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnLogin.setOnClickListener(v -> loginUser());

        btnGoRegister.setOnClickListener(v -> startActivity(new Intent(
                MainActivity.this,
                RegisterActivity.class)));
    }

    private void loginUser() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(password)) {

            Toast.makeText(this,
                    "Enter email and password",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser currentUser = auth.getCurrentUser();
                        if (currentUser == null) {
                            btnLogin.setEnabled(true);
                            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        String uid = currentUser.getUid();

                        db.collection("users")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(document -> {

                                    btnLogin.setEnabled(true);

                                    if (document.exists()) {

                                        String role = document.getString("role");

                                        if ("student".equals(role) ||
                                                "lecturer".equals(role)) {

                                            Intent intent = new Intent(
                                                    MainActivity.this,
                                                    DashBoardActivity.class);

                                            intent.putExtra("role", role);
                                            startActivity(intent);
                                            finish();

                                        } else {
                                            auth.signOut();
                                            Toast.makeText(this,
                                                    "Invalid user role",
                                                    Toast.LENGTH_LONG).show();
                                        }

                                    } else {
                                        auth.signOut();
                                        Toast.makeText(this,
                                                "User profile not found",
                                                Toast.LENGTH_LONG).show();
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    btnLogin.setEnabled(true);
                                    Toast.makeText(this,
                                            "Error: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });

                    } else {

                        btnLogin.setEnabled(true);

                        Exception exception = task.getException();
                        String errorMsg = exception != null ? exception.getMessage() : "Unknown error";

                        Toast.makeText(this,
                                "Login failed: " + errorMsg,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
