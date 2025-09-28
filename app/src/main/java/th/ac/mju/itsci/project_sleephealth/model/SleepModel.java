package th.ac.mju.itsci.project_sleephealth.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class SleepModel {
    private String date;
    private String bedTime;
    private String wakeUpTime;
    private int sleepDuration;
    private int sleepQuality;
    private int sleepDebt;
    private int deepSleep;
    private int lightSleep;
    private int remSleep;
    private String username;

    public String toJSONString() {
        Gson gson = new GsonBuilder().create();
        return gson.toJson(this);
    }

    public SleepModel(String date, String bedTime, String wakeUpTime, int sleepDuration, int sleepQuality, int sleepDebt, int deepSleep, int lightSleep, int remSleep) {
        this.date = date;
        this.bedTime = bedTime;
        this.wakeUpTime = wakeUpTime;
        this.sleepDuration = sleepDuration;
        this.sleepQuality = sleepQuality;
        this.sleepDebt = sleepDebt;
        this.deepSleep = deepSleep;
        this.lightSleep = lightSleep;
        this.remSleep = remSleep;
    }

    public SleepModel() {
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getBedTime() {
        return bedTime;
    }

    public void setBedTime(String bedTime) {
        this.bedTime = bedTime;
    }

    public String getWakeUpTime() {
        return wakeUpTime;
    }

    public void setWakeUpTime(String wakeUpTime) {
        this.wakeUpTime = wakeUpTime;
    }

    public int getSleepDuration() {
        return sleepDuration;
    }

    public void setSleepDuration(int sleepDuration) {
        this.sleepDuration = sleepDuration;
    }

    public int getSleepQuality() {
        return sleepQuality;
    }

    public void setSleepQuality(int sleepQuality) {
        this.sleepQuality = sleepQuality;
    }

    public int getSleepDebt() {
        return sleepDebt;
    }

    public void setSleepDebt(int sleepDebt) {
        this.sleepDebt = sleepDebt;
    }

    public int getDeepSleep() {
        return deepSleep;
    }

    public void setDeepSleep(int deepSleep) {
        this.deepSleep = deepSleep;
    }

    public int getLightSleep() {
        return lightSleep;
    }

    public void setLightSleep(int lightSleep) {
        this.lightSleep = lightSleep;
    }

    public int getRemSleep() {
        return remSleep;
    }

    public void setRemSleep(int remSleep) {
        this.remSleep = remSleep;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
