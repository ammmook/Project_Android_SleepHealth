package th.ac.mju.itsci.project_sleephealth;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import th.ac.mju.itsci.project_sleephealth.model.SleepModel;

public class RankingAdapter extends RecyclerView.Adapter<RankingAdapter.ViewHolder> {
    private SleepModel[] sleepData;

    public RankingAdapter(SleepModel[] sleepData) {
        this.sleepData = sleepData;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sleep_rank, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SleepModel sleep = sleepData[position];

        // เพิ่ม logging เพื่อตรวจสอบค่า
        Log.d("SleepRank", "Sleep Data: " + sleep.toString());
        Log.d("SleepRank", "Sleep Duration: " + sleep.getSleepDuration());
        Log.d("SleepRank", "Username: " + sleep.getUsername()); // ตรวจสอบว่ามี username หรือไม่

        // กำหนดค่าต่างๆ ให้กับ ViewHolder
        holder.tvRankNumber.setText(String.valueOf(position + 1));  // Set rank number

        // กำหนดพื้นหลังพิเศษสำหรับอันดับ 1
        if (position == 0) {
            holder.tvRankNumber.setBackgroundResource(R.drawable.ic_rank_no_1);
        } else {
            holder.tvRankNumber.setBackgroundResource(0); // ล้างพื้นหลังสำหรับอันดับอื่น
        }

        // แสดง username ถ้ามี
        if (sleep.getUsername() != null && !sleep.getUsername().isEmpty()) {
            holder.tvUserName.setText(sleep.getUsername());
        } else {
            holder.tvUserName.setText("ผู้ใช้");  // ค่าเริ่มต้นถ้าไม่มี username
        }

        holder.tvSleepTime.setText("เวลา: " + sleep.getBedTime() + " - " + sleep.getWakeUpTime());
        holder.tvSleepDate.setText(formatDateToThai(sleep.getDate()));

        // แปลงเวลานอนจากนาทีเป็นรูปแบบ ชม.นาที
        // เพิ่มการป้องกันกรณี sleepDuration เป็น 0
        long durationMinutes = sleep.getSleepDuration();
        if (durationMinutes <= 0) {
            // คำนวณ sleepDuration จาก bedTime และ wakeUpTime ถ้าเป็นไปได้
            try {
                // ดึงเวลา bedTime และ wakeUpTime มาคำนวณ (ตัวอย่างการคำนวณอย่างง่าย)
                String bedTime = sleep.getBedTime();  // รูปแบบ "HH:mm"
                String wakeUpTime = sleep.getWakeUpTime();  // รูปแบบ "HH:mm"

                // แปลงเป็นนาที
                int bedMinutes = convertTimeToMinutes(bedTime);
                int wakeupMinutes = convertTimeToMinutes(wakeUpTime);

                // คำนวณความแตกต่าง โดยคำนึงถึงกรณีข้ามวัน
                if (wakeupMinutes < bedMinutes) {
                    durationMinutes = (24 * 60 - bedMinutes) + wakeupMinutes;
                } else {
                    durationMinutes = wakeupMinutes - bedMinutes;
                }

                // Log ค่าที่คำนวณได้
                Log.d("SleepRank", "Calculated duration: " + durationMinutes);
            } catch (Exception e) {
                Log.e("SleepRank", "Error calculating sleep duration", e);
                durationMinutes = 0;
            }
        }

        holder.tvSleepScore.setText(formatTime(durationMinutes));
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

    // เพิ่มเมธอดสำหรับแปลงเวลารูปแบบ "HH:mm" เป็นนาที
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
            return hours + " ชม.";  // เพิ่มจุดหลัง ชม
        } else {
            return hours + "." + (minutes < 10 ? "0" + minutes : minutes) + " ชม.";  // แสดงเป็น 8.30 ชม.
        }
    }

    @Override
    public int getItemCount() {
        return sleepData.length;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRankNumber, tvUserName, tvSleepTime, tvSleepDate, tvSleepScore;
        ImageView ivSleepDuration;

        public ViewHolder(View itemView) {
            super(itemView);
            tvRankNumber = itemView.findViewById(R.id.tvRankNumber);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvSleepTime = itemView.findViewById(R.id.tvSleepTime);
            tvSleepDate = itemView.findViewById(R.id.tvSleepDate);
            tvSleepScore = itemView.findViewById(R.id.tvSleepScore);
            ivSleepDuration = itemView.findViewById(R.id.ivSleepDuration);
        }
    }
}