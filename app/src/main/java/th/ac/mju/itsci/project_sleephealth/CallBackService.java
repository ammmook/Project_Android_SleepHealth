package th.ac.mju.itsci.project_sleephealth;

import java.util.ArrayList;

import th.ac.mju.itsci.project_sleephealth.model.SleepModel;
import th.ac.mju.itsci.project_sleephealth.model.UserModel;

public interface CallBackService {
    void onPreCallService();
    void onCallService();
    void onRequestCompleteListener(ArrayList<SleepModel> sleepModelArrayList);
    void onRequestFailed(String result);
}
