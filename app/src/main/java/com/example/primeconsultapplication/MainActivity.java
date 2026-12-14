package com.example.primeconsultapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        auth = FirebaseAuth.getInstance(); db = FirebaseFirestore.getInstance();
        etEmail = findViewById(R.id.etEmail); etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(v -> login());
        findViewById(R.id.btnGoRegister).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        String email=etEmail.getText().toString().trim(), password=etPassword.getText().toString();
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) { toast("Enter your email and password."); return; }
        btnLogin.setEnabled(false);
        auth.signInWithEmailAndPassword(email,password).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) { btnLogin.setEnabled(true); toast("Login failed: "+(task.getException()==null?"Unknown error":task.getException().getMessage())); return; }
            if (auth.getCurrentUser()==null) { btnLogin.setEnabled(true); toast("Account not found."); return; }
            String uid=auth.getCurrentUser().getUid();
            db.collection("users").document(uid).get().addOnSuccessListener(doc -> {
                btnLogin.setEnabled(true);
                if (!doc.exists()) { auth.signOut(); toast("User profile not found in Firestore."); return; }
                String role=doc.getString("role");
                if (!"student".equals(role) && !"lecturer".equals(role)) { auth.signOut(); toast("Invalid account role."); return; }
                Intent i=new Intent(this,DashBoardActivity.class); i.putExtra("role",role); i.putExtra("name",doc.getString("name"));
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK); startActivity(i);
            }).addOnFailureListener(e->{btnLogin.setEnabled(true);toast("Could not load profile: "+e.getMessage());});
        });
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
