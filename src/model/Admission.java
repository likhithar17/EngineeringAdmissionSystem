package model;
public class Admission
{
    private Student student;
    private String studentid;
    private String admissiondate;

    public Admission(Student student, String studentid, String admissiondate) {
        this.student = student;
        this.studentid = studentid;
        this.admissiondate = admissiondate;
    }

    public Student getstudent() {
        return student;
    }

    public void setstudent(Student student) {
        this.student = student;
    }

    public String getstudentid() {
        return studentid;
    }

    public void setstudentid(String studentid) {
        this.studentid = studentid;
    }

    public String getadmissiondate() {
        return admissiondate;
    }

    public void setadmissiondate(String admissiondate) {
        this.admissiondate = admissiondate;
    }

    @Override
    public String toString() {
        return "Admission{" +
                "student=" + student.getname() +
                ", studentid='" + studentid + '\'' +
                ", admissiondate='" + admissiondate + '\'' +
                '}';
    }
}