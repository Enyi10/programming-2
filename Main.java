import java.util.ArrayList;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

// =========================
// MAIN CLASS (MENU PROGRAM)
// =========================
public class Main {

    // List to store all students loaded from file
    private static ArrayList<Student> students = new ArrayList<>();

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            printMenu();
            System.out.print("Enter your choice: ");

            String choiceLine = input.nextLine();
            int choice;

            try {
                choice = Integer.parseInt(choiceLine.trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    loadStudentsFromFile();   // ⚡ yahan file se data load hoga
                    break;
                case 2:
                    if (students.isEmpty()) {
                        System.out.println("No students loaded. Please load file first (Option 1).");
                    } else {
                        showStudentsBelowThreshold(input);
                    }
                    break;
                case 3:
                    if (students.isEmpty()) {
                        System.out.println("No students loaded. Please load file first (Option 1).");
                    } else {
                        showTopFiveStudents();
                    }
                    break;
                case 4:
                    if (students.isEmpty()) {
                        System.out.println("No students loaded. Please load file first (Option 1).");
                    } else {
                        showBottomFiveStudents();
                    }
                    break;
                case 5:
                    System.out.println("Exiting program. Goodbye!");
                    exit = true;
                    break;
                default:
                    System.out.println("Invalid option. Please choose between 1 and 5.");
            }
        }

        input.close();
    }

    private static void printMenu() {
        System.out.println("\n===== Student Marks Menu =====");
        System.out.println("1. Load student data from file");
        System.out.println("2. Show students below a threshold");
        System.out.println("3. Show TOP 5 students (highest total marks)");
        System.out.println("4. Show BOTTOM 5 students (lowest total marks)");
        System.out.println("5. Exit");
        System.out.println("================================");
    }

    // ------------ FILE LOADING (reads students_marks.txt) ------------

    private static void loadStudentsFromFile() {

        String fileName = "students_marks.txt";   // ⚡ same name as uploaded file
        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println("Error: File " + fileName + " not found.");
            return;
        }

        ArrayList<Student> loadedStudents = new ArrayList<>();

        try (Scanner fileScanner = new Scanner(file)) {

            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();

                // skip blank lines
                if (line.isEmpty()) {
                    continue;
                }

                // skip header or comment lines
                if (line.startsWith("#") || line.startsWith("ID") || line.startsWith("//")) {
                    continue;
                }

                // Expecting: ID,Name,A1,A2,A3
                String[] parts = line.split(",");

                if (parts.length < 5) {
                    System.out.println("Warning: Invalid line (not enough fields) -> " + line);
                    continue;
                }

                String id = parts[0].trim();
                String name = parts[1].trim();

                double a1, a2, a3;
                try {
                    a1 = Double.parseDouble(parts[2].trim());
                    a2 = Double.parseDouble(parts[3].trim());
                    a3 = Double.parseDouble(parts[4].trim());
                } catch (NumberFormatException e) {
                    System.out.println("Warning: Invalid marks in line -> " + line);
                    continue;
                }

                Student s = new Student(id, name, a1, a2, a3);
                loadedStudents.add(s);
            }

        } catch (FileNotFoundException e) {
            System.out.println("Error: Could not open the file.");
            return;
        }

        students = loadedStudents;
        System.out.println("Successfully loaded " + students.size() + " student(s) from file.");
    }

    // ------------ THRESHOLD FILTER ------------

    private static void showStudentsBelowThreshold(Scanner input) {

        System.out.print("Enter threshold value for total marks: ");
        String tLine = input.nextLine().trim();
        double threshold;

        try {
            threshold = Double.parseDouble(tLine);
        } catch (NumberFormatException e) {
            System.out.println("Invalid threshold value.");
            return;
        }

        boolean found = false;

        System.out.println("\nStudents with total marks BELOW " + threshold + ":");
        System.out.println("ID\tName\tA1\tA2\tA3\tTotal");

        for (Student s : students) {
            if (s.getTotal() < threshold) {
                System.out.printf("%s\t%s\t%.2f\t%.2f\t%.2f\t%.2f%n",
                        s.getStudentID(),
                        s.getStudentName(),
                        s.getA1(),
                        s.getA2(),
                        s.getA3(),
                        s.getTotal());
                found = true;
            }
        }

        if (!found) {
            System.out.println("No students found below the threshold.");
        }
    }

    // ------------ TOP 5 ------------

    private static void showTopFiveStudents() {

        Student[] array = students.toArray(new Student[0]);

        SortingHelper.bubbleSortDescending(array);

        int limit = Math.min(5, array.length);

        System.out.println("\nTOP " + limit + " Students (Highest Total Marks):");
        System.out.println("Rank\tID\tName\tTotal");

        for (int i = 0; i < limit; i++) {
            Student s = array[i];
            System.out.printf("%d\t%s\t%s\t%.2f%n",
                    (i + 1),
                    s.getStudentID(),
                    s.getStudentName(),
                    s.getTotal());
        }
    }

    // ------------ BOTTOM 5 ------------

    private static void showBottomFiveStudents() {

        Student[] array = students.toArray(new Student[0]);

        SortingHelper.bubbleSortAscending(array);

        int limit = Math.min(5, array.length);

        System.out.println("\nBOTTOM " + limit + " Students (Lowest Total Marks):");
        System.out.println("Rank\tID\tName\tTotal");

        for (int i = 0; i < limit; i++) {
            Student s = array[i];
            System.out.printf("%d\t%s\t%s\t%.2f%n",
                    (i + 1),
                    s.getStudentID(),
                    s.getStudentName(),
                    s.getTotal());
        }
    }
}

// =========================
// STUDENT CLASS
// =========================
class Student {

    private String studentID;
    private String studentName;
    private double a1;
    private double a2;
    private double a3;
    private double total;

    public Student(String studentID, String studentName,
                   double a1, double a2, double a3) {

        this.studentID = studentID;
        this.studentName = studentName;
        this.a1 = a1;
        this.a2 = a2;
        this.a3 = a3;

        this.total = a1 + a2 + a3;
    }

    public String getStudentID() { return studentID; }
    public String getStudentName() { return studentName; }
    public double getA1() { return a1; }
    public double getA2() { return a2; }
    public double getA3() { return a3; }
    public double getTotal() { return total; }

    @Override
    public String toString() {
        return studentID + " - " + studentName
                + " | A1: " + a1
                + " | A2: " + a2
                + " | A3: " + a3
                + " | Total: " + total;
    }
}

// =========================
// SORTING HELPER CLASS
// =========================
class SortingHelper {

    // Sort in DESCENDING order (highest total first)
    public static void bubbleSortDescending(Student[] list) {
        int n = list.length;

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (list[j].getTotal() < list[j + 1].getTotal()) {
                    Student temp = list[j];
                    list[j] = list[j + 1];
                    list[j + 1] = temp;
                }
            }
        }
    }

    // Sort in ASCENDING order (lowest total first)
    public static void bubbleSortAscending(Student[] list) {
        int n = list.length;

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (list[j].getTotal() > list[j + 1].getTotal()) {
                    Student temp = list[j];
                    list[j] = list[j + 1];
                    list[j + 1] = temp;
                }
            }
        }
    }
}
