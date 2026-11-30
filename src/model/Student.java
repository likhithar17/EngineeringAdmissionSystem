package model;
public abstract class Student {

    private int application_no;
    private String name;
    private String phone;
    private String branch;
    private Priority priority;
    private double feesFixed;
    private double feesPaid;
    public Student(int application_no, String name, String phone, String branch, Priority priority) {
        this.application_no = application_no;
        this.name = name;
        this.phone = phone;
        this.branch = branch;
        this.priority = priority;
    }

    public int getapplication_no() {
        return application_no;
    }

    public void setapplication_no(int application_no) {
        this.application_no = application_no;
    }

    public String getname() {
        return name;
    }

    public void setname(String name) {
        this.name = name;
    }

    public String getphone() {
        return phone;
    }

    public void setphone(String phone) {
        this.phone = phone;
    }

    public String getbranch() {
        return branch;
    }

    public void setbranch(String branch) {
        this.branch = branch;
    }

    public Priority getpriority() {
        return priority;
    }

    public void setpriority(Priority priority) {
        this.priority = priority;
    }

    public double getfeesfixed() {
        return feesFixed;
    }

    public void setfeesfixed(double feesFixed) {
        this.feesFixed = feesFixed;
    }

    public double getfeespaid() {
        return feesPaid;
    }

    public void setfeespaid(double feesPaid) {
        this.feesPaid = feesPaid;
    }

    public double getpendingamount() {
        return feesFixed - feesPaid;
    }
}