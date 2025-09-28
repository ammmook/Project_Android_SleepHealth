package th.ac.mju.itsci.project_sleephealth;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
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

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import th.ac.mju.itsci.project_sleephealth.manager.GlobalClass;
import th.ac.mju.itsci.project_sleephealth.model.UserModel;

public class EditProfileActivity extends AppCompatActivity {
    GlobalClass globalClass;
    String username;
    TextInputEditText edit_username, edit_password, edit_confirm_password;
    RadioGroup rg_gender;
    AutoCompleteTextView birthYearDropdown, hoursDropdown, minutesDropdown;
    ArrayAdapter<String> adapter, hoursAdapter, minutesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        BottomNavigationView navView = findViewById(R.id.bottomNavigationView);
        navView.setSelectedItemId(R.id.profile);
        navView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.home) {
                    startActivity(new Intent(EditProfileActivity.this, MainActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.history) {
                    startActivity(new Intent(EditProfileActivity.this, ListRecordSleepActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.sleepRank) {
                    startActivity(new Intent(EditProfileActivity.this, SleepRankActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.profile) {
                    return true;
                }
                return false;
            }
        });

        globalClass = (GlobalClass) getApplicationContext();
        username = globalClass.getUsername();

        edit_username = findViewById(R.id.edit_username);
        edit_password = findViewById(R.id.edit_password);
        edit_confirm_password = findViewById(R.id.edit_confirm_password);
        rg_gender = findViewById(R.id.edit_gender_radio_group);
        birthYearDropdown = findViewById(R.id.edit_birth_year_dropdown);
        hoursDropdown = findViewById(R.id.edit_latency_hours_dropdown);
        minutesDropdown = findViewById(R.id.edit_latency_minutes_dropdown);

        showProfile();
        setupBirthYearDropdown();
        setupSleepLatencyDropdown();
    }

    private void setupBirthYearDropdown() {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        List<String> years = new ArrayList<>();

        for (int year = currentYear - 13; year >= currentYear - 100; year--) {
            years.add(String.valueOf(year));
        }

        adapter = new ArrayAdapter<>(this, R.layout.dropdown_item, years);

        if (birthYearDropdown != null) {
            birthYearDropdown.setAdapter(adapter);

            birthYearDropdown.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    birthYearDropdown.showDropDown();
                }
            });
        } else {
            Toast.makeText(this, "เกิดข้อผิดพลาด: ไม่พบ AutoCompleteTextView", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupSleepLatencyDropdown() {
        String[] hours = new String[4];
        for (int i = 0; i < hours.length; i++) {
            hours[i] = String.valueOf(i);
        }
        hoursAdapter = new ArrayAdapter<>(this, R.layout.dropdown_item, hours);
        if (hoursDropdown != null) {
            hoursDropdown.setAdapter(hoursAdapter);
            hoursDropdown.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    hoursDropdown.showDropDown();
                }
            });
        }

        String[] minutes = new String[12];
        for (int i = 0; i < minutes.length; i++) {
            minutes[i] = String.valueOf(i * 5);
        }
        minutesAdapter = new ArrayAdapter<>(this, R.layout.dropdown_item, minutes);
        if (minutesDropdown != null) {
            minutesDropdown.setAdapter(minutesAdapter);
            minutesDropdown.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    minutesDropdown.showDropDown();
                }
            });
        }
    }

    public void showProfile() {
        DatabaseReference dr = FirebaseDatabase
                .getInstance("https://it411-project-19558-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users")
                .child(username);

        edit_username.setText(username);
        dr.get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (task.isSuccessful()) {
                    DataSnapshot snapshot = task.getResult();
                    if (snapshot.exists()) {
                        Long gender = snapshot.child("gender").getValue(Long.class);
                        Long birthYear = snapshot.child("birthYear").getValue(Long.class);
                        Long sleepLatency = snapshot.child("sleepLatency").getValue(Long.class);

                        if (gender != null) {
                            if (gender.intValue() == 1) {
                                rg_gender.check(R.id.edit_radio_male);
                            } else if (gender.intValue() == 2) {
                                rg_gender.check(R.id.edit_radio_female);
                            } else {
                                rg_gender.check(R.id.edit_radio_not_specified);
                            }
                        }

                        if (birthYear != null) {
                            birthYearDropdown.setText(String.valueOf(birthYear), false);
                        }
                        if (sleepLatency != null) {
                            int hours = (int) (sleepLatency / 60);
                            int minutes = (int) (sleepLatency % 60);

                            hoursDropdown.setText(String.valueOf(hours), false);
                            minutesDropdown.setText(String.valueOf(minutes), false);
                        }
                    }
                } else {
                    Toast.makeText(EditProfileActivity.this, "Failed to load profile data", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }


    public void onSubmitClick(View view) {
        DatabaseReference dr = FirebaseDatabase
                .getInstance("https://it411-project-19558-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users");

        final String[] new_password = {edit_password.getText().toString().trim()};
        String new_confirm_password = edit_confirm_password.getText().toString().trim();
        int genderid = rg_gender.getCheckedRadioButtonId();
        String birthYear_str = birthYearDropdown.getText().toString().trim();
        String selectedHours = hoursDropdown.getText().toString().trim();
        String selectedMinutes = minutesDropdown.getText().toString().trim();

        if (genderid == -1 || birthYear_str.isEmpty() || selectedHours.isEmpty() || selectedMinutes.isEmpty()) {
            Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!new_password[0].isEmpty()) {
            if (new_password[0].length() < 4 || new_password[0].length() > 20) {
                Toast.makeText(this, "รหัสผ่านต้องมีความยาว 4-20 ตัวอักษร", Toast.LENGTH_SHORT).show();
                return;
            }

            if(!new_password[0].matches("^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z0-9]+$")) {
                    Toast.makeText(this, "รหัสผ่านต้องทั้งมีตัวอักษรและตัวเลข", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!new_password[0].equals(new_confirm_password)) {
                Toast.makeText(this, "รหัสผ่านไม่ตรงกัน", Toast.LENGTH_SHORT).show();
                return;
            }
        } else if (new_password[0].isEmpty()) {
            if (!new_confirm_password.isEmpty()) {
                Toast.makeText(this, "รหัสผ่านไม่ตรงกัน", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        int gender_value = -1;
        if (genderid == R.id.edit_radio_male) {
            gender_value = 1;
        } else if (genderid == R.id.edit_radio_female) {
            gender_value = 2;
        } else {
            gender_value = 0;
        }

        int finalGender_value = gender_value;
        int birthYear = Integer.parseInt(birthYear_str);

        int hours = Integer.parseInt(selectedHours);
        int minutes = Integer.parseInt(selectedMinutes);
        int sleepLatency = (hours * 60) + minutes;

        dr.child(username).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // เก็บข้อมูลใน sleepData ไว้เพื่อไม่ให้หาย
                    DataSnapshot sleepDataSnapshot = snapshot.child("sleepData");

                    if (new_password[0].isEmpty()) {
                        new_password[0] = snapshot.child("password").getValue(String.class);
                    }

                    // สร้าง UserModel และใช้ updateChildren เพื่อไม่ลบ sleepData
                    UserModel user = new UserModel(username, birthYear, finalGender_value, sleepLatency, new_password[0]);

                    // อัพเดตข้อมูลโปรไฟล์
                    dr.child(username).setValue(user).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            // เก็บข้อมูล sleepData ไว้
                            dr.child(username).child("sleepData").setValue(sleepDataSnapshot.getValue()).addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    // หลังจากบันทึกข้อมูลแล้ว
                                    edit_password.setText("");
                                    edit_confirm_password.setText("");
                                    showSuccessAlert();
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(EditProfileActivity.this, "ไม่สามารถบันทึก sleepData ได้", Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(EditProfileActivity.this, "ไม่สามารถอัพเดตโปรไฟล์ได้", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(EditProfileActivity.this, "ไม่พบผู้ใช้นี้ในฐานข้อมูล", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(EditProfileActivity.this, "เกิดข้อผิดพลาดในการดึงข้อมูล", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void showSuccessAlert() {
        AlertDialog.Builder builder = new AlertDialog.Builder(EditProfileActivity.this);
        builder.setTitle("สำเร็จ");
        builder.setMessage("บันทึกข้อมูลสำเร็จ");
        builder.setPositiveButton("ตกลง", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        builder.show();
    }

    public void onLockoutClick(View view) {
        AlertDialog.Builder builder = new AlertDialog.Builder(EditProfileActivity.this);
        builder.setTitle("ยืนยัน");
        builder.setMessage("แน่ใจใช่มั้ยว่าต้องการออกจากระบบ?");
        builder.setPositiveButton("ใช่", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                globalClass.setUsername("");
                Intent intent = new Intent(EditProfileActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
        builder.setNegativeButton("ไม่", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.show();
    }

}
