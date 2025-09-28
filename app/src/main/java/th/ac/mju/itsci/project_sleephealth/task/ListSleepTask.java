package th.ac.mju.itsci.project_sleephealth.task;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;

import th.ac.mju.itsci.project_sleephealth.CallBackService;
import th.ac.mju.itsci.project_sleephealth.model.SleepModel;

public class ListSleepTask extends AsyncTask<String, Void, String> {
    private CallBackService callBackService;

    public ListSleepTask(Context context) {
        callBackService = (CallBackService) context;  // รับ context ที่ implement CallBackService
    }

    @Override
    protected String doInBackground(String... urls) {
        if (urls == null || urls.length == 0) {
            return "Invalid URL"; // ตรวจสอบ URL ที่ส่งมาว่าถูกต้องหรือไม่
        }
        try {
            return downloadContent(urls[0]);  // ใช้ URL ที่ได้รับมาในการดาวน์โหลดข้อมูล
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // ฟังก์ชันดาวน์โหลดข้อมูลจาก URL
    private String downloadContent(String myUrl) throws IOException {
        InputStream is = null;
        try {
            URL url = new URL(myUrl);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setReadTimeout(10000); // ตั้งเวลาอ่านข้อมูล
            conn.setConnectTimeout(15000); // ตั้งเวลาเชื่อมต่อ
            conn.setRequestMethod("GET");
            conn.setDoInput(true);
            conn.connect();

            int response = conn.getResponseCode();
            Log.d("call", "The response is : " + response);

            is = conn.getInputStream();
            String result = convertInputStreamToString(is);
            return result;
        } catch (Exception e) {
            Log.e("error exp", e.getMessage());
            return "error";  // คืนค่าผลลัพธ์ในกรณีที่เกิดข้อผิดพลาด
        } finally {
            if (is != null) {
                is.close(); // ปิดการเชื่อมต่อ InputStream
            }
        }
    }

    // ฟังก์ชันแปลง InputStream เป็น String
    private String convertInputStreamToString(InputStream is) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line + "\n");
        }
        br.close();
        return sb.toString();
    }

    // ฟังก์ชันแปลง JSON เป็น ArrayList ของ SleepModel
    public ArrayList<SleepModel> onParserContentToModel(String dataJSon) {
        ArrayList<SleepModel> sleepList = new ArrayList<>();
        try {
            JSONObject jsonObject = new JSONObject(dataJSon);
            JSONArray jsonArray = jsonObject.optJSONArray("result");
            if (jsonArray != null) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    SleepModel sleepModel = new SleepModel();
                    JSONObject json = jsonArray.optJSONObject(i);

                    sleepModel.setDate(json.getString("date"));
                    sleepModel.setBedTime(json.getString("bedTime"));
                    sleepModel.setWakeUpTime(json.getString("wakeUpTime"));
                    sleepModel.setSleepDuration(json.getInt("duration"));
                    sleepModel.setSleepQuality(json.getInt("quality"));
                    sleepModel.setSleepDebt(json.getInt("debt"));
                    sleepModel.setDeepSleep(json.getInt("deepSleep"));
                    sleepModel.setLightSleep(json.getInt("lightSleep"));
                    sleepModel.setRemSleep(json.getInt("remSleep"));

                    sleepList.add(sleepModel);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return sleepList;
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);

        // ตรวจสอบว่า result เป็น JSON Object หรือไม่
        if (result != null && result.startsWith("{")) {
            try {
                // แปลง result เป็น JSONObject
                JSONObject jsonResponse = new JSONObject(result);

                // ตรวจสอบว่า response มี result หรือไม่
                if (jsonResponse.has("result")) {
                    JSONArray jsonArray = jsonResponse.getJSONArray("result");

                    // ใช้ Gson เพื่อแปลง JSON Array เป็น SleepModel array
                    Gson gson = new Gson();
                    SleepModel[] sleepDataArray = gson.fromJson(jsonArray.toString(), SleepModel[].class);

                    // ส่งข้อมูลไปยัง listener
                    ArrayList<SleepModel> sleepList = new ArrayList<>(Arrays.asList(sleepDataArray));
                    callBackService.onRequestCompleteListener(sleepList);
                } else {
                    callBackService.onRequestFailed("No sleep data found");
                }
            } catch (JSONException e) {
                e.printStackTrace();
                callBackService.onRequestFailed("Error parsing sleep data");
            }
        } else {
            // ถ้า result ไม่ใช่ JSON ที่ถูกต้อง
            callBackService.onRequestFailed("Invalid JSON response: " + result);
        }
    }

}
