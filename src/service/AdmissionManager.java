package service;

import model.Admission;
import model.Student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.Scanner;

public class AdmissionManager {

    private ArrayList<Student> applications = new ArrayList<>();
    private ArrayList<Student> admittedApplications = new ArrayList<>();
    private ArrayList<Student> waitingApplications = new ArrayList<>();

    private HashMap<String, Admission> admittedStudents = new HashMap<>();
    private HashMap<String, PriorityQueue<Student>> waitingLists = new HashMap<>();
    private HashMap<String, Integer> occupiedSeats = new HashMap<>();
    private HashMap<String, Integer> idCounters = new HashMap<>();
    private HashMap<String, Double> branchFees = new HashMap<>();

    private final int MAX_SEATS = 30;

    public AdmissionManager() {
        String[] branches = {"CSE", "ECE", "Civil", "AI"};

        for (String branch : branches) {
            waitingLists.put(branch, new PriorityQueue<>((s1, s2) -> {
                if (s1.getpriority().getlevel() != s2.getpriority().getlevel()) {
                    return s1.getpriority().getlevel() - s2.getpriority().getlevel();
                }
                return s1.getapplication_no() - s2.getapplication_no();
            }));

            occupiedSeats.put(branch, 0);
            idCounters.put(branch, 0);
        }

        branchFees.put("CSE", 120000.0);
        branchFees.put("ECE", 110000.0);
        branchFees.put("Civil", 100000.0);
        branchFees.put("AI", 130000.0);
    }

    public void addapplication(Student student) {
        applications.add(student);
        System.out.println("Application added successfully.");
    }

    public ArrayList<Student> getapplications() {
        return applications;
    }

    public ArrayList<Student> getadmittedapplications() {
        return admittedApplications;
    }

    public ArrayList<Student> getwaitingapplications() {
        return waitingApplications;
    }

    public HashMap<String, Admission> getadmittedstudents() {
        return admittedStudents;
    }

    public HashMap<String, PriorityQueue<Student>> getwaitinglists() {
        return waitingLists;
    }

    public HashMap<String, Integer> getoccupiedseats() {
        return occupiedSeats;
    }

    public HashMap<String, Integer> getidcounters() {
        return idCounters;
    }

    public void displayallapplications() {
        if (applications.isEmpty()) {
            System.out.println("No applications available.");
            return;
        }

        for (Student student : applications) {
            System.out.println("Application No: " + student.getapplication_no());
            System.out.println("Name: " + student.getname());
            System.out.println("Phone Number: " + student.getphone());
            System.out.println("Branch: " + student.getbranch());
            System.out.println("Priority: " + student.getpriority().getname());
            System.out.println("-----------------------------------");
        }
    }

    public ArrayList<Student> promoteWaitingApplicants(String branch, Double defaultFeesPaid) {
        ArrayList<Student> promotedList = new ArrayList<>();
        PriorityQueue<Student> queue = waitingLists.get(branch);

        if (queue == null || queue.isEmpty()) {
            return promotedList;
        }

        while (!queue.isEmpty() && occupiedSeats.get(branch) < MAX_SEATS) {
            Student waitingStudent = queue.poll();
            waitingApplications.remove(waitingStudent);

            double fee = (defaultFeesPaid != null) ? defaultFeesPaid : 0.0;
            Admission admission = admitstudent(waitingStudent, fee);
            admittedApplications.add(waitingStudent);
            promotedList.add(waitingStudent);

            System.out.println("Waiting list applicant " + waitingStudent.getname() +
                    " (App #" + waitingStudent.getapplication_no() +
                    ", Priority: " + waitingStudent.getpriority().getname() +
                    ") promoted to " + branch + ".");
        }

        return promotedList;
    }

    public ArrayList<Student> promoteWaitingApplicants(String branch, Scanner scanner) {
        ArrayList<Student> promotedList = new ArrayList<>();
        PriorityQueue<Student> queue = waitingLists.get(branch);

        if (queue == null || queue.isEmpty()) {
            return promotedList;
        }

        while (!queue.isEmpty() && occupiedSeats.get(branch) < MAX_SEATS) {
            Student waitingStudent = queue.poll();
            waitingApplications.remove(waitingStudent);

            Admission admission = admitstudent(waitingStudent, scanner);
            admittedApplications.add(waitingStudent);
            promotedList.add(waitingStudent);

            System.out.println("Waiting list applicant " + waitingStudent.getname() +
                    " (App #" + waitingStudent.getapplication_no() +
                    ", Priority: " + waitingStudent.getpriority().getname() +
                    ") promoted to " + branch + ".");
        }

        return promotedList;
    }

    public void promoteAllVacantBranches(Double defaultFeesPaid) {
        for (String branch : waitingLists.keySet()) {
            promoteWaitingApplicants(branch, defaultFeesPaid);
        }
    }

    public void promoteAllVacantBranches(Scanner scanner) {
        for (String branch : waitingLists.keySet()) {
            promoteWaitingApplicants(branch, scanner);
        }
    }

    public void processadmissions(Double defaultFeesPaid) {
        // Step 1: Automatically promote waiting applicants into any existing vacant seats
        promoteAllVacantBranches(defaultFeesPaid);

        if (applications.isEmpty()) {
            System.out.println("No new applications to process.");
            return;
        }

        ArrayList<Student> processedStudents = new ArrayList<>();

        for (Student student : applications) {
            String branch = student.getbranch();

            if (!occupiedSeats.containsKey(branch)) {
                System.out.println("Invalid branch for application " + student.getapplication_no());
                continue;
            }

            // Only admit directly if seat is available AND waiting list is empty
            if (occupiedSeats.get(branch) < MAX_SEATS && (waitingLists.get(branch) == null || waitingLists.get(branch).isEmpty())) {
                double fee = (defaultFeesPaid != null) ? defaultFeesPaid : branchFees.get(branch);
                Admission admission = admitstudent(student, fee);
                admittedApplications.add(student);
                processedStudents.add(student);
            } else {
                waitingLists.get(branch).add(student);
                waitingApplications.add(student);
                processedStudents.add(student);
                System.out.println("Application " + student.getapplication_no() + " added to " + branch + " waiting list.");
            }
        }

        applications.removeAll(processedStudents);
        System.out.println("Admission processing completed.");
    }

    public void processadmissions(Scanner scanner) {
        // Step 1: Automatically promote waiting applicants into any existing vacant seats
        promoteAllVacantBranches(scanner);

        if (applications.isEmpty()) {
            System.out.println("No new applications to process.");
            return;
        }

        ArrayList<Student> processedStudents = new ArrayList<>();

        for (Student student : applications) {
            String branch = student.getbranch();

            if (!occupiedSeats.containsKey(branch)) {
                System.out.println("Invalid branch for application " + student.getapplication_no());
                continue;
            }

            // Only admit directly if seat is available AND waiting list is empty
            if (occupiedSeats.get(branch) < MAX_SEATS && (waitingLists.get(branch) == null || waitingLists.get(branch).isEmpty())) {
                Admission admission = admitstudent(student, scanner);
                admittedApplications.add(student);
                processedStudents.add(student);
            } else {
                waitingLists.get(branch).add(student);
                waitingApplications.add(student);
                processedStudents.add(student);
                System.out.println("Application " + student.getapplication_no() + " added to " + branch + " waiting list.");
            }
        }

        applications.removeAll(processedStudents);
        System.out.println("Admission processing completed.");
    }

    public Admission admitstudent(Student student, double paidfees) {
        String branch = student.getbranch();

        int nextnumber = idCounters.get(branch) + 1;
        idCounters.put(branch, nextnumber);

        String studentid = String.format("%s%03d", branch, nextnumber);
        String admissiondate = LocalDate.now().toString();

        double fixedfees = branchFees.get(branch);
        student.setfeesfixed(fixedfees);

        if (paidfees < 0) {
            paidfees = 0;
        } else if (paidfees > fixedfees) {
            paidfees = fixedfees;
        }
        student.setfeespaid(paidfees);

        Admission admission = new Admission(student, studentid, admissiondate);

        admittedStudents.put(studentid, admission);
        occupiedSeats.put(branch, occupiedSeats.get(branch) + 1);

        System.out.println("Student admitted successfully.");
        System.out.println("Student ID: " + studentid);

        return admission;
    }

    public Admission admitstudent(Student student, Scanner scanner) {
        String branch = student.getbranch();
        double fixedfees = branchFees.get(branch);
        double paidfees;

        while (true) {
            System.out.println("Enter fees paid for " + student.getname() + " (Fixed: " + fixedfees + "):");
            paidfees = scanner.nextDouble();
            scanner.nextLine();

            if (paidfees >= 0 && paidfees <= fixedfees) {
                break;
            }

            System.out.println("Invalid fee amount. Please enter an amount between 0 and " + fixedfees + ".");
        }

        return admitstudent(student, paidfees);
    }

    public void displaybranchdetails(String branch) {
        boolean found = false;

        for (Admission admission : admittedStudents.values()) {
            if (admission.getstudent().getbranch().equalsIgnoreCase(branch)) {
                Student student = admission.getstudent();

                System.out.println("Student ID: " + admission.getstudentid());
                System.out.println("Application No: " + student.getapplication_no());
                System.out.println("Name: " + student.getname());
                System.out.println("Phone Number: " + student.getphone());
                System.out.println("Priority: " + student.getpriority().getname());
                System.out.println("Admission Date: " + admission.getadmissiondate());
                System.out.println("Fees Fixed: " + student.getfeesfixed());
                System.out.println("Fees Paid: " + student.getfeespaid());
                System.out.println("Pending: " + student.getpendingamount());
                System.out.println("-----------------------------------");

                found = true;
            }
        }

        if (!found) {
            System.out.println("No admitted students in " + branch + ".");
        }
    }

    public void displaywaitinglist(String branch) {
        PriorityQueue<Student> queue = waitingLists.get(branch);

        if (queue == null || queue.isEmpty()) {
            System.out.println("No students in " + branch + " waiting list.");
            return;
        }

        PriorityQueue<Student> temp = new PriorityQueue<>(queue);

        while (!temp.isEmpty()) {
            Student student = temp.poll();

            System.out.println("Application No: " + student.getapplication_no());
            System.out.println("Name: " + student.getname());
            System.out.println("Phone Number: " + student.getphone());
            System.out.println("Priority: " + student.getpriority().getname());
            System.out.println("-----------------------------------");
        }
    }

    public void searchstudent(String studentid) {
        Admission admission = admittedStudents.get(studentid);

        if (admission == null) {
            System.out.println("Student not found.");
            return;
        }

        Student student = admission.getstudent();

        System.out.println("Student ID: " + admission.getstudentid());
        System.out.println("Application No: " + student.getapplication_no());
        System.out.println("Name: " + student.getname());
        System.out.println("Phone Number: " + student.getphone());
        System.out.println("Branch: " + student.getbranch());
        System.out.println("Priority: " + student.getpriority().getname());
        System.out.println("Admission Date: " + admission.getadmissiondate());
        System.out.println("Fees Fixed: " + student.getfeesfixed());
        System.out.println("Fees Paid: " + student.getfeespaid());
        System.out.println("Pending: " + student.getpendingamount());
    }

    public void canceladmission(String studentid, Double promotedFeesPaid) {
        Admission admission = admittedStudents.remove(studentid);

        if (admission == null) {
            System.out.println("Student ID not found.");
            return;
        }

        Student cancelledStudent = admission.getstudent();
        String branch = cancelledStudent.getbranch();

        occupiedSeats.put(branch, occupiedSeats.get(branch) - 1);
        admittedApplications.remove(cancelledStudent);

        System.out.println("Admission cancelled for " + cancelledStudent.getname() + ".");

        PriorityQueue<Student> queue = waitingLists.get(branch);

        if (queue != null && !queue.isEmpty()) {
            Student waitingStudent = queue.poll();
            waitingApplications.remove(waitingStudent);

            double fee = (promotedFeesPaid != null) ? promotedFeesPaid : 0.0;
            Admission newAdmission = admitstudent(waitingStudent, fee);
            admittedApplications.add(waitingStudent);

            System.out.println("Waiting list student admitted automatically.");
        }
    }

    public void canceladmission(String studentid, Scanner scanner) {
        Admission admission = admittedStudents.remove(studentid);

        if (admission == null) {
            System.out.println("Student ID not found.");
            return;
        }

        Student cancelledStudent = admission.getstudent();
        String branch = cancelledStudent.getbranch();

        occupiedSeats.put(branch, occupiedSeats.get(branch) - 1);
        admittedApplications.remove(cancelledStudent);

        System.out.println("Admission cancelled for " + cancelledStudent.getname() + ".");

        PriorityQueue<Student> queue = waitingLists.get(branch);

        if (queue != null && !queue.isEmpty()) {
            Student waitingStudent = queue.poll();
            waitingApplications.remove(waitingStudent);

            Admission newAdmission = admitstudent(waitingStudent, scanner);
            admittedApplications.add(waitingStudent);

            System.out.println("Waiting list student admitted automatically.");
        }
    }

    public void displayfeedetails() {
        if (admittedStudents.isEmpty()) {
            System.out.println("No admitted students available.");
            return;
        }

        for (Admission admission : admittedStudents.values()) {
            Student student = admission.getstudent();

            System.out.println("Student ID: " + admission.getstudentid());
            System.out.println("Name: " + student.getname());
            System.out.println("Phone Number: " + student.getphone());
            System.out.println("Branch: " + student.getbranch());
            System.out.println("Fees Fixed: " + student.getfeesfixed());
            System.out.println("Fees Paid: " + student.getfeespaid());
            System.out.println("Pending: " + student.getpendingamount());
            System.out.println("-----------------------------------");
        }
    }
}