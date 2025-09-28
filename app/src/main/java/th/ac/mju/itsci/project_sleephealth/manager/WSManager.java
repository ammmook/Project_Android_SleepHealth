package th.ac.mju.itsci.project_sleephealth.manager;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import th.ac.mju.itsci.project_sleephealth.R;
import th.ac.mju.itsci.project_sleephealth.model.SleepModel;
import th.ac.mju.itsci.project_sleephealth.task.WSTask;

/** @noinspection ALL*/
public class WSManager {
    private static WSManager wsManager;
    private Context context;

    public interface WSManagerListener {
        void onComplete(Object response);

        void onError(String err);
    }

    public WSManager(Context context) {
        this.context = context;
    }

    public static WSManager getWsManager(Context context) {
        if (wsManager == null)
            wsManager = new WSManager(context);
        return wsManager;
    }

    // เมธอดใหม่เพื่อตรวจสอบว่ามีผู้ใช้ในฐานข้อมูล Web Service หรือไม่
    public void checkUserExists(String username, final WSManagerListener listener) {
        if (username == null || username.isEmpty()) {
            listener.onError("Username ไม่สมบูรณ์");
            return;
        }

        // ใช้ GET เพื่อตรวจสอบผู้ใช้
        WSTask task = new WSTask(this.context, new WSTask.WSTaskListener() {
            @Override
            public void onComplete(String response) {
                try {
                    JSONObject json = new JSONObject(response);
                    listener.onComplete(json);  // ส่งผลลัพธ์กลับไปยัง listener
                } catch (JSONException e) {
                    e.printStackTrace();
                    listener.onError("เกิดข้อผิดพลาดในการแปลง JSON");
                }
            }

            @Override
            public void onError(String err) {
                listener.onError("เกิดข้อผิดพลาดในการตรวจสอบผู้ใช้: " + err);
            }
        }, "GET");  // ระบุว่าใช้ GET

        task.execute(context.getString(R.string.user_sleep_url) + "?username=" + username);  // ส่งคำขอไปยัง Web Service
    }

    // เพิ่มเมธอดสำหรับลบข้อมูลการนอน
    public void deleteSleepData(String username, String date, final WSManagerListener listener) {
        if (username == null || username.isEmpty() || date == null || date.isEmpty()) {
            listener.onError("ข้อมูลสำหรับการลบไม่สมบูรณ์");
            return;
        }

        // ใช้ DELETE เพื่อลบข้อมูลการนอน
        WSTask task = new WSTask(this.context, new WSTask.WSTaskListener() {
            @Override
            public void onComplete(String response) {
                try {
                    JSONObject json = new JSONObject(response);
                    listener.onComplete(json);  // ส่งผลลัพธ์กลับไปยัง listener
                } catch (JSONException e) {
                    e.printStackTrace();
                    listener.onError("เกิดข้อผิดพลาดในการแปลง JSON");
                }
            }

            @Override
            public void onError(String err) {
                listener.onError("เกิดข้อผิดพลาดในการลบข้อมูล: " + err);  // ส่งข้อความผิดพลาด
            }
        }, "GET");

        // สร้าง URL สำหรับลบข้อมูล
        String deleteUrl = context.getString(R.string.delete_sleep_data_url) + "?username=" + username + "&date=" + date;
        task.execute(deleteUrl);  // ส่งคำขอไปยัง Web Service
    }

    // เมธอดบันทึกข้อมูลการนอน
    public void saveSleepData(String sleepDataJson, final WSManagerListener listener) {
        if (sleepDataJson == null || sleepDataJson.isEmpty()) {
            listener.onError("ข้อมูลการนอนไม่สมบูรณ์");
            return;
        }

        // ใช้ POST เพื่อส่งข้อมูลการนอน
        WSTask task = new WSTask(this.context, new WSTask.WSTaskListener() {
            @Override
            public void onComplete(String response) {
                listener.onComplete(response);  // ส่งกลับข้อมูลการนอนที่บันทึกได้
            }

            @Override
            public void onError(String err) {
                listener.onError("เกิดข้อผิดพลาดในการส่งข้อมูล: " + err);  // ส่งข้อความผิดพลาด
            }
        }, "POST");  // ระบุว่าใช้ POST

        Log.d("WSManager", "Data sent: " + sleepDataJson);

        task.execute(context.getString(R.string.save_sleep_data_url), sleepDataJson);  // ส่งคำขอ
    }

    public void listSleepData(String username, final WSManagerListener listener) {
        if (username == null || username.isEmpty()) {
            listener.onError("Username ไม่สมบูรณ์");
            return;
        }

        // ใช้ GET เพื่อดึงข้อมูลการนอนตาม username
        WSTask task = new WSTask(this.context, new WSTask.WSTaskListener() {
            @Override
            public void onComplete(String response) {
                Log.d("search", response);
                JSONArray jarr = null;
                try {
                    // แปลง response เป็น JSONObject
                    JSONObject json = new JSONObject(response);

                    // ตรวจสอบว่าได้รับ response ที่มี field "result" หรือไม่
                    if (json.has("result")) {
                        jarr = json.getJSONArray("result");  // รับข้อมูลการนอนที่อยู่ใน result
                    } else {
                        listener.onError("ไม่พบข้อมูล result");
                        return;
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    listener.onError("เกิดข้อผิดพลาดในการแปลง JSON");
                    return;
                }

                // ใช้ Gson เพื่อแปลงข้อมูล JSON เป็น Array ของ SleepModel
                Gson gson = new Gson();
                SleepModel[] sleepArray = gson.fromJson(jarr.toString(), SleepModel[].class);

                // ส่งข้อมูลกลับไปยัง listener
                listener.onComplete(sleepArray);  // ส่งข้อมูลการนอนที่ได้จาก Web Service
            }

            @Override
            public void onError(String err) {
                listener.onError(err);  // ส่งข้อความผิดพลาด
            }
        }, "GET");  // ระบุว่าใช้ GET

        task.execute(context.getString(R.string.user_sleep_url) + "?username=" + username);  // ส่งคำขอไปยัง Web Service
    }

    public void listSleepByDate(String date, final WSManagerListener listener) {
        if (date == null || date.isEmpty()) {
            listener.onError("date ไม่สมบูรณ์");
            return;
        }
        WSTask task = new WSTask(this.context, new WSTask.WSTaskListener() {
            @Override
            public void onComplete(String response) {
                Log.d("search", response);
                JSONArray jarr = null;
                try {
                    JSONObject json = new JSONObject(response);
                    if (json.has("result")) {
                        jarr = json.getJSONArray("result");
                    } else {
                        listener.onError("ไม่พบข้อมูล result");
                        return;
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    listener.onError("เกิดข้อผิดพลาดในการแปลง JSON");
                    return;
                }
                Gson gson = new Gson();
                SleepModel[] sleepArray = gson.fromJson(jarr.toString(), SleepModel[].class);
                listener.onComplete(sleepArray);  // ส่งข้อมูลกลับมาให้ Activity
            }

            @Override
            public void onError(String err) {
                listener.onError(err);
            }
        }, "GET");

        task.execute(context.getString(R.string.sleeps_by_date_url) + "?date=" + date);  // ส่งคำขอไปยัง Web Service
    }
}