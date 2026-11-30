import model.Admission;
import model.Student;
import service.AdmissionManager;
import service.ExcelManager;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        AdmissionManager manager = new AdmissionManager();
        ExcelManager excelManager = new ExcelManager();

        int choice;

        do {
            System.out.println();
            System.out.println("===== ENGINEERING COLLEGE ADMISSION MANAGEMENT SYSTEM =====");
            System.out.println("1. Read Student Applications from Excel");
            System.out.println("2. Display All Applications");
            System.out.println("3. Process Admissions");
            System.out.println("4. Display Branch-wise Admission Details");
            System.out.println("5. Display Waiting List");
            System.out.println("6. Search Student");
            System.out.println("7. Cancel Admission");
            System.out.println("8. Display Fee Details");
            System.out.println("9. Export Admission Details to Excel");
            System.out.println("10. Exit");
            System.out.println("Enter your choice:");

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {

                case 1:
                    excelManager.readApplications(manager);
                    break;

                case 2:
                    manager.displayallapplications();
                    break;

                case 3:
                    manager.processadmissions(scanner);
                    excelManager.saveProcessedStudents(manager);
                    break;

                case 4:
                    System.out.println("Enter branch:");
                    String branch = scanner.nextLine();

                    manager.displaybranchdetails(branch);
                    break;

                case 5:
                    System.out.println("Enter branch:");
                    String waitingBranch = scanner.nextLine();

                    manager.displaywaitinglist(waitingBranch);
                    break;

                case 6:
                    System.out.println("Enter Student ID:");
                    String studentid = scanner.nextLine();

                    manager.searchstudent(studentid);
                    break;

                case 7:
                    System.out.println("Enter Student ID to cancel:");
                    String cancelId = scanner.nextLine();

                    Admission cancelledAdmission = manager.getadmittedstudents().get(cancelId);

                    if (cancelledAdmission == null) {
                        System.out.println("Student ID not found.");
                        break;
                    }

                    Student promotedStudent = null;
                    String cancelledBranch = cancelledAdmission.getstudent().getbranch();

                    if (manager.getwaitinglists().get(cancelledBranch) != null && !manager.getwaitinglists().get(cancelledBranch).isEmpty()) {
                        promotedStudent = manager.getwaitinglists().get(cancelledBranch).peek();
                    }

                    manager.canceladmission(cancelId, scanner);

                    excelManager.removeAdmission(cancelId);

                    if (promotedStudent != null) {
                        excelManager.removeWaitingStudent(promotedStudent);

                        for (Admission admission : manager.getadmittedstudents().values()) {
                            if (admission.getstudent().getapplication_no() == promotedStudent.getapplication_no()) {
                                excelManager.addAdmission(admission);
                                break;
                            }
                        }
                    }

                    break;

                case 8:
                    manager.displayfeedetails();
                    break;

                case 9:
                    excelManager.exportAdmissions(manager);
                    break;

                case 10:
                    System.out.println("Exiting the system.");
                    break;

                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 10.");
            }

        } while (choice != 10);

        scanner.close();
    }
}