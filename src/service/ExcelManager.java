package service;
import model.Admission;
import model.Applicant;
import model.Priority;
import model.Student;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.PriorityQueue;

public class ExcelManager {

    private String masterFile = "MasterApplications.xlsx";
    private String inputFile = "StudentApplications.xlsx";
    private String waitingFile = "WaitingList.xlsx";
    private String admissionFile = "AdmissionDetails.xlsx";

    public void readApplications(AdmissionManager manager) {
        try {
            loadAdmissions(manager);
            loadWaitingLists(manager);

            // Reconcile and promote existing vacancies from waiting list before reading new applications
            manager.promoteAllVacantBranches(0.0);
            saveProcessedStudents(manager);

            FileInputStream input = new FileInputStream(inputFile);
            Workbook workbook = new XSSFWorkbook(input);
            Sheet sheet = workbook.getSheetAt(0);

            HashSet<String> existingStudents = readMasterStudents();
            int application_no = getnextapplicationnumber();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                String name = getcellvalue(row.getCell(0));
                String phone = getcellvalue(row.getCell(1));
                String branch = getcellvalue(row.getCell(2));
                String priorityName = getcellvalue(row.getCell(3));

                if (name.isEmpty() || phone.isEmpty() || branch.isEmpty() || priorityName.isEmpty()) {
                    continue;
                }

                String studentKey = name + phone;

                if (existingStudents.contains(studentKey)) {
                    continue;
                }

                Priority priority = createPriority(priorityName);
                Student student = new Applicant(application_no, name, phone, branch, priority);

                manager.addapplication(student);
                addToMaster(student);

                existingStudents.add(studentKey);
                application_no++;
            }
            workbook.close();
            input.close();
            System.out.println("Applications read successfully from Excel.");
        } catch (IOException e) {
            System.out.println("Error while reading StudentApplications.xlsx.");
        }
    }

    public void saveProcessedStudents(AdmissionManager manager) {
        try {
            ArrayList<Student> admittedStudents = manager.getadmittedapplications();
            ArrayList<Student> waitingStudents = manager.getwaitingapplications();

            for (Student student : admittedStudents) {
                Admission admission = findAdmission(manager, student);

                if (admission != null) {
                    removeWaitingStudent(student);
                    if (!admissionExists(admission)) {
                        addAdmission(admission);
                    }
                }
            }

            for (Student student : waitingStudents) {
                if (!waitingStudentExists(student)) {
                    addWaitingStudent(student);
                }
            }

            ArrayList<Student> processedStudents = new ArrayList<>();
            processedStudents.addAll(admittedStudents);
            processedStudents.addAll(waitingStudents);

            removeProcessedStudents(processedStudents);

            manager.getadmittedapplications().clear();
            manager.getwaitingapplications().clear();

            System.out.println("Excel files updated successfully.");
        } catch (Exception e) {
            System.out.println("Error while updating Excel files.");
        }
    }

    public void syncPromotedStudent(Admission admission) {
        if (admission == null) return;
        removeWaitingStudent(admission.getstudent());
        if (!admissionExists(admission)) {
            addAdmission(admission);
        }
    }

    public void addAdmission(Admission admission) {
        if (admissionExists(admission)) {
            return;
        }

        try {
            String branch = admission.getstudent().getbranch();

            FileInputStream input = new FileInputStream(admissionFile);
            Workbook workbook = new XSSFWorkbook(input);
            Sheet sheet = workbook.getSheet(branch);

            if (sheet == null) {
                System.out.println("Branch sheet " + branch + " not found in AdmissionDetails.xlsx.");
                workbook.close();
                input.close();
                return;
            }

            int rowNumber = sheet.getLastRowNum() + 1;
            Row row = sheet.createRow(rowNumber);

            Student student = admission.getstudent();

            row.createCell(0).setCellValue(admission.getstudentid());
            row.createCell(1).setCellValue(student.getapplication_no());
            row.createCell(2).setCellValue(student.getname());
            row.createCell(3).setCellValue(student.getphone());
            row.createCell(4).setCellValue(student.getpriority().getname());
            row.createCell(5).setCellValue(admission.getadmissiondate());
            row.createCell(6).setCellValue(student.getfeesfixed());
            row.createCell(7).setCellValue(student.getfeespaid());
            row.createCell(8).setCellValue(student.getpendingamount());

            input.close();

            FileOutputStream output = new FileOutputStream(admissionFile);
            workbook.write(output);
            output.close();
            workbook.close();
        } catch (IOException e) {
            System.out.println("Error while adding admission to AdmissionDetails.xlsx.");
        }
    }

    public void addWaitingStudent(Student student) {
        if (waitingStudentExists(student)) {
            return;
        }

        try {
            String branch = student.getbranch();

            FileInputStream input = new FileInputStream(waitingFile);
            Workbook workbook = new XSSFWorkbook(input);
            Sheet sheet = workbook.getSheet(branch);

            if (sheet == null) {
                System.out.println("Branch sheet " + branch + " not found in WaitingList.xlsx.");
                workbook.close();
                input.close();
                return;
            }

            int rowNumber = sheet.getLastRowNum() + 1;
            Row row = sheet.createRow(rowNumber);

            row.createCell(0).setCellValue(student.getapplication_no());
            row.createCell(1).setCellValue(student.getname());
            row.createCell(2).setCellValue(student.getphone());
            row.createCell(3).setCellValue(student.getpriority().getname());

            input.close();

            FileOutputStream output = new FileOutputStream(waitingFile);
            workbook.write(output);
            output.close();
            workbook.close();
        } catch (IOException e) {
            System.out.println("Error while adding student to WaitingList.xlsx.");
        }
    }

    public void removeProcessedStudents(ArrayList<Student> students) {
        try {
            FileInputStream input = new FileInputStream(inputFile);
            Workbook workbook = new XSSFWorkbook(input);
            Sheet sheet = workbook.getSheetAt(0);

            HashSet<String> processedKeys = new HashSet<>();

            for (Student student : students) {
                processedKeys.add(student.getname() + student.getphone());
            }

            for (int i = sheet.getLastRowNum(); i >= 1; i--) {
                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                String name = getcellvalue(row.getCell(0));
                String phone = getcellvalue(row.getCell(1));

                if (processedKeys.contains(name + phone)) {
                    sheet.removeRow(row);
                }
            }

            input.close();

            FileOutputStream output = new FileOutputStream(inputFile);
            workbook.write(output);
            output.close();
            workbook.close();
        } catch (IOException e) {
            System.out.println("Error while removing processed students.");
        }
    }

    public void loadAdmissions(AdmissionManager manager) {
        try {
            FileInputStream input = new FileInputStream(admissionFile);
            Workbook workbook = new XSSFWorkbook(input);

            String[] branches = {"CSE", "ECE", "Civil", "AI"};

            for (String branch : branches) {
                Sheet sheet = workbook.getSheet(branch);

                if (sheet == null) {
                    continue;
                }

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);

                    if (row == null) {
                        continue;
                    }

                    String studentid = getcellvalue(row.getCell(0));

                    if (studentid.isEmpty()) {
                        continue;
                    }

                    int application_no = (int) getnumericvalue(row.getCell(1));
                    String name = getcellvalue(row.getCell(2));
                    String phone = getcellvalue(row.getCell(3));
                    String priorityName = getcellvalue(row.getCell(4));
                    String admissiondate = getcellvalue(row.getCell(5));
                    double feesfixed = getnumericvalue(row.getCell(6));
                    double feespaid = getnumericvalue(row.getCell(7));

                    Priority priority = createPriority(priorityName);
                    Student student = new Applicant(application_no, name, phone, branch, priority);

                    student.setfeesfixed(feesfixed);
                    student.setfeespaid(feespaid);

                    Admission admission = new Admission(student, studentid, admissiondate);

                    manager.getadmittedstudents().put(studentid, admission);
                    manager.getoccupiedseats().put(branch, manager.getoccupiedseats().get(branch) + 1);

                    int idNumber = getidnumber(studentid);

                    if (idNumber > manager.getidcounters().get(branch)) {
                        manager.getidcounters().put(branch, idNumber);
                    }
                }
            }

            workbook.close();
            input.close();
        } catch (IOException e) {
            System.out.println("Error while loading AdmissionDetails.xlsx.");
        }
    }

    public void loadWaitingLists(AdmissionManager manager) {
        try {
            FileInputStream input = new FileInputStream(waitingFile);
            Workbook workbook = new XSSFWorkbook(input);

            String[] branches = {"CSE", "ECE", "Civil", "AI"};

            for (String branch : branches) {
                Sheet sheet = workbook.getSheet(branch);

                if (sheet == null) {
                    continue;
                }

                PriorityQueue<Student> queue = manager.getwaitinglists().get(branch);

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);

                    if (row == null) {
                        continue;
                    }

                    int application_no = (int) getnumericvalue(row.getCell(0));
                    String name = getcellvalue(row.getCell(1));
                    String phone = getcellvalue(row.getCell(2));
                    String priorityName = getcellvalue(row.getCell(3));

                    if (name.isEmpty()) {
                        continue;
                    }

                    Priority priority = createPriority(priorityName);
                    Student student = new Applicant(application_no, name, phone, branch, priority);

                    queue.add(student);
                }
            }

            workbook.close();
            input.close();
        } catch (IOException e) {
            System.out.println("Error while loading WaitingList.xlsx.");
        }
    }

    public void removeAdmission(String studentid) {
        try {
            FileInputStream input = new FileInputStream(admissionFile);
            Workbook workbook = new XSSFWorkbook(input);

            String[] branches = {"CSE", "ECE", "Civil", "AI"};

            for (String branch : branches) {
                Sheet sheet = workbook.getSheet(branch);

                if (sheet == null) {
                    continue;
                }

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);

                    if (row == null) {
                        continue;
                    }

                    String existingId = getcellvalue(row.getCell(0));

                    if (existingId.equalsIgnoreCase(studentid)) {
                        sheet.removeRow(row);
                        break;
                    }
                }
            }

            input.close();

            FileOutputStream output = new FileOutputStream(admissionFile);
            workbook.write(output);
            output.close();
            workbook.close();
        } catch (IOException e) {
            System.out.println("Error while removing admission from Excel.");
        }
    }

    public void removeWaitingStudent(Student student) {
        try {
            FileInputStream input = new FileInputStream(waitingFile);
            Workbook workbook = new XSSFWorkbook(input);

            String branch = student.getbranch();
            Sheet sheet = workbook.getSheet(branch);

            if (sheet != null) {
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);

                    if (row == null) {
                        continue;
                    }

                    int application_no = (int) getnumericvalue(row.getCell(0));

                    if (application_no == student.getapplication_no()) {
                        sheet.removeRow(row);
                        break;
                    }
                }
            }

            input.close();

            FileOutputStream output = new FileOutputStream(waitingFile);
            workbook.write(output);
            output.close();
            workbook.close();
        } catch (IOException e) {
            System.out.println("Error while removing student from WaitingList.xlsx.");
        }
    }

    private Admission findAdmission(AdmissionManager manager, Student student) {
        for (Admission admission : manager.getadmittedstudents().values()) {
            if (admission.getstudent().getapplication_no() == student.getapplication_no()) {
                return admission;
            }
        }

        return null;
    }

    private Priority createPriority(String priorityName) {
        if (priorityName.equalsIgnoreCase("MGMT")) {
            return new Priority("MGMT", 1);
        }

        if (priorityName.equalsIgnoreCase("FAC")) {
            return new Priority("FAC", 2);
        }

        return new Priority("NORMAL", 3);
    }

    private HashSet<String> readMasterStudents() {
        HashSet<String> students = new HashSet<>();

        try {
            FileInputStream input = new FileInputStream(masterFile);
            Workbook workbook = new XSSFWorkbook(input);
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);

                if (row != null) {
                    String name = getcellvalue(row.getCell(1));
                    String phone = getcellvalue(row.getCell(2));
                    students.add(name + phone);
                }
            }

            workbook.close();
            input.close();
        } catch (IOException e) {
            System.out.println("Error while reading MasterApplications.xlsx.");
        }

        return students;
    }

    private int getnextapplicationnumber() {
        int highestNumber = 0;

        try {
            FileInputStream input = new FileInputStream(masterFile);
            Workbook workbook = new XSSFWorkbook(input);
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);

                if (row != null) {
                    int application_no = (int) getnumericvalue(row.getCell(0));

                    if (application_no > highestNumber) {
                        highestNumber = application_no;
                    }
                }
            }

            workbook.close();
            input.close();
        } catch (IOException e) {
            System.out.println("Error while generating application number.");
        }

        return highestNumber + 1;
    }

    private void addToMaster(Student student) {
        try {
            FileInputStream input = new FileInputStream(masterFile);
            Workbook workbook = new XSSFWorkbook(input);
            Sheet sheet = workbook.getSheetAt(0);

            int rowNumber = sheet.getLastRowNum() + 1;
            Row row = sheet.createRow(rowNumber);

            row.createCell(0).setCellValue(student.getapplication_no());
            row.createCell(1).setCellValue(student.getname());
            row.createCell(2).setCellValue(student.getphone());
            row.createCell(3).setCellValue(student.getbranch());
            row.createCell(4).setCellValue(student.getpriority().getname());

            input.close();

            FileOutputStream output = new FileOutputStream(masterFile);
            workbook.write(output);
            output.close();
            workbook.close();
        } catch (IOException e) {
            System.out.println("Error while updating MasterApplications.xlsx.");
        }
    }

    private String getcellvalue(Cell cell) {
        if (cell == null) {
            return "";
        }

        if (cell.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC) {
            return String.valueOf((long) cell.getNumericCellValue());
        }

        return cell.getStringCellValue().trim();
    }

    private double getnumericvalue(Cell cell) {
        if (cell == null) {
            return 0;
        }

        if (cell.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }

        try {
            return Double.parseDouble(cell.getStringCellValue());
        } catch (Exception e) {
            return 0;
        }
    }

    private int getidnumber(String studentid) {
        String number = studentid.replaceAll("[^0-9]", "");

        if (number.isEmpty()) {
            return 0;
        }

        return Integer.parseInt(number);
    }

    public void exportAdmissions(AdmissionManager manager) {
        try {
            for (Admission admission : manager.getadmittedstudents().values()) {
                if (!admissionExists(admission)) {
                    addAdmission(admission);
                }
            }

            System.out.println("Admission details exported successfully.");
        } catch (Exception e) {
            System.out.println("Error while exporting admission details.");
        }
    }

    public boolean admissionExists(Admission admission) {
        if (admission == null) return false;
        try {
            FileInputStream input = new FileInputStream(admissionFile);
            Workbook workbook = new XSSFWorkbook(input);
            Sheet sheet = workbook.getSheet(admission.getstudent().getbranch());

            if (sheet != null) {
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);

                    if (row == null) {
                        continue;
                    }

                    String studentid = getcellvalue(row.getCell(0));
                    int appNo = (int) getnumericvalue(row.getCell(1));

                    if (studentid.equalsIgnoreCase(admission.getstudentid()) || 
                        appNo == admission.getstudent().getapplication_no()) {
                        workbook.close();
                        input.close();
                        return true;
                    }
                }
            }

            workbook.close();
            input.close();
        } catch (IOException e) {
            return false;
        }

        return false;
    }

    public boolean waitingStudentExists(Student student) {
        if (student == null) return false;
        try {
            FileInputStream input = new FileInputStream(waitingFile);
            Workbook workbook = new XSSFWorkbook(input);
            Sheet sheet = workbook.getSheet(student.getbranch());

            if (sheet != null) {
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);

                    if (row == null) {
                        continue;
                    }

                    int appNo = (int) getnumericvalue(row.getCell(0));

                    if (appNo == student.getapplication_no()) {
                        workbook.close();
                        input.close();
                        return true;
                    }
                }
            }

            workbook.close();
            input.close();
        } catch (IOException e) {
            return false;
        }

        return false;
    }
}