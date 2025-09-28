package th.ac.mju.itsci.project_sleephealth;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import th.ac.mju.itsci.project_sleephealth.manager.GlobalClass;

public class MainActivity extends AppCompatActivity {
    TextView tvSleepQuality, tvSleepTime, tvSleepDuration, tvSleepDate, tvLightSleep, tvDeepSleep, tvREMSleep, tvSleepDebtHours, tvWeeklyAverageHours;
    String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        BottomNavigationView navView = findViewById(R.id.bottomNavigationView);
        navView.setSelectedItemId(R.id.home);
        navView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.home) {
                    return true;
                } else if (item.getItemId() == R.id.history) {
                    startActivity(new Intent(MainActivity.this, ListRecordSleepActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.sleepRank) {
                    startActivity(new Intent(MainActivity.this, SleepRankActivity.class));
                    return true;
                } else if (item.getItemId() == R.id.profile) {
                    startActivity(new Intent(MainActivity.this, EditProfileActivity.class));
                    return true;
                }
                return false;
            }
        });

        tvSleepQuality = findViewById(R.id.tvSleepQuality);
        tvSleepTime = findViewById(R.id.tvSleepTime);
        tvSleepDuration = findViewById(R.id.tvSleepDuration);
        tvSleepDate = findViewById(R.id.tvSleepDate);
        tvLightSleep = findViewById(R.id.tvLightSleep);
        tvDeepSleep = findViewById(R.id.tvDeepSleep);
        tvREMSleep = findViewById(R.id.tvREMSleep);
        tvSleepDebtHours = findViewById(R.id.tvSleepDebtHours);
        tvWeeklyAverageHours = findViewById(R.id.tvWeeklyAverageHours);

        GlobalClass globalClass = (GlobalClass) getApplicationContext();
        username = globalClass.getUsername();

        showSleepData();
    }

    public void showSleepData() {
        DatabaseReference dr = FirebaseDatabase
                .getInstance("https://it411-project-19558-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users")
                .child(username);

        dr.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    DataSnapshot sleepDataSnapshot = snapshot.child("sleepData");
                    String latestDate = getLatestDate(sleepDataSnapshot);
                    if (latestDate != null) {
                        long totalSleepDebt = calculateTotalSleepDebt(sleepDataSnapshot, latestDate);
                        long[] sleepStats = calculateWeeklySleepStatistics(sleepDataSnapshot, latestDate);
                        long totalSleepMinutes = sleepStats[0];
                        int daysWithData = (int) sleepStats[1];

                        DataSnapshot ds = sleepDataSnapshot.child(latestDate);
                        displaySleepData(ds, totalSleepDebt, totalSleepMinutes, daysWithData);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "เกิดข้อผิดพลาดในการดึงข้อมูล", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getLatestDate(DataSnapshot sleepDataSnapshot) {
        String latestDate = null;
        for (DataSnapshot dateSnapshot : sleepDataSnapshot.getChildren()) {
            String currentDate = dateSnapshot.getKey();
            if (latestDate == null || currentDate.compareTo(latestDate) > 0) {
                latestDate = currentDate; // กำหนดวันที่ล่าสุด
            }
        }
        return latestDate;
    }

    private long calculateTotalSleepDebt(DataSnapshot sleepDataSnapshot, String latestDate) {
        long totalSleepDebt = 0;
        int dayIndex = 0;
        String[] dateArray = new String[7];

        for (int i = 0; i < 7 && latestDate != null; i++) {
            dateArray[dayIndex] = latestDate;
            DataSnapshot ds = sleepDataSnapshot.child(latestDate);
            Long sleepDebt = ds.child("sleepDebt").getValue(Long.class);

            if (sleepDebt != null) {
                totalSleepDebt += sleepDebt;
            }

            latestDate = getPreviousDate(latestDate);
            dayIndex++;
        }
        return totalSleepDebt;
    }

    private long[] calculateWeeklySleepStatistics(DataSnapshot sleepDataSnapshot, String latestDate) {
        long totalSleepMinutes = 0;
        int daysWithData = 0;
        String currentDate = latestDate;

        // วนลูปย้อนหลัง 7 วันจากวันล่าสุด
        for (int i = 0; i < 7 && currentDate != null; i++) {
            DataSnapshot ds = sleepDataSnapshot.child(currentDate);
            Long sleepDuration = ds.child("sleepDuration").getValue(Long.class);

            if (sleepDuration != null) {
                totalSleepMinutes += sleepDuration;
                daysWithData++;
            }

            currentDate = getPreviousDate(currentDate);
        }

        return new long[] {totalSleepMinutes, daysWithData};
    }

    private void displaySleepData(DataSnapshot ds, long totalSleepDebt, long totalSleepMinutes, int daysWithData) {
        String bedTime = ds.child("bedTime").getValue(String.class);
        String wakeUpTime = ds.child("wakeUpTime").getValue(String.class);
        Long sleepDuration = ds.child("sleepDuration").getValue(Long.class);
        Long sleepQuality = ds.child("sleepQuality").getValue(Long.class);
        Long lightSleep = ds.child("lightSleep").getValue(Long.class);
        Long deepSleep = ds.child("deepSleep").getValue(Long.class);
        Long remSleep = ds.child("remSleep").getValue(Long.class);
        String date = ds.child("date").getValue(String.class);

        tvSleepTime.setText(bedTime + " - " + wakeUpTime + " น.");
        tvSleepDuration.setText("รวม: " + formatTime(sleepDuration));
        tvSleepDate.setText(formatDateToThai(date));
        tvLightSleep.setText(formatTime(lightSleep));
        tvDeepSleep.setText(formatTime(deepSleep));
        tvREMSleep.setText(formatTime(remSleep));
        tvSleepQuality.setText(sleepQuality + "%");

        if (sleepQuality >= 90) {
            tvSleepQuality.setTextColor(getResources().getColor(R.color.good_sleep)); // Green color
        } else if (sleepQuality >= 85) {
            tvSleepQuality.setTextColor(getResources().getColor(R.color.average_sleep)); // Yellow color
        } else {
            tvSleepQuality.setTextColor(getResources().getColor(R.color.poor_sleep)); // Red color
        }

        tvSleepDebtHours.setText(formatTime(totalSleepDebt));

        if (daysWithData > 0) {
            long averageSleepMinutes = totalSleepMinutes / daysWithData;
            tvWeeklyAverageHours.setText(formatTime(averageSleepMinutes));
        }
    }

    private String getPreviousDate(String currentDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdf.parse(currentDate);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            calendar.add(Calendar.DAY_OF_YEAR, -1); // ลดวันลง 1 วัน
            return sdf.format(calendar.getTime());
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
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

    public void onAddSleepClick(View view) {
        Intent intent = new Intent(MainActivity.this, AddSleepActivity.class);
        startActivity(intent);
    }
}