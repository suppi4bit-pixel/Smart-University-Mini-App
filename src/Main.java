
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ==================== MAIN APPLICATION ====================

public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final String DATA_FILE = "university_data.ser";
    private static University university;

    public static void main(String[] args) {
        university = Storage.load();

        System.out.println("\n==========================================");
        System.out.println(" SMART UNIVERSITY MANAGEMENT SYSTEM");
        System.out.println("==========================================");

        boolean running = true;

        while (running) {
            System.out.println("\n--------------- MAIN MENU ---------------");
            System.out.println("1. Student Management");
            System.out.println("2. Faculty Management");
            System.out.println("3. Course Management");
            System.out.println("4. Register Student for Course");
            System.out.println("5. Enter Student Marks");
            System.out.println("6. Generate Fee Receipt");
            System.out.println("7. Generate Student Transcript");
            System.out.println("8. View University Statistics");
            System.out.println("9. Save Data");
            System.out.println("0. Exit");
            System.out.println("-----------------------------------------");

            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> studentMenu();
                    case 2 -> facultyMenu();
                    case 3 -> courseMenu();
                    case 4 -> registerStudent();
                    case 5 -> enterMarks();
                    case 6 -> generateFeeReceipt();
                    case 7 -> generateTranscript();
                    case 8 -> university.showStatistics();
                    case 9 -> Storage.save(university);
                    case 0 -> {
                        Storage.save(university);
                        System.out.println("Thank you for using Smart University!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ==================== STUDENT MENU ====================

    private static void studentMenu() {
        boolean back = false;

        while (!back) {
            System.out.println("\n--------- STUDENT MANAGEMENT ---------");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Delete Student");
            System.out.println("0. Back");

            int choice = readInt("Choice: ");

            switch (choice) {
                case 1 -> {
                    String id = readText("Student ID: ");
                    String name = readText("Student Name: ");
                    String email = readText("Email: ");
                    int semester = readInt("Semester: ");

                    university.addStudent(
                            new Student(id, name, email, semester));
                }
                case 2 -> university.showStudents();
                case 3 -> {
                    String id = readText("Enter Student ID: ");
                    Student s = university.findStudent(id);
                    System.out.println(s == null ? "Student not found." : s);
                }
                case 4 -> {
                    String id = readText("Enter Student ID to delete: ");
                    university.deleteStudent(id);
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // ==================== FACULTY MENU ====================

    private static void facultyMenu() {
        boolean back = false;

        while (!back) {
            System.out.println("\n--------- FACULTY MANAGEMENT ---------");
            System.out.println("1. Add Faculty");
            System.out.println("2. View All Faculty");
            System.out.println("3. Search Faculty");
            System.out.println("0. Back");

            int choice = readInt("Choice: ");

            switch (choice) {
                case 1 -> {
                    String id = readText("Faculty ID: ");
                    String name = readText("Faculty Name: ");
                    String email = readText("Email: ");
                    String rank = readText("Academic Rank: ");
                    double salary = readDouble("Salary: ");
                    String qualifications =
                            readText("Qualifications (comma separated): ");

                    Faculty f = new Faculty(
                            id, name, email, rank, salary,
                            qualifications.split("\\s*,\\s*"));

                    university.addFaculty(f);
                }
                case 2 -> university.showFaculty();
                case 3 -> {
                    String id = readText("Enter Faculty ID: ");
                    Faculty f = university.findFaculty(id);
                    System.out.println(f == null ? "Faculty not found." : f);
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // ==================== COURSE MENU ====================

    private static void courseMenu() {
        boolean back = false;

        while (!back) {
            System.out.println("\n--------- COURSE MANAGEMENT ---------");
            System.out.println("1. Add Course");
            System.out.println("2. View All Courses");
            System.out.println("3. Search Course");
            System.out.println("0. Back");

            int choice = readInt("Choice: ");

            switch (choice) {
                case 1 -> {
                    String id = readText("Course ID: ");
                    String name = readText("Course Name: ");
                    int credits = readInt("Credits: ");
                    int capacity = readInt("Maximum Capacity: ");
                    String prerequisiteInput = readText(
                            "Prerequisite Course IDs (comma separated, or -): ");

                    Course course = new Course(id, name, credits, capacity);

                    if (!prerequisiteInput.equals("-")) {
                        for (String prerequisite :
                                prerequisiteInput.split("\\s*,\\s*")) {
                            course.addPrerequisite(prerequisite);
                        }
                    }

                    university.addCourse(course);
                }
                case 2 -> university.showCourses();
                case 3 -> {
                    String id = readText("Enter Course ID: ");
                    Course c = university.findCourse(id);
                    System.out.println(c == null ? "Course not found." : c);
                }
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // ==================== COURSE REGISTRATION ====================

    private static void registerStudent() {
        String studentId = readText("Enter Student ID: ");
        String courseId = readText("Enter Course ID: ");

        university.registerStudent(studentId, courseId);
    }

    // ==================== GRADE MANAGEMENT ====================

    private static void enterMarks() {
        String studentId = readText("Student ID: ");
        String courseId = readText("Course ID: ");
        double marks = readDouble("Enter marks (0-100): ");

        university.enterMarks(studentId, courseId, marks);
    }

    // ==================== FEE MANAGEMENT ====================

    private static void generateFeeReceipt() {
        String studentId = readText("Student ID: ");
        double amount = readDouble("Fee Amount: ");

        Student student = university.findStudent(studentId);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        Thread feeThread = new Thread(
                new FeeTask(student, amount), "Fee-Processing-Thread");

        feeThread.start();

        try {
            feeThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Fee processing interrupted.");
        }
    }

    // ==================== TRANSCRIPT ====================

    private static void generateTranscript() {
        String studentId = readText("Enter Student ID: ");
        Student student = university.findStudent(studentId);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        Thread transcriptThread = new Thread(
                new TranscriptTask(student, university),
                "Transcript-Generation-Thread");

        transcriptThread.start();

        try {
            transcriptThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Transcript generation interrupted.");
        }
    }

    // ==================== INPUT HELPERS ====================

    private static String readText(String message) {
        System.out.print(message);
        return sc.nextLine().trim();
    }

    private static int readInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(readText(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            try {
                return Double.parseDouble(readText(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}

// ==================== ABSTRACT PERSON CLASS ====================

abstract class Person implements Serializable {
    private final String id;
    private String name;
    private String email;

    public Person(String id, String name, String email) {
        if (id.isBlank() || name.isBlank() || email.isBlank()) {
            throw new IllegalArgumentException("Fields cannot be empty.");
        }

        this.id = id;
        this.name = name;
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Name: " + name + " | Email: " + email;
    }
}

// ==================== STUDENT CLASS ====================

class Student extends Person {
    private final int semester;
    private final List<String> registeredCourses = new ArrayList<>();
    private final Map<String, Double> grades = new LinkedHashMap<>();
    private double gpa;

    public Student(String id, String name, String email, int semester) {
        super(id, name, email);

        if (semester < 1 || semester > 12) {
            throw new IllegalArgumentException("Invalid semester.");
        }

        this.semester = semester;
    }

    public int getSemester() {
        return semester;
    }

    public List<String> getRegisteredCourses() {
        return registeredCourses;
    }

    public Map<String, Double> getGrades() {
        return grades;
    }

    public double getGpa() {
        return gpa;
    }

    public void registerCourse(String courseId) {
        if (!registeredCourses.contains(courseId)) {
            registeredCourses.add(courseId);
        }
    }

    public void addGrade(String courseId, double marks) {
        grades.put(courseId, marks);
    }

    public void calculateGpa(University university) {
        double totalPoints = 0;
        int totalCredits = 0;

        for (Map.Entry<String, Double> entry : grades.entrySet()) {
            Course course = university.findCourse(entry.getKey());

            if (course != null) {
                totalPoints += gradePoints(entry.getValue())
                        * course.getCredits();
                totalCredits += course.getCredits();
            }
        }

        gpa = totalCredits == 0 ? 0 : totalPoints / totalCredits;
    }

    private double gradePoints(double marks) {
        if (marks >= 90) return 10.0;
        if (marks >= 80) return 9.0;
        if (marks >= 70) return 8.0;
        if (marks >= 60) return 7.0;
        if (marks >= 50) return 6.0;
        if (marks >= 40) return 5.0;
        return 0.0;
    }

    @Override
    public String toString() {
        return super.toString()
                + " | Semester: " + semester
                + " | GPA: " + String.format("%.2f", gpa)
                + " | Courses: " + registeredCourses;
    }
}

// ==================== FACULTY CLASS ====================

class Faculty extends Person {
    private final String rank;
    private final double salary;
    private final String[] qualifications;

    public Faculty(String id, String name, String email,
                   String rank, double salary, String[] qualifications) {
        super(id, name, email);

        if (salary < 0) {
            throw new IllegalArgumentException("Salary cannot be negative.");
        }

        this.rank = rank;
        this.salary = salary;
        this.qualifications = qualifications.clone();
    }

    @Override
    public String toString() {
        return super.toString()
                + " | Rank: " + rank
                + " | Salary: Rs. " + salary
                + " | Qualifications: "
                + Arrays.toString(qualifications);
    }
}

// ==================== ASSESSMENT INTERFACE ====================

interface Assessable {
    String calculateGrade(double marks);
}

// ==================== COURSE CLASS ====================

class Course implements Assessable, Serializable {
    private final String courseId;
    private final String courseName;
    private final int credits;
    private final int maximumCapacity;
    private final List<String> prerequisites = new ArrayList<>();
    private final List<String> registeredStudents = new ArrayList<>();

    public Course(String courseId, String courseName,
                  int credits, int maximumCapacity) {
        if (courseId.isBlank() || courseName.isBlank()
                || credits <= 0 || maximumCapacity <= 0) {
            throw new IllegalArgumentException("Invalid course details.");
        }

        this.courseId = courseId;
        this.courseName = courseName;
        this.credits = credits;
        this.maximumCapacity = maximumCapacity;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getCredits() {
        return credits;
    }

    public int getMaximumCapacity() {
        return maximumCapacity;
    }

    public List<String> getPrerequisites() {
        return prerequisites;
    }

    public List<String> getRegisteredStudents() {
        return registeredStudents;
    }

    public void addPrerequisite(String id) {
        if (!prerequisites.contains(id)) {
            prerequisites.add(id);
        }
    }

    public void register(String studentId) throws CourseFullException {
        if (registeredStudents.size() >= maximumCapacity) {
            throw new CourseFullException("Course is full.");
        }

        registeredStudents.add(studentId);
    }

    @Override
    public String calculateGrade(double marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException(
                    "Marks must be between 0 and 100.");
        }

        if (marks >= 90) return "O - Outstanding";
        if (marks >= 80) return "A+ - Excellent";
        if (marks >= 70) return "A - Very Good";
        if (marks >= 60) return "B+ - Good";
        if (marks >= 50) return "B - Average";
        if (marks >= 40) return "C - Pass";
        return "F - Fail";
    }

    @Override
    public String toString() {
        return courseId + " | " + courseName
                + " | Credits: " + credits
                + " | Registrations: " + registeredStudents.size()
                + "/" + maximumCapacity
                + " | Prerequisites: " + prerequisites;
    }
}

// ==================== CUSTOM EXCEPTION ====================

class CourseFullException extends Exception {
    public CourseFullException(String message) {
        super(message);
    }
}

// ==================== UNIVERSITY MANAGEMENT ====================

class University implements Serializable {
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, Faculty> faculty = new LinkedHashMap<>();
    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final List<String> payments = new ArrayList<>();

    public void addStudent(Student s) {
        if (students.containsKey(s.getId())) {
            System.out.println("Student ID already exists.");
            return;
        }

        students.put(s.getId(), s);
        Storage.save(this);
        System.out.println("Student added successfully.");
    }

    public void addFaculty(Faculty f) {
        if (faculty.containsKey(f.getId())) {
            System.out.println("Faculty ID already exists.");
            return;
        }

        faculty.put(f.getId(), f);
        Storage.save(this);
        System.out.println("Faculty added successfully.");
    }

    public void addCourse(Course c) {
        if (courses.containsKey(c.getCourseId())) {
            System.out.println("Course ID already exists.");
            return;
        }

        for (String prerequisite : c.getPrerequisites()) {
            if (prerequisite.equals(c.getCourseId())
                    || !courses.containsKey(prerequisite)) {
                System.out.println("Invalid prerequisite: " + prerequisite);
                return;
            }
        }

        courses.put(c.getCourseId(), c);
        Storage.save(this);
        System.out.println("Course added successfully.");
    }

    public Student findStudent(String id) {
        return students.get(id);
    }

    public Faculty findFaculty(String id) {
        return faculty.get(id);
    }

    public Course findCourse(String id) {
        return courses.get(id);
    }

    public void deleteStudent(String id) {
        Student student = students.get(id);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        for (String courseId : student.getRegisteredCourses()) {
            Course course = courses.get(courseId);
            if (course != null) {
                course.getRegisteredStudents().remove(id);
            }
        }

        students.remove(id);
        Storage.save(this);
        System.out.println("Student deleted.");
    }

    public void showStudents() {
        if (students.isEmpty()) {
            System.out.println("No students available.");
            return;
        }

        students.values().forEach(System.out::println);
    }

    public void showFaculty() {
        if (faculty.isEmpty()) {
            System.out.println("No faculty available.");
            return;
        }

        faculty.values().forEach(System.out::println);
    }

    public void showCourses() {
        if (courses.isEmpty()) {
            System.out.println("No courses available.");
            return;
        }

        courses.values().forEach(System.out::println);
    }

    public void registerStudent(String studentId, String courseId) {
        Student student = findStudent(studentId);
        Course course = findCourse(courseId);

        if (student == null || course == null) {
            System.out.println("Student or course not found.");
            return;
        }

        if (student.getRegisteredCourses().contains(courseId)) {
            System.out.println("Student is already registered.");
            return;
        }

        for (String prerequisite : course.getPrerequisites()) {
            if (!student.getGrades().containsKey(prerequisite)
                    || student.getGrades().get(prerequisite) < 40) {
                System.out.println(
                        "Prerequisite not completed: " + prerequisite);
                return;
            }
        }

        try {
            course.register(studentId);
            student.registerCourse(courseId);
            Storage.save(this);
            System.out.println("Course registration successful!");
        } catch (CourseFullException e) {
            System.out.println(e.getMessage());
        }
    }

    public void enterMarks(String studentId, String courseId, double marks) {
        Student student = findStudent(studentId);
        Course course = findCourse(courseId);

        if (student == null || course == null) {
            System.out.println("Student or course not found.");
            return;
        }

        if (!student.getRegisteredCourses().contains(courseId)) {
            System.out.println("Student is not registered for this course.");
            return;
        }

        try {
            String grade = course.calculateGrade(marks);
            student.addGrade(courseId, marks);
            student.calculateGpa(this);

            Storage.save(this);

            System.out.println("Grade: " + grade);
            System.out.printf("Updated GPA: %.2f%n", student.getGpa());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void addPayment(String receipt) {
        payments.add(receipt);
        Storage.save(this);
    }

    public void showStatistics() {
        System.out.println("\n========== UNIVERSITY STATISTICS ==========");
        System.out.println("Total Students: " + students.size());
        System.out.println("Total Faculty: " + faculty.size());
        System.out.println("Total Courses: " + courses.size());

        int registrations = 0;
        for (Course course : courses.values()) {
            registrations += course.getRegisteredStudents().size();
        }

        System.out.println("Total Registrations: " + registrations);
        System.out.println("Total Fee Receipts: " + payments.size());
        System.out.println("===========================================");
    }

    public Collection<Course> getAllCourses() {
        return courses.values();
    }
}

// ==================== FEE PROCESSING THREAD ====================

class FeeTask implements Runnable {
    private final Student student;
    private final double amount;

    public FeeTask(Student student, double amount) {
        this.student = student;
        this.amount = amount;
    }

    @Override
    public void run() {
        if (amount <= 0) {
            System.out.println("Fee amount must be positive.");
            return;
        }

        String receiptNumber = "FEE-" + System.currentTimeMillis();
        String date = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        String receipt = "\n========== FEE RECEIPT ==========\n"
                + "Receipt Number: " + receiptNumber + "\n"
                + "Student ID: " + student.getId() + "\n"
                + "Student Name: " + student.getName() + "\n"
                + "Amount Paid: Rs. " + amount + "\n"
                + "Status: PAID (SIMULATED)\n"
                + "Date: " + date + "\n"
                + "================================";

        System.out.println(receipt);
        UniversityHolder.savePayment(receipt);
    }
}

// ==================== TRANSCRIPT THREAD ====================

class TranscriptTask implements Runnable {
    private final Student student;
    private final University university;

    public TranscriptTask(Student student, University university) {
        this.student = student;
        this.university = university;
    }

    @Override
    public void run() {
        System.out.println("\n========== STUDENT TRANSCRIPT ==========");
        System.out.println("Student ID: " + student.getId());
        System.out.println("Student Name: " + student.getName());
        System.out.println("Semester: " + student.getSemester());
        System.out.println("----------------------------------------");

        for (String courseId : student.getRegisteredCourses()) {
            Course course = university.findCourse(courseId);

            if (course != null) {
                Double marks = student.getGrades().get(courseId);

                System.out.println("Course: " + course.getCourseName());
                System.out.println("Course ID: " + courseId);
                System.out.println("Credits: " + course.getCredits());

                if (marks == null) {
                    System.out.println("Marks: Not entered");
                } else {
                    System.out.println("Marks: " + marks);
                    System.out.println("Grade: "
                            + course.calculateGrade(marks));
                }

                System.out.println("----------------------------------------");
            }
        }

        System.out.printf("Overall GPA: %.2f%n", student.getGpa());
        System.out.println("========================================");
    }
}

// ==================== PAYMENT HELPER ====================

class UniversityHolder {
    private static University university;

    public static void setUniversity(University u) {
        university = u;
    }

    public static void savePayment(String receipt) {
        if (university != null) {
            university.addPayment(receipt);
        }
    }
}

// ==================== FILE STORAGE ====================

class Storage {

    public static University load() {
        File file = new File("university_data.ser");

        if (!file.exists()) {
            University newUniversity = new University();
            UniversityHolder.setUniversity(newUniversity);
            return newUniversity;
        }

        try (ObjectInputStream input =
                     new ObjectInputStream(new FileInputStream(file))) {

            University university = (University) input.readObject();
            UniversityHolder.setUniversity(university);

            System.out.println("Previous university data loaded.");
            return university;

        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.out.println("Could not load saved data: " + e.getMessage());
            University newUniversity = new University();
            UniversityHolder.setUniversity(newUniversity);
            return newUniversity;
        }
    }

    public static void save(University university) {
        try (ObjectOutputStream output =
                     new ObjectOutputStream(
                             new FileOutputStream("university_data.ser"))) {

            output.writeObject(university);
            UniversityHolder.setUniversity(university);
            System.out.println("Data saved successfully.");

        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
