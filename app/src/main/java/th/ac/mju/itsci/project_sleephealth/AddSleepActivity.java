package th.ac.mju.itsci.project_sleephealth;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import th.ac.mju.itsci.project_sleephealth.manager.GlobalClass;
import th.ac.mju.itsci.project_sleephealth.manager.WSManager;
import th.ac.mju.itsci.project_sleephealth.model.SleepModel;

public class AddSleepActivity extends AppCompatActivity {
    TextInputEditText dateSleep, timeBed, timeWake;
    TextView tvCalculatedDuration, tvCalculatedSleepDebt;
    String username;
    private WSManager wsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_sleep);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        BottomNavigationView navView = findViewById(R.id.bottomNavigationView);
        navView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.home) {
                    startActivity(new Intent(AddSleepActivity.this, MainActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.history) {
                    startActivity(new Intent(AddSleepActivity.this, ListRecordSleepActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.sleepRank) {
                    startActivity(new Intent(AddSleepActivity.this, SleepRankActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.profile) {
                    startActivity(new Intent(AddSleepActivity.this, EditProfileActivity.class));
                    return true;
                }
                return false;
            }
        });

        dateSleep = findViewById(R.id.etSleepDate);
        timeBed = findViewById(R.id.etBedtime);
        timeWake = findViewById(R.id.etWakeUpTime);
        tvCalculatedDuration = findViewById(R.id.tvCalculatedDuration);
        tvCalculatedSleepDebt = findViewById(R.id.tvCalculatedSleepDebt);

        GlobalClass globalClass = (GlobalClass) getApplicationContext();
        username = globalClass.getUsername();

        // สร้าง WSManager instance
        wsManager = WSManager.getWsManager(AddSleepActivity.this);
    }

    private long calculateSleepDuration(long TIB, long sleepLatency) {
        return Math.max(0, (TIB - sleepLatency));
    }

    private double calculateSleepEfficiency(long TIB, long TST) {
        return Math.round(((double) TST / TIB) * 100);
    }

    private int calculateRequiredSleep(int age) {
        int requiredSleep = 0;
        if (age >= 65) {
            requiredSleep = 7 * 60; // 7-8 ชั่วโมง (คำนวณเป็นนาที)
        } else if (age >= 18) {
            requiredSleep = 8 * 60; // 8-9 ชั่วโมง (คำนวณเป็นนาที)
        } else if (age >= 14) {
            requiredSleep = 9 * 60; // 9-11 ชั่วโมง (คำนวณเป็นนาที)
        } else if (age >= 6) {
            requiredSleep = 10 * 60; // 9-11 ชั่วโมง (คำนวณเป็นนาที)
        } else if (age >= 3) {
            requiredSleep = 11 * 60; // 10-13 ชั่วโมง (คำนวณเป็นนาที)
        } else if (age >= 1) {
            requiredSleep = 12 * 60; // 11-14 ชั่วโมง (คำนวณเป็นนาที)
        } else if (age >= 0) {
            requiredSleep = 15 * 60; // 14-17 ชั่วโมง (คำนวณเป็นนาที)
        }
        return  requiredSleep;
    }

    private long calculateSleepDebt(int requiredSleep, long SL) {
        long sleepDebt = requiredSleep - SL;
        return Math.max(0, sleepDebt);
    }

    private long[] calculateSleepPhases(long TST) {
        long lightSleep = Math.round(0.55 * TST);
        long deepSleep = Math.round(0.20 * TST);
        long remSleep = Math.round(0.25 * TST);
        return new long[]{lightSleep, deepSleep, remSleep};
    }

    // เมธอดใหม่เพื่อตรวจสอบผู้ใช้ใน Web Service
    private void checkUserInWebService(final String username, final OnUserCheckListener listener) {
        wsManager.checkUserExists(username, new WSManager.WSManagerListener() {
            @Override
            public void onComplete(Object response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.toString());
                    if (jsonObject.has("result") && jsonObject.getJSONArray("result").length() > 0) {
                        // User exists
                        listener.onUserCheckComplete(true);
                    } else {
                        // User doesn't exist or has no data
                        listener.onUserCheckComplete(false);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    listener.onUserCheckError("เกิดข้อผิดพลาดในการตรวจสอบผู้ใช้: " + e.getMessage());
                }
            }

            @Override
            public void onError(String err) {
                listener.onUserCheckError("เกิดข้อผิดพลาดในการตรวจสอบผู้ใช้: " + err);
            }
        });
    }

    // Interface สำหรับ callback ตรวจสอบผู้ใช้
    public interface OnUserCheckListener {
        void onUserCheckComplete(boolean exists);
        void onUserCheckError(String error);
    }

    public void onSaveSleepClick(View view) {
        String date = dateSleep.getText().toString().trim();
        String bedTime = timeBed.getText().toString().trim();
        String wakeUpTime = timeWake.getText().toString().trim();
        DatabaseReference dr = FirebaseDatabase
                .getInstance("https://it411-project-19558-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users")
                .child(username);

        if (date.isEmpty() || bedTime.isEmpty() || wakeUpTime.isEmpty()) {
            Toast.makeText(AddSleepActivity.this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SimpleDateFormat format = new SimpleDateFormat("HH:mm", Locale.getDefault());

            Date bedDate = format.parse(bedTime);
            Date wakeDate = format.parse(wakeUpTime);

            long bedTimeMs = bedDate.getTime();
            long wakeTimeMs = wakeDate.getTime();

            if (wakeTimeMs <= bedTimeMs) {
                if (wakeTimeMs == bedTimeMs) {
                    Toast.makeText(AddSleepActivity.this, "กรุณากรอกเวลาให้ถูกต้อง", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    wakeTimeMs += 24 * 60 * 60 * 1000;
                }
            }

            long durationMs = wakeTimeMs - bedTimeMs;
            final long TIB = durationMs / (60 * 1000);

            dr.child("sleepData").child(date).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(AddSleepActivity.this);
                        builder.setTitle("ข้อมูลการนอน");
                        builder.setMessage("คุณเคยบันทึกการนอนวันที่ " + formatDateToThai(date) + " ไว้แล้ว")
                                .setPositiveButton("ตกลง", null)
                                .show();
                    } else {
                        saveSleepData(dr, date, bedTime, wakeUpTime, TIB);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(AddSleepActivity.this, "เกิดข้อผิดพลาดในการดึงข้อมูล", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Toast.makeText(AddSleepActivity.this, "รูปแบบเวลาไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveSleepData(DatabaseReference dr, String date, String bedTime, String wakeUpTime, long TIB) {
        // การคำนวณและบันทึกข้อมูล
        dr.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Long birthYear = snapshot.child("birthYear").getValue(Long.class);
                    Long sleepLatency = snapshot.child("sleepLatency").getValue(Long.class);

                    if (birthYear != null && sleepLatency != null) {
                        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
                        int age = currentYear - birthYear.intValue();
                        int requiredSleep = calculateRequiredSleep(age);

                        long SL = calculateSleepDuration(TIB, sleepLatency);

                        long TST = TIB - sleepLatency;
                        double SE = calculateSleepEfficiency(TIB, TST);

                        long sleepDebt = calculateSleepDebt(requiredSleep, SL);

                        long[] sleepPhases = calculateSleepPhases(TST);

                        SleepModel sleepData = new SleepModel(date, bedTime, wakeUpTime, (int) TIB, (int) SE, (int) sleepDebt,
                                (int) sleepPhases[1], (int) sleepPhases[0], (int) sleepPhases[2]);

                        // บันทึกข้อมูลลงใน Firebase
                        dr.child("sleepData").child(date).setValue(sleepData);

                        // ตรวจสอบผู้ใช้ใน Web Service ก่อนที่จะบันทึกข้อมูลลงไป
                        checkUserInWebService(username, new OnUserCheckListener() {
                            @Override
                            public void onUserCheckComplete(boolean exists) {
                                try {
                                    // Create the root JSON object
                                    JSONObject requestData = new JSONObject();
                                    requestData.put("username", username);

                                    // Create an array for sleep data
                                    JSONArray sleepsArray = new JSONArray();

                                    // Create a single sleep entry
                                    JSONObject sleepEntry = new JSONObject();
                                    sleepEntry.put("sleep_date", date);
                                    sleepEntry.put("sleep_bed", bedTime);
                                    sleepEntry.put("sleep_wakeup", wakeUpTime);
                                    sleepEntry.put("sleep_duration", (int) TIB);
                                    sleepEntry.put("sleep_quality", (int) SE); // Sleep efficiency as quality
                                    sleepEntry.put("sleep_debt", (int) sleepDebt);

                                    // Add the sleep entry to the array
                                    sleepsArray.put(sleepEntry);

                                    // Add the sleeps array to the request
                                    requestData.put("sleeps", sleepsArray);

                                    // Send the JSON object to the web service
                                    wsManager.saveSleepData(requestData.toString(), new WSManager.WSManagerListener() {
                                        @Override
                                        public void onComplete(Object response) {
                                            Log.d("AddSleepActivity", "บันทึกข้อมูลการนอนลงใน Web Service สำเร็จ");
                                            Log.d("response :", response.toString());
                                            showSuccessAlert();
                                        }

                                        @Override
                                        public void onError(String err) {
                                            Log.e("AddSleepActivity", "เกิดข้อผิดพลาดในการบันทึกข้อมูลการนอนลงใน Web Service: " + err);
                                            // ยังคงแสดงข้อความว่าบันทึกสำเร็จ เพราะอย่างน้อยก็บันทึกลงใน Firebase แล้ว
                                            showSuccessAlert();
                                        }
                                    });
                                } catch (JSONException e) {
                                    Log.e("AddSleepActivity", "เกิดข้อผิดพลาดในการสร้าง JSON: " + e.getMessage());
                                    showSuccessAlert();
                                }

                                // ล้างข้อมูลในฟอร์ม
                                dateSleep.setText("");
                                timeBed.setText("");
                                timeWake.setText("");
                                tvCalculatedDuration.setText(formatTime(TIB));
                                tvCalculatedSleepDebt.setText(formatTime(sleepDebt));
                            }

                            @Override
                            public void onUserCheckError(String error) {
                                Log.e("AddSleepActivity", error);
                                // ในกรณีที่เกิดข้อผิดพลาดในการตรวจสอบผู้ใช้ ให้แสดงข้อความว่าบันทึกสำเร็จ (เฉพาะใน Firebase)
                                showSuccessAlert();

                                // ล้างข้อมูลในฟอร์ม
                                dateSleep.setText("");
                                timeBed.setText("");
                                timeWake.setText("");
                                tvCalculatedDuration.setText(formatTime(TIB));
                                tvCalculatedSleepDebt.setText(formatTime(sleepDebt));
                            }
                        });
                    }
                } else {
                    Toast.makeText(AddSleepActivity.this, "ไม่พบข้อมูลการนอน", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AddSleepActivity.this, "เกิดข้อผิดพลาดในการดึงข้อมูล", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String formatTime(long totalMinutes) {
        if (totalMinutes < 0) {
            return "ไม่มี";
        }

        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;

        if (hours == 0 && minutes == 0) {
            return "ไม่มี";
        } else if (hours == 0) {
            return minutes + " นาที";
        } else if (minutes == 0) {
            return hours + " ชม";
        } else {
            return hours + " ชม " + minutes + " นาที";
        }
    }

    public void onDatePickerClick(View view) {
        Calendar currdate = Calendar.getInstance();
        int year = currdate.get(Calendar.YEAR);
        int month = currdate.get(Calendar.MONTH);
        int day = currdate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(AddSleepActivity.this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                Calendar selectedDate = Calendar.getInstance();
                selectedDate.set(year, month, dayOfMonth);

                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                String formattedDate = dateFormat.format(selectedDate.getTime());
                dateSleep.setText(formattedDate);
            }
        }, year, month, day);

        datePickerDialog.getDatePicker().setMaxDate(currdate.getTimeInMillis());
        datePickerDialog.show();
    }

    public void onBedTimePickerClick(View view) {
        Calendar currTime = Calendar.getInstance();
        int hour = currTime.get(Calendar.HOUR_OF_DAY);
        int minute = currTime.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                AddSleepActivity.this,
                android.R.style.Theme_Holo_Light_Dialog_NoActionBar,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        Calendar selectedTime = Calendar.getInstance();
                        selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        selectedTime.set(Calendar.MINUTE, minute);

                        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                        String formattedTime = timeFormat.format(selectedTime.getTime());
                        timeBed.setText(formattedTime);
                    }
                }, hour, minute, true);

        timePickerDialog.show();
    }

    public void onWakeUpTimePickerClick(View view) {
        Calendar currTime = Calendar.getInstance();
        int hour = currTime.get(Calendar.HOUR_OF_DAY);
        int minute = currTime.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                AddSleepActivity.this,
                android.R.style.Theme_Holo_Light_Dialog_NoActionBar,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        Calendar selectedTime = Calendar.getInstance();
                        selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        selectedTime.set(Calendar.MINUTE, minute);

                        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                        String formattedTime = timeFormat.format(selectedTime.getTime());
                        timeWake.setText(formattedTime);
                    }
                }, hour, minute, true);

        timePickerDialog.show();
    }

    private String formatDateToThai(String date) {
        try {
            SimpleDateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date originalDate = originalFormat.parse(date);
            SimpleDateFormat thaiFormat = new SimpleDateFormat("EEEEที่ d MMMM yyyy", new Locale("th", "TH"));
            return thaiFormat.format(originalDate);
        } catch (ParseException e) {
            e.printStackTrace();
            return date;
        }
    }

    public void showSuccessAlert() {
        AlertDialog.Builder builder = new AlertDialog.Builder(AddSleepActivity.this);
        builder.setTitle("สำเร็จ");
        builder.setMessage("บันทึกข้อมูลสำเร็จ");
        builder.setPositiveButton("ตกลง", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        builder.show();
    }
}