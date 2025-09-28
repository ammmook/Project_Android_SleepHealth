package th.ac.mju.itsci.project_sleephealth;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import th.ac.mju.itsci.project_sleephealth.model.UserModel;

public class RegisterActivity extends AppCompatActivity {
    TextInputEditText ed_username, ed_pwd;
    AutoCompleteTextView birthYearDropdown, hoursDropdown, minutesDropdown;
    RadioGroup rg_gender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setupBirthYearDropdown();
        setupSleepLatencyDropdown();

        ed_username = findViewById(R.id.regis_username);
        ed_pwd = findViewById(R.id.regis_pwd);
        rg_gender = findViewById(R.id.gender_radio_group);
        birthYearDropdown = findViewById(R.id.birth_year_dropdown);
        hoursDropdown = findViewById(R.id.latency_hours_dropdown);
        minutesDropdown = findViewById(R.id.latency_minutes_dropdown);
    }

    private void setupBirthYearDropdown() {
        AutoCompleteTextView birthYearDropdown = findViewById(R.id.birth_year_dropdown);
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        List<String> years = new ArrayList<>();

        for (int year = currentYear - 13; year >= currentYear - 100; year--) {
            years.add(String.valueOf(year));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.dropdown_item, years);
        birthYearDropdown.setAdapter(adapter);
    }

    private void setupSleepLatencyDropdown() {
        AutoCompleteTextView hoursDropdown = findViewById(R.id.latency_hours_dropdown);
        String[] hours = new String[4];
        for (int i = 0; i < hours.length; i++) {
            hours[i] = String.valueOf(i);
        }
        ArrayAdapter<String> hoursAdapter = new ArrayAdapter<>(this, R.layout.dropdown_item, hours);
        hoursDropdown.setAdapter(hoursAdapter);

        AutoCompleteTextView minutesDropdown = findViewById(R.id.latency_minutes_dropdown);
        String[] minutes = new String[12];
        for (int i = 0; i < minutes.length; i++) {
            minutes[i] = String.valueOf(i * 5);
        }
        ArrayAdapter<String> minutesAdapter = new ArrayAdapter<>(this, R.layout.dropdown_item, minutes);
        minutesDropdown.setAdapter(minutesAdapter);
    }

    public void onRegisterClick(View view) {
        String username = ed_username.getText().toString().trim();
        String pwd = ed_pwd.getText().toString().trim();
        String birthYear_str = birthYearDropdown.getText().toString().trim();
        String selectedHours = hoursDropdown.getText().toString().trim();
        String selectedMinutes = minutesDropdown.getText().toString().trim();
        int genderid = rg_gender.getCheckedRadioButtonId();

        if (username.isEmpty() || pwd.isEmpty() || genderid == -1 || birthYear_str.isEmpty() || selectedHours.isEmpty() || selectedMinutes.isEmpty()) {
            Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.length() < 5 || username.length() > 20) {
            Toast.makeText(this, "ชื่อผู้ใช้ต้องมีขนาด 5-20 ตัวอักษร", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!username.matches("^(?!\\d+$)[a-zA-Z0-9]+$")) {
            Toast.makeText(this, "ชื่อผู้ใช้ต้องมีตัวอักษรหรือตัวเลข", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pwd.length() < 4 || pwd.length() > 20) {
            Toast.makeText(this, "รหัสผ่านต้องมีความยาว 4-20 ตัวอักษร", Toast.LENGTH_SHORT).show();
            return;
        }

        if(!pwd.matches("^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z0-9]+$")) {
            Toast.makeText(this, "รหัสผ่านต้องทั้งมีตัวอักษรและตัวเลข", Toast.LENGTH_SHORT).show();
            return;
        }

        int birthYear = Integer.parseInt(birthYear_str);
        int gender_value = -1;
        if (genderid == R.id.radio_male) {
            gender_value = 1;
        } else if (genderid == R.id.radio_female) {
            gender_value = 2;
        } else {
            gender_value = 0;
        }
        int finalGender_value = gender_value;

        int hours = Integer.parseInt(selectedHours);
        int minutes = Integer.parseInt(selectedMinutes);
        int sleepLatency = (hours * 60) + minutes;

        DatabaseReference dr = FirebaseDatabase
                .getInstance("https://it411-project-19558-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users");

        dr.child(username).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Toast.makeText(RegisterActivity.this, "ชื่อผู้ใช้นี้มีผู้ใช้แล้ว", Toast.LENGTH_SHORT).show();
                } else {
                    UserModel user = new UserModel(username, birthYear, finalGender_value, sleepLatency, pwd);
                    dr.child(username).setValue(user);
                    showSuccessAlert();
                    ed_username.setText("");
                    ed_pwd.setText("");
                    rg_gender.clearCheck();
                    birthYearDropdown.setText("");
                    hoursDropdown.setText("");
                    minutesDropdown.setText("");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(RegisterActivity.this, "เกิดข้อผิดพลาดในการบันทึกข้อมูล", Toast.LENGTH_SHORT).show();
            }
        });
    }


    public void showSuccessAlert() {
        AlertDialog.Builder builder = new AlertDialog.Builder(RegisterActivity.this);
        builder.setTitle("สำเร็จ");
        builder.setMessage("บันทึกข้อมูลสำเร็จ");
        builder.setPositiveButton("ตกลง", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
        builder.show();
    }

    public void onGoLoginClick(View view) {
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}