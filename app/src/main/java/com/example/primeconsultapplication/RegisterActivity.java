package com.example.primeconsultapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {
    private EditText etName,etEmail,etPassword; private Spinner spinnerRole; private Button btnRegister;
    private FirebaseAuth auth; private FirebaseFirestore db;
    @Override protected void onCreate(Bundle savedInstanceState){super.onCreate(savedInstanceState);setContentView(R.layout.activity_register);
        auth=FirebaseAuth.getInstance();db=FirebaseFirestore.getInstance();
        etName=findViewById(R.id.etName);etEmail=findViewById(R.id.etEmail);etPassword=findViewById(R.id.etPassword);spinnerRole=findViewById(R.id.spinnerRole);btnRegister=findViewById(R.id.btnRegister);
        btnRegister.setOnClickListener(v->register());findViewById(R.id.btnBack).setOnClickListener(v->finish());
    }
    private void register(){String name=etName.getText().toString().trim(),email=etEmail.getText().toString().trim(),password=etPassword.getText().toString();
        String role=spinnerRole.getSelectedItem().toString().toLowerCase();
        if(TextUtils.isEmpty(name)||TextUtils.isEmpty(email)||TextUtils.isEmpty(password)){toast("Complete all fields.");return;}
        if(password.length()<6){toast("Password must contain at least 6 characters.");return;}
        btnRegister.setEnabled(false);
        auth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(task->{
            if(!task.isSuccessful()){btnRegister.setEnabled(true);toast("Registration failed: "+(task.getException()==null?"Unknown error":task.getException().getMessage()));return;}
            String uid=auth.getCurrentUser().getUid();Map<String,Object> user=new HashMap<>();user.put("uid",uid);user.put("name",name);user.put("email",email);user.put("role",role);user.put("createdAt", FieldValue.serverTimestamp());
            db.collection("users").document(uid).set(user).addOnSuccessListener(v->{auth.signOut();toast("Account created. Please log in.");finish();}).addOnFailureListener(e->{btnRegister.setEnabled(true);toast("Profile save failed: "+e.getMessage());});
        });
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
