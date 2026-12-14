package com.example.primeconsultapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class AppointmentListActivity extends AppCompatActivity {
    private LinearLayout list; private TextView empty; private String role; private FirebaseFirestore db;
    @Override protected void onCreate(Bundle savedInstanceState){super.onCreate(savedInstanceState);setContentView(R.layout.activity_appointment_list);role=getIntent().getStringExtra("role");if(role==null)role="student";db=FirebaseFirestore.getInstance();list=findViewById(R.id.appointmentContainer);empty=findViewById(R.id.txtEmpty);findViewById(R.id.btnClose).setOnClickListener(v->finish());load();}
    private void load(){String uid=FirebaseAuth.getInstance().getCurrentUser()==null?null:FirebaseAuth.getInstance().getCurrentUser().getUid();if(uid==null)return;String field=role.equals("lecturer")?"lecturerId":"studentId";
        db.collection("appointments").whereEqualTo(field,uid).get().addOnSuccessListener(snapshot->{list.removeAllViews();if(snapshot.isEmpty()){empty.setVisibility(View.VISIBLE);return;}empty.setVisibility(View.GONE);
            List<QueryDocumentSnapshot> docs=new ArrayList<>();for(QueryDocumentSnapshot d:snapshot)docs.add(d);docs.sort((a,b)->(safe(b.getString("date"))+safe(b.getString("time"))).compareTo(safe(a.getString("date"))+safe(a.getString("time"))));
            for(QueryDocumentSnapshot d:docs)addCard(d);
        }).addOnFailureListener(e->Toast.makeText(this,"Could not load appointments: "+e.getMessage(),Toast.LENGTH_LONG).show());
    }
    private void addCard(QueryDocumentSnapshot d){View v=LayoutInflater.from(this).inflate(R.layout.item_appointment,list,false);
        ((TextView)v.findViewById(R.id.itemTitle)).setText(safe(d.getString("topic")));
        String other=role.equals("lecturer")?"Student: "+safe(d.getString("studentName")):"Lecturer: "+safe(d.getString("lecturerName"));
        ((TextView)v.findViewById(R.id.itemOther)).setText(other);
        ((TextView)v.findViewById(R.id.itemWhen)).setText(safe(d.getString("date"))+" at "+safe(d.getString("time")));
        TextView status=v.findViewById(R.id.itemStatus);status.setText("Status: "+safe(d.getString("status")));
        TextView details=v.findViewById(R.id.itemDetails);String text=d.getString("details");details.setText(text==null||text.trim().isEmpty()?"No additional details":text);
        Button approve=v.findViewById(R.id.btnApprove),reject=v.findViewById(R.id.btnReject);
        if(role.equals("lecturer")&&"Pending".equals(d.getString("status"))){approve.setVisibility(View.VISIBLE);reject.setVisibility(View.VISIBLE);approve.setOnClickListener(x->updateStatus(d.getId(),"Approved"));reject.setOnClickListener(x->updateStatus(d.getId(),"Rejected"));}
        list.addView(v);
    }
    private void updateStatus(String id,String status){db.collection("appointments").document(id).update("status",status).addOnSuccessListener(v->{Toast.makeText(this,"Request "+status.toLowerCase()+".",Toast.LENGTH_SHORT).show();load();}).addOnFailureListener(e->Toast.makeText(this,"Update failed: "+e.getMessage(),Toast.LENGTH_LONG).show());}
    private String safe(String s){return s==null?"":s;}
}
