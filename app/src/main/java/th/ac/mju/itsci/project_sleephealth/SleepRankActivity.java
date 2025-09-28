package th.ac.mju.itsci.project_sleephealth;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Locale;

import th.ac.mju.itsci.project_sleephealth.manager.GlobalClass;
import th.ac.mju.itsci.project_sleephealth.manager.WSManager;
import th.ac.mju.itsci.project_sleephealth.model.SleepModel;

public class SleepRankActivity extends AppCompatActivity implements CallBackService {
    private Button btnJoinRanking;
    private ImageButton btnDatePicker;
    private String username;
    private RecyclerView recyclerView;
    private TextView noDataText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sleep_rank);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        GlobalClass globalClass = (GlobalClass) getApplicationContext();
        username = globalClass.getUsername();

        // ค้นหา view ที่จำเป็น
        recyclerView = findViewById(R.id.rvRankings);
        noDataText = findViewById(R.id.tvNoData);
        btnJoinRanking = findViewById(R.id.btnJoinRanking);
        btnDatePicker = findViewById(R.id.btnDatePicker);

        // ตั้งค่า Bottom Navigation
        setupBottomNavigation();

        // ตั้งค่าวันที่และการแสดงผล
        setupDateSelection();

        // ตรวจสอบว่ามีข้อมูลการนอนของผู้ใช้ปัจจุบันในระบบหรือไม่
        checkUserSleepData(username);
    }

    private void setupBottomNavigation() {
        BottomNavigationView navView = findViewById(R.id.bottomNavigationView);
        navView.setSelectedItemId(R.id.sleepRank);
        navView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.home) {
                    startActivity(new Intent(SleepRankActivity.this, MainActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.history) {
                    startActivity(new Intent(SleepRankActivity.this, ListRecordSleepActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.sleepRank) {
                    return true;
                } else if (item.getItemId() == R.id.profile) {
                    startActivity(new Intent(SleepRankActivity.this, EditProfileActivity.class));
                    return true;
                }
                return false;
            }
        });
    }

    private void setupDateSelection() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentDate = sdf.format(calendar.getTime());

        TextView tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvSelectedDate.setText(currentDate);

        // ตั้งค่า date picker
        btnDatePicker.setOnClickListener(view -> {
            Calendar currdate = Calendar.getInstance();
            int year = currdate.get(Calendar.YEAR);
            int month = currdate.get(Calendar.MONTH);
            int day = currdate.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(SleepRankActivity.this, new DatePickerDialog.OnDateSetListener() {
                @Override
                public void onDateSet(DatePicker view, int selectedYear, int selectedMonth, int selectedDayOfMonth) {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(selectedYear, selectedMonth, selectedDayOfMonth);

                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    String formattedDate = dateFormat.format(selectedDate.getTime());
                    TextView tvSelectedDate = findViewById(R.id.tvSelectedDate);
                    tvSelectedDate.setText(formattedDate);
                    fetchSleepDataByDate(formattedDate);
                }
            }, year, month, day);
            datePickerDialog.getDatePicker().setMaxDate(currdate.getTimeInMillis());
            datePickerDialog.show();
        });

        // ดึงข้อมูลการนอนตามวันที่ปัจจุบัน
        fetchSleepDataByDate(currentDate);
    }

    private void checkUserSleepData(String username) {
        WSManager wsManager = WSManager.getWsManager(SleepRankActivity.this);
        wsManager.listSleepData(username, new WSManager.WSManagerListener() {
            @Override
            public void onComplete(Object response) {
                SleepModel[] sleepData = (SleepModel[]) response;

                // ถ้ามีข้อมูลการนอนของผู้ใช้, ซ่อนปุ่ม Join Ranking
                if (sleepData != null && sleepData.length > 0) {
                    btnJoinRanking.setVisibility(View.GONE);
                    findViewById(R.id.cardJoinRanking).setVisibility(View.GONE);
                    findViewById(R.id.layoutRankingData).setVisibility(View.VISIBLE);
                } else {
                    // ถ้าไม่มีข้อมูลการนอนของผู้ใช้, แสดงปุ่ม Join Ranking
                    btnJoinRanking.setVisibility(View.VISIBLE);
                    findViewById(R.id.cardJoinRanking).setVisibility(View.VISIBLE);
                    findViewById(R.id.layoutRankingData).setVisibility(View.VISIBLE); // ยังแสดง layout แต่อาจจะไม่มีข้อมูล
                }
                findViewById(R.id.loadingScreen).setVisibility(View.GONE); // ซ่อนหน้าจอการโหลด
            }

            @Override
            public void onError(String err) {
                findViewById(R.id.loadingScreen).setVisibility(View.GONE); // ซ่อนหน้าจอการโหลด
                Log.e("SleepRankActivity", "onError: " + err);
            }
        });

        // ตั้งค่า event listener สำหรับปุ่ม Join Ranking
        btnJoinRanking.setOnClickListener(view -> joinRanking());
    }

    private void joinRanking() {
        btnJoinRanking.setVisibility(View.GONE);
        findViewById(R.id.loadingScreen).setVisibility(View.VISIBLE); // แสดงหน้าจอการโหลด
        fetchSleepDataAndSave(username); // บันทึกข้อมูลการนอนที่บันทึกได้
    }
    private void sortSleepDataByDuration(SleepModel[] sleepData) {
        for (SleepModel sleep : sleepData) {
            // คำนวณ sleepDuration ที่ถูกต้องก่อนการจัดเรียง
            long durationMinutes = sleep.getSleepDuration();
            if (durationMinutes <= 0) {
                try {
                    String bedTime = sleep.getBedTime();
                    String wakeUpTime = sleep.getWakeUpTime();

                    // แปลงเป็นนาที
                    int bedMinutes = convertTimeToMinutes(bedTime);
                    int wakeupMinutes = convertTimeToMinutes(wakeUpTime);

                    // คำนวณความแตกต่าง โดยคำนึงถึงกรณีข้ามวัน
                    if (wakeupMinutes < bedMinutes) {
                        durationMinutes = (24 * 60 - bedMinutes) + wakeupMinutes;
                    } else {
                        durationMinutes = wakeupMinutes - bedMinutes;
                    }

                    // กำหนดค่าที่คำนวณได้กลับไปที่ model
                    sleep.setSleepDuration((int) durationMinutes);

                    // Log ค่าที่คำนวณได้
                    Log.d("SleepRank", "Recalculated duration for " + sleep.getUsername() + ": " + durationMinutes);
                } catch (Exception e) {
                    Log.e("SleepRank", "Error calculating sleep duration", e);
                }
            }
        }

        // จัดเรียงข้อมูลตาม sleepDuration จากมากไปน้อย
        Arrays.sort(sleepData, new Comparator<SleepModel>() {
            @Override
            public int compare(SleepModel s1, SleepModel s2) {
                // เรียงจากมากไปน้อย (มากที่สุดอยู่อันดับที่ 1)
                return Long.compare(s2.getSleepDuration(), s1.getSleepDuration());
            }
        });

        // ลอง log ข้อมูลหลังจากการจัดเรียงเพื่อตรวจสอบ
        for (int i = 0; i < sleepData.length; i++) {
            Log.d("SleepRank", "Sorted position " + i + ": " + sleepData[i].getUsername() +
                    ", Duration: " + sleepData[i].getSleepDuration());
        }
    }

    // เพิ่มเมธอดสำหรับแปลงเวลารูปแบบ "HH:mm" เป็นนาที (คัดลอกมาจาก RankingAdapter)
    private int convertTimeToMinutes(String time) {
        if (time == null || time.isEmpty() || !time.contains(":")) {
            return 0;
        }

        String[] parts = time.split(":");
        try {
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            return hours * 60 + minutes;
        } catch (NumberFormatException e) {
            Log.e("SleepRank", "Error parsing time: " + time, e);
            return 0;
        }
    }

    private void fetchSleepDataByDate(String date) {
        findViewById(R.id.loadingScreen).setVisibility(View.VISIBLE); // แสดงหน้าจอการโหลด

        WSManager wsManager = WSManager.getWsManager(SleepRankActivity.this);
        wsManager.listSleepByDate(date, new WSManager.WSManagerListener() {
            @Override
            public void onComplete(Object response) {
                SleepModel[] sleepData = (SleepModel[]) response;

                if (sleepData != null && sleepData.length > 0) {
                    recyclerView.setVisibility(View.VISIBLE);
                    noDataText.setVisibility(View.GONE);

                    // จัดเรียงข้อมูลตาม sleepDuration จากมากไปน้อย
                    sortSleepDataByDuration(sleepData);

                    // Set a layout manager
                    recyclerView.setLayoutManager(new LinearLayoutManager(SleepRankActivity.this));

                    // สร้าง adapter และตั้งค่า
                    RankingAdapter adapter = new RankingAdapter(sleepData);
                    recyclerView.setAdapter(adapter);
                } else {
                    // ไม่มีข้อมูลการนอนในวันที่เลือก
                    recyclerView.setVisibility(View.GONE);
                    noDataText.setText("ไม่มีข้อมูลการนอนในวันที่เลือก");
                    noDataText.setVisibility(View.VISIBLE);
                }

                findViewById(R.id.loadingScreen).setVisibility(View.GONE); // ซ่อนหน้าจอการโหลด
            }

            @Override
            public void onError(String err) {
                recyclerView.setVisibility(View.GONE);
                noDataText.setText("ไม่มีข้อมูลการนอนในวันที่เลือก");
                noDataText.setVisibility(View.VISIBLE);
                findViewById(R.id.loadingScreen).setVisibility(View.GONE);
            }
        });
    }

    private void fetchSleepDataAndSave(String username) {
        DatabaseReference ref = FirebaseDatabase
                .getInstance("https://it411-project-19558-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users")
                .child(username)
                .child("sleepData");
        ref.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DataSnapshot snapshot = task.getResult();
                if (snapshot.exists()) {
                    saveSleepDataToWebService(snapshot);
                } else {
                    Toast.makeText(SleepRankActivity.this, "ไม่มีข้อมูลการนอนในระบบ", Toast.LENGTH_SHORT).show();
                    findViewById(R.id.loadingScreen).setVisibility(View.GONE); // ซ่อนหน้าจอการโหลด
                    btnJoinRanking.setVisibility(View.VISIBLE); // แสดงปุ่มอีกครั้งเพื่อให้ลองใหม่
                }
            } else {
                Toast.makeText(SleepRankActivity.this, "ไม่สามารถดึงข้อมูลได้จาก Firebase", Toast.LENGTH_SHORT).show();
                findViewById(R.id.loadingScreen).setVisibility(View.GONE); // ซ่อนหน้าจอการโหลด
                btnJoinRanking.setVisibility(View.VISIBLE); // แสดงปุ่มอีกครั้งเพื่อให้ลองใหม่
            }
        });
    }

    private void saveSleepDataToWebService(DataSnapshot snapshot) {
        JSONObject userJson = new JSONObject();
        try {
            userJson.put("username", username);  // ใช้ชื่อผู้ใช้จาก Firebase
            JSONArray sleepsArray = new JSONArray();

            for (DataSnapshot sleepSnapshot : snapshot.getChildren()) {
                String date = sleepSnapshot.child("date").getValue(String.class);
                String bedTime = sleepSnapshot.child("bedTime").getValue(String.class);
                String wakeUpTime = sleepSnapshot.child("wakeUpTime").getValue(String.class);
                Long sleepDuration = sleepSnapshot.child("sleepDuration").getValue(Long.class);
                Long sleepQuality = sleepSnapshot.child("sleepQuality").getValue(Long.class);
                Long sleepDebt = sleepSnapshot.child("sleepDebt").getValue(Long.class);

                if (date != null && bedTime != null && wakeUpTime != null) {
                    JSONObject sleepJson = new JSONObject();
                    sleepJson.put("sleep_date", date);
                    sleepJson.put("sleep_bed", bedTime);
                    sleepJson.put("sleep_wakeup", wakeUpTime);
                    sleepJson.put("sleep_duration", sleepDuration);
                    sleepJson.put("sleep_quality", sleepQuality);
                    sleepJson.put("sleep_debt", sleepDebt);

                    sleepsArray.put(sleepJson);
                }
            }

            if (sleepsArray.length() > 0) {
                userJson.put("sleeps", sleepsArray);
                sendSleepDataToWebService(userJson.toString());
            } else {
                Toast.makeText(SleepRankActivity.this, "ไม่มีข้อมูลการนอนที่จะบันทึก", Toast.LENGTH_SHORT).show();
                findViewById(R.id.loadingScreen).setVisibility(View.GONE); // ซ่อนหน้าจอการโหลด
                btnJoinRanking.setVisibility(View.VISIBLE); // แสดงปุ่มอีกครั้งเพื่อให้ลองใหม่
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(SleepRankActivity.this, "เกิดข้อผิดพลาดในการจัดเตรียมข้อมูล", Toast.LENGTH_SHORT).show();
            findViewById(R.id.loadingScreen).setVisibility(View.GONE); // ซ่อนหน้าจอการโหลด
            btnJoinRanking.setVisibility(View.VISIBLE); // แสดงปุ่มอีกครั้งเพื่อให้ลองใหม่
        }
    }

    private void sendSleepDataToWebService(String sleepDataJson) {
        WSManager wsManager = WSManager.getWsManager(SleepRankActivity.this);
        wsManager.saveSleepData(sleepDataJson, new WSManager.WSManagerListener() {
            @Override
            public void onComplete(Object response) {
                Toast.makeText(SleepRankActivity.this, "บันทึกข้อมูลการนอนสำเร็จ", Toast.LENGTH_SHORT).show();
                findViewById(R.id.loadingScreen).setVisibility(View.GONE); // ซ่อนหน้าจอการโหลด

                // เรียกฟังก์ชันตรวจสอบข้อมูลการนอนอีกครั้งหลังจากบันทึกสำเร็จ
                checkUserSleepData(username);

                // ดึงข้อมูลการนอนของวันที่เลือกล่าสุดมาแสดงอีกครั้ง
                TextView tvSelectedDate = findViewById(R.id.tvSelectedDate);
                fetchSleepDataByDate(tvSelectedDate.getText().toString());
            }

            @Override
            public void onError(String err) {
                Toast.makeText(SleepRankActivity.this, "เกิดข้อผิดพลาดในการบันทึกข้อมูล: " + err, Toast.LENGTH_SHORT).show();
                findViewById(R.id.loadingScreen).setVisibility(View.GONE); // ซ่อนหน้าจอการโหลด
                btnJoinRanking.setVisibility(View.VISIBLE); // แสดงปุ่มอีกครั้งเพื่อให้ลองใหม่
            }
        });
    }

    @Override
    public void onPreCallService() {}

    @Override
    public void onCallService() {}

    @Override
    public void onRequestCompleteListener(ArrayList<SleepModel> userModelArrayList) {}

    @Override
    public void onRequestFailed(String result) {}
}