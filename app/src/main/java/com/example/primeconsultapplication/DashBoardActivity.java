package com.example.primeconsultapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class DashBoardActivity extends AppCompatActivity {
    private String role;
    @Override protected void onCreate(Bundle savedInstanceState){super.onCreate(savedInstanceState);setContentView(R.layout.activity_dashboard);
        role=getIntent().getStringExtra("role");if(role==null)role="student";
        String name=getIntent().getStringExtra("name");TextView welcome=findViewById(R.id.txtWelcome);welcome.setText("Hello, "+(name==null?"there":name)+"!");
        TextView subtitle=findViewById(R.id.txtRole);subtitle.setText(role.equals("lecturer")?"Lecturer workspace":"Student workspace");
        Button book=findViewById(R.id.btnBook),appointments=findViewById(R.id.btnAppointments),requests=findViewById(R.id.btnRequests);
        if(role.equals("lecturer")){book.setVisibility(View.GONE);appointments.setText("My consultation requests");requests.setVisibility(View.GONE);}else{requests.setVisibility(View.GONE);appointments.setText("My appointments");}
        book.setOnClickListener(v->startActivity(new Intent(this,BookAppointmentActivity.class)));
        appointments.setOnClickListener(v->{Intent i=new Intent(this,AppointmentListActivity.class);i.putExtra("role",role);startActivity(i);});
        findViewById(R.id.btnLogout).setOnClickListener(v->{FirebaseAuth.getInstance().signOut();Intent i=new Intent(this,MainActivity.class);i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);startActivity(i);finish();});
    }
}
