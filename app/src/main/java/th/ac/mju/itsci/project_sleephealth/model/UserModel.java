package th.ac.mju.itsci.project_sleephealth.model;

public class UserModel {
    private String username;
    private int birthYear;
    private int gender;
    private int sleepLatency;
    private String password;

    public UserModel(String username, int birthYear, int gender, int sleepLatency, String password) {
        this.username = username;
        this.birthYear = birthYear;
        this.gender = gender;
        this.sleepLatency = sleepLatency;
        this.password = password;
    }

    public UserModel() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getBirthYear() {
        return birthYear;
    }

    public void setBirthYear(int birthYear) {
        this.birthYear = birthYear;
    }

    public int getGender() {
        return gender;
    }

    public void setGender(int gender) {
        this.gender = gender;
    }

    public int getSleepLatency() {
        return sleepLatency;
    }

    public void setSleepLatency(int sleepLatency) {
        this.sleepLatency = sleepLatency;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
