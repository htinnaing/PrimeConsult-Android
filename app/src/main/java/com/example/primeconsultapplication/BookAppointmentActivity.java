package com.example.primeconsultapplication;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.*;

public class BookAppointmentActivity extends AppCompatActivity {
    private Spinner spLecturer; private EditText etTopic,etDetails; private TextView tvDate,tvTime; private Button btnSubmit; private CheckBox cbConfirm;
    private final List<String> lecturerNames=new ArrayList<>(),lecturerIds=new ArrayList<>(); private String selectedDate="",selectedTime="";
    private FirebaseFirestore db;
    @Override protected void onCreate(Bundle savedInstanceState){super.onCreate(savedInstanceState);setContentView(R.layout.activity_book_appointment);db=FirebaseFirestore.getInstance();
        spLecturer=findViewById(R.id.spLecturer);etTopic=findViewById(R.id.etTopic);etDetails=findViewById(R.id.etDetails);tvDate=findViewById(R.id.tvDate);tvTime=findViewById(R.id.tvTime);btnSubmit=findViewById(R.id.btnSubmit);cbConfirm=findViewById(R.id.cbConfirm);
        findViewById(R.id.btnChooseDate).setOnClickListener(v->chooseDate());findViewById(R.id.btnChooseTime).setOnClickListener(v->chooseTime());btnSubmit.setOnClickListener(v->submit());
        loadLecturers();
    }
    private void loadLecturers(){db.collection("users").whereEqualTo("role","lecturer").get().addOnSuccessListener(snapshot->{lecturerNames.clear();lecturerIds.clear();for(QueryDocumentSnapshot d:snapshot){lecturerNames.add(d.getString("name")==null?d.getString("email"):d.getString("name"));lecturerIds.add(d.getId());}
        if(lecturerNames.isEmpty()){lecturerNames.add("No lecturers registered");}ArrayAdapter<String>a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,lecturerNames);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);spLecturer.setAdapter(a);
    }).addOnFailureListener(e->toast("Could not load lecturers: "+e.getMessage()));}
    private void chooseDate(){Calendar c=Calendar.getInstance();new DatePickerDialog(this,(view,y,m,d)->{selectedDate=String.format(Locale.getDefault(),"%04d-%02d-%02d",y,m+1,d);tvDate.setText(selectedDate);},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();}
    private void chooseTime(){Calendar c=Calendar.getInstance();new TimePickerDialog(this,(view,h,m)->{selectedTime=String.format(Locale.getDefault(),"%02d:%02d",h,m);tvTime.setText(selectedTime);},c.get(Calendar.HOUR_OF_DAY),c.get(Calendar.MINUTE),true).show();}
    private void submit(){String topic=etTopic.getText().toString().trim(),details=etDetails.getText().toString().trim();int pos=spLecturer.getSelectedItemPosition();
        if(lecturerIds.isEmpty()||pos<0||pos>=lecturerIds.size()){toast("No lecturer is available yet.");return;}if(TextUtils.isEmpty(topic)||TextUtils.isEmpty(selectedDate)||TextUtils.isEmpty(selectedTime)){toast("Choose a lecturer, topic, date and time.");return;}if(!cbConfirm.isChecked()){toast("Please confirm that the selected date and time are suitable.");return;}
        String uid=FirebaseAuth.getInstance().getCurrentUser()==null?null:FirebaseAuth.getInstance().getCurrentUser().getUid();if(uid==null){toast("Please log in again.");return;}
        btnSubmit.setEnabled(false);Map<String,Object> ap=new HashMap<>();ap.put("studentId",uid);ap.put("studentName",FirebaseAuth.getInstance().getCurrentUser().getEmail());ap.put("lecturerId",lecturerIds.get(pos));ap.put("lecturerName",lecturerNames.get(pos));ap.put("topic",topic);ap.put("details",details);ap.put("date",selectedDate);ap.put("time",selectedTime);ap.put("status","Pending");ap.put("createdAt", FieldValue.serverTimestamp());
        db.collection("appointments").add(ap).addOnSuccessListener(ref->{toast("Consultation request submitted.");finish();}).addOnFailureListener(e->{btnSubmit.setEnabled(true);toast("Booking failed: "+e.getMessage());});
    }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
