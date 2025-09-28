package th.ac.mju.itsci.project_sleephealth;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import th.ac.mju.itsci.project_sleephealth.manager.GlobalClass;

public class LoginActivity extends AppCompatActivity {
    TextInputEditText ed_username, ed_pwd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        ed_username = findViewById(R.id.login_username);
        ed_pwd = findViewById(R.id.login_pwd);
    }

    public void onLoginClick(View view) {
        String username = ed_username.getText().toString().trim();
        String pwd = ed_pwd.getText().toString().trim();

        if (username.isEmpty() || pwd.isEmpty()) {
            Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show();
            return;
        }

        if (username.length() > 20) {
            Toast.makeText(this, "ชื่อผู้ใช้ต้องไม่เกิน 20 ตัวอักษร", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pwd.length() < 4 || pwd.length() > 20) {
            Toast.makeText(this, "รหัสผ่านต้องมีความยาว 4-20 ตัวอักษร", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference dr = FirebaseDatabase
                .getInstance("https://it411-project-19558-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users").child(username);

        dr.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String db_pwd = snapshot.child("password").getValue(String.class);
                    if (db_pwd != null && db_pwd.equals(pwd)) {
                        GlobalClass globalClass = (GlobalClass) getApplicationContext();
                        globalClass.setUsername(username);
                        showSuccessAlert();
                    } else {
                        Toast.makeText(LoginActivity.this, "รหัสผ่านไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "ไม่พบชื่อผู้ใช้", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    public void showSuccessAlert() {
        AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
        builder.setTitle("สำเร็จ");
        builder.setMessage("เข้าสู่ระบบสำเร็จ");
        builder.setPositiveButton("ตกลง", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
        builder.show();
    }

    public void onGoRegisterClick(View view) {
        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
        startActivity(intent);
    }
}