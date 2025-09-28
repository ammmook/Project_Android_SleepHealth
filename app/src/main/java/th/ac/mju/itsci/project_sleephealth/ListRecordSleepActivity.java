package th.ac.mju.itsci.project_sleephealth;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import th.ac.mju.itsci.project_sleephealth.manager.GlobalClass;
import th.ac.mju.itsci.project_sleephealth.manager.WSManager;
import th.ac.mju.itsci.project_sleephealth.model.SleepModel;
import th.ac.mju.itsci.project_sleephealth.task.WSTask;

public class ListRecordSleepActivity extends AppCompatActivity {
    private LinearLayout linearLayoutSleepRecords;
    private TextView tvNoDataMessage;
    String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list_record_sleep);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        BottomNavigationView navView = findViewById(R.id.bottomNavigationView);
        navView.setSelectedItemId(R.id.history);
        navView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.home) {
                    startActivity(new Intent(ListRecordSleepActivity.this, MainActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.history) {
                    return true;
                } else if (item.getItemId() == R.id.sleepRank) {
                    startActivity(new Intent(ListRecordSleepActivity.this, SleepRankActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.profile) {
                    startActivity(new Intent(ListRecordSleepActivity.this, EditProfileActivity.class));
                    return true;
                }
                return false;
            }
        });

        GlobalClass globalClass = (GlobalClass) getApplicationContext();
        username = globalClass.getUsername();

        linearLayoutSleepRecords = findViewById(R.id.linearLayoutSleepRecords);
        tvNoDataMessage = findViewById(R.id.tvNoDataMessage);

        displaySleepData();
    }

    private void displaySleepData() {
        DatabaseReference dr = FirebaseDatabase
                .getInstance("https://it411-project-19558-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users")
                .child(username);

        dr.child("sleepData").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<SleepModel> sleepDataList = new ArrayList<>();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    String date = ds.child("date").getValue(String.class);
                    String bedTime = ds.child("bedTime").getValue(String.class);
                    String wakeUpTime = ds.child("wakeUpTime").getValue(String.class);
                    Long sleepDuration = ds.child("sleepDuration").getValue(Long.class);
                    Long sleepQuality = ds.child("sleepQuality").getValue(Long.class);
                    Long sleepDebt = ds.child("sleepDebt").getValue(Long.class);
                    Long lightSleep = ds.child("lightSleep").getValue(Long.class);
                    Long deepSleep = ds.child("deepSleep").getValue(Long.class);
                    Long REMSleep = ds.child("remSleep").getValue(Long.class);

                    SleepModel sleepRecord = new SleepModel(date, bedTime, wakeUpTime,
                            sleepDuration.intValue(), sleepQuality.intValue(),
                            sleepDebt.intValue(), deepSleep.intValue(),
                            lightSleep.intValue(), REMSleep.intValue());
                    sleepDataList.add(sleepRecord);
                }

                if (sleepDataList.isEmpty()) {
                    tvNoDataMessage.setVisibility(View.VISIBLE);
                } else {
                    tvNoDataMessage.setVisibility(View.GONE);
                    Collections.sort(sleepDataList, (sleep1, sleep2) -> {
                        try {
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                            Date date1 = dateFormat.parse(sleep1.getDate());
                            Date date2 = dateFormat.parse(sleep2.getDate());
                            return date2.compareTo(date1);
                        } catch (ParseException e) {
                            e.printStackTrace();
                            return 0;
                        }
                    });

                    for (SleepModel sleepRecord : sleepDataList) {
                        View sleepRecordView = LayoutInflater.from(ListRecordSleepActivity.this).inflate(R.layout.item_sleep_record, linearLayoutSleepRecords, false);
                        TextView tvSleepDate = sleepRecordView.findViewById(R.id.tvSleepDate);
                        TextView tvSleepTime = sleepRecordView.findViewById(R.id.tvSleepTime);
                        TextView tvSleepDuration = sleepRecordView.findViewById(R.id.tvSleepDuration);
                        TextView tvSleepQuality = sleepRecordView.findViewById(R.id.tvSleepQuality);
                        TextView tvSleepDebt = sleepRecordView.findViewById(R.id.tvSleepDebt);
                        TextView tvLightSleep = sleepRecordView.findViewById(R.id.list_tvLightSleep);
                        TextView tvDeepSleep = sleepRecordView.findViewById(R.id.list_tvDeepSleep);
                        TextView tvREMSleep = sleepRecordView.findViewById(R.id.list_tvREMSleep);

                        tvSleepDate.setText(formatDateToThai(sleepRecord.getDate()));
                        tvSleepTime.setText(sleepRecord.getBedTime() + " - " + sleepRecord.getWakeUpTime() + " น.");
                        tvSleepDuration.setText(formatTime(sleepRecord.getSleepDuration()));
                        tvSleepQuality.setText(sleepRecord.getSleepQuality() + "%");
                        tvSleepDebt.setText(formatTime(sleepRecord.getSleepDebt()));
                        tvLightSleep.setText(formatTime(sleepRecord.getLightSleep()));
                        tvDeepSleep.setText(formatTime(sleepRecord.getDeepSleep()));
                        tvREMSleep.setText(formatTime(sleepRecord.getRemSleep()));

                        if (sleepRecord.getSleepQuality() >= 90) {
                            tvSleepQuality.setTextColor(getResources().getColor(R.color.good_sleep));
                        } else if (sleepRecord.getSleepQuality() >= 85) {
                            tvSleepQuality.setTextColor(getResources().getColor(R.color.average_sleep));
                        } else {
                            tvSleepQuality.setTextColor(getResources().getColor(R.color.poor_sleep));
                        }

                        MaterialButton btnDeleteSleep = sleepRecordView.findViewById(R.id.btnDeleteSleep);
                        btnDeleteSleep.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                confirmDeleteSleepRecord(sleepRecord.getDate());
                            }
                        });

                        linearLayoutSleepRecords.addView(sleepRecordView);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ListRecordSleepActivity.this, "Error fetching data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDeleteSleepRecord(String date) {
        new AlertDialog.Builder(ListRecordSleepActivity.this)
                .setTitle("ยืนยันการลบ")
                .setMessage("คุณกำลังจะลบการนอน " + formatDateToThai(date) + " ?")
                .setPositiveButton("ตกลง", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        // ตรวจสอบว่าผู้ใช้มีอยู่ใน Web Service หรือไม่
                        WSManager wsManager = WSManager.getWsManager(ListRecordSleepActivity.this);
                        wsManager.checkUserExists(username, new WSManager.WSManagerListener() {
                            @Override
                            public void onComplete(Object response) {
                                try {
                                    JSONObject jsonResponse = (JSONObject) response;
                                    // ถ้าผู้ใช้มีอยู่ใน Web Service
                                    if (jsonResponse.getInt("code") == 200 && jsonResponse.has("result")) {
                                        // ลบข้อมูลจาก Web Service ก่อน
                                        deleteFromWebService(date);
                                    } else {
                                        // ถ้าไม่มีผู้ใช้ใน Web Service ให้ลบเฉพาะใน Firebase
                                        deleteFromFirebase(date);
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                    Log.e("ListRecordSleepActivity", "JSONException: " + e.getMessage());
                                }
                            }

                            @Override
                            public void onError(String err) {
                                // หากมีปัญหาในการเชื่อมต่อกับ Web Service ให้ลบเฉพาะใน Firebase
                                Log.e("ListRecordSleepActivity", "onError: " + err);
                                deleteFromFirebase(date);
                            }
                        });
                    }
                })
                .setNegativeButton("ยกเลิก", null)
                .show();
    }

    // ฟังก์ชันสำหรับลบข้อมูลจาก Web Service
    private void deleteFromWebService(String date) {
        WSManager wsManager = WSManager.getWsManager(ListRecordSleepActivity.this);

        // ใช้เมธอด deleteSleepData ที่มีอยู่แล้วซึ่งตั้งค่า METHOD เป็น DELETE อย่างถูกต้อง
        wsManager.deleteSleepData(username, date, new WSManager.WSManagerListener() {
            @Override
            public void onComplete(Object response) {
                JSONObject jsonResponse = (JSONObject) response;
                try {
                    if (jsonResponse.getInt("code") == 200) {
                        // ลบข้อมูลจาก Firebase หลังจากลบจาก Web Service สำเร็จ
                        deleteFromFirebase(date);
                    } else {
                        Toast.makeText(ListRecordSleepActivity.this,
                                "ไม่สามารถลบข้อมูลจาก Web Service: " +
                                        jsonResponse.optString("message", "Unknown error"),
                                Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    Log.e("ListRecordSleepActivity", "JSONException: " + e.getMessage());
                }
            }

            @Override
            public void onError(String err) {
                Log.e("ListRecordSleepActivity", "onError: " + err);

                // อาจจะต้องการลบจาก Firebase แม้จะมีปัญหากับ Web Service หรือไม่
                // ขึ้นอยู่กับ logic ของแอพว่าต้องการให้ข้อมูลสอดคล้องกันเสมอหรือไม่
                // deleteFromFirebase(date);
            }
        });
    }

    // ฟังก์ชันสำหรับลบข้อมูลจาก Firebase
    private void deleteFromFirebase(String date) {
        DatabaseReference dr = FirebaseDatabase
                .getInstance("https://it411-project-19558-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users")
                .child(username)
                .child("sleepData")
                .child(date);

        dr.removeValue().addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Toast.makeText(ListRecordSleepActivity.this, "ลบข้อมูลการนอนสำเร็จ", Toast.LENGTH_SHORT).show();
                linearLayoutSleepRecords.removeAllViews();
                displaySleepData();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.e("ListRecordSleepActivity", "onFailure: " + e.getMessage());
            }
        });
    }

    private String formatTime(int totalMinutes) {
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
}