package th.ac.mju.itsci.project_sleephealth.task;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import th.ac.mju.itsci.project_sleephealth.R;
import th.ac.mju.itsci.project_sleephealth.model.ResponseModel;

/** @noinspection ALL*/
public class WSTask extends AsyncTask<Object, Void, String> {
    public interface WSTaskListener {
        void onComplete(String response);
        void onError(String err);
    }

    public static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private OkHttpClient client = new OkHttpClient();
    private WSTaskListener listener;
    private Context context;
    private String httpMethod;

    // เพิ่ม parameter httpMethod เพื่อกำหนด method ที่จะใช้ (POST หรือ GET)
    public WSTask(Context context, WSTaskListener listener, String httpMethod) {
        this.listener = listener;
        this.context = context;
        this.httpMethod = httpMethod;
    }

    @Override
    protected String doInBackground(Object... objects) {
        String url = context.getString(R.string.root_url).concat(objects[0].toString());
        Request.Builder requestBuilder = new Request.Builder().url(url);

        if ("POST".equalsIgnoreCase(httpMethod)) {
            // ถ้าใช้ POST ให้กำหนด Content-Type เป็น application/json
            RequestBody body = RequestBody.create(JSON, objects[1].toString());
            requestBuilder.post(body).header("Content-Type", "application/json");  // กำหนด Content-Type
        } else if ("GET".equalsIgnoreCase(httpMethod)) {
            requestBuilder.get();
        }

        Request request = requestBuilder.build();

        try {
            Response response = client.newCall(request).execute();
            return response.body().string();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    protected void onPostExecute(String s) {
        super.onPostExecute(s);
        if (listener == null)
            return;

        if (s == null) {
            listener.onError(context.getString(R.string.global));
            return;
        }

        Log.d("response : ", s);
        Gson gson = new GsonBuilder().create();
        ResponseModel model = gson.fromJson(s, ResponseModel.class);

        if (!model.isSuccess()) {
            if (model.getResult() == null) {
                listener.onError(context.getString(R.string.global));
                return;
            }
            listener.onError(model.getResult().toString());
            return;
        }

        listener.onComplete(s);
    }
}