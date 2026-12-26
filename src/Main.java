import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static University uni;

    public static void main(String[] args) {
        uni = Storage.load();
        System.out.println("=== SMART UNIVERSITY MANAGEMENT SYSTEM ===");
        while (true) {
            System.out.println("\n1.Add Student  2.View Students  3.Delete Student");
            System.out.println("4.Add Faculty  5.View Faculty   6.Add Course  7.View Courses");
            System.out.println("8.Register Course  9.Enter Marks  10.Fee Receipt  11.Transcript  12.Stats  0.Exit");
            int ch = readInt("Choice: ");
            try {
                switch (ch) {
                    case 1 -> uni.addStudent(new Student(read("ID: "), read("Name: "), read("Email: "), readInt("Sem: ")));
                    case 2 -> uni.showStudents();
                    case 3 -> uni.deleteStudent(read("Student ID: "));
                    case 4 -> uni.addFaculty(new Faculty(read("ID: "), read("Name: "), read("Email: "),
                            read("Rank: "), readDouble("Salary: "), read("Qualifications (comma-sep): ").split("\\s*,\\s*")));
                    case 5 -> uni.showFaculty();
                    case 6 -> {
                        Course c = new Course(read("Course ID: "), read("Name: "), readInt("Credits: "), readInt("Capacity: "));
                        String pre = read("Prerequisites (comma-sep or -): ");
                        if (!pre.equals("-")) {
                            for (String p : pre.split("\\s*,\\s*")) {
                                c.addPrerequisite(p);
                            }
                        }
                        uni.addCourse(c);
                    }
                    case 7 -> uni.showCourses();
                    case 8 -> uni.registerStudent(read("Student ID: "), read("Course ID: "));
                    case 9 -> uni.enterMarks(read("Student ID: "), read("Course ID: "), readDouble("Marks (0-100): "));
                    case 10 -> runThread(new FeeTask(uni.findStudent(read("Student ID: ")), readDouble("Fee Amount: ")));
                    case 11 -> runThread(new TranscriptTask(uni.findStudent(read("Student ID: ")), uni));
                    case 12 -> uni.showStatistics();
                    case 0 -> {
                        Storage.save(uni);
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void runThread(Runnable task) throws InterruptedException {
        Thread t = new Thread(task);
        t.start();
        t.join();
    }

    private static String read(String msg) {
        System.out.print(msg);
        return sc.nextLine().trim();
    }

    private static int readInt(String msg) {
        while (true) {
            try {
                return Integer.parseInt(read(msg));
            } catch (Exception e) {
                System.out.println("Invalid integer.");
            }
        }
    }

    private static double readDouble(String msg) {
        while (true) {
            try {
                return Double.parseDouble(read(msg));
            } catch (Exception e) {
                System.out.println("Invalid number.");
            }
        }
    }
}

abstract class Person implements Serializable {
    private final String id, name, email;

    public Person(String id, String name, String email) {
        if (id.isBlank() || name.isBlank() || email.isBlank()) {
            throw new IllegalArgumentException("Fields cannot be empty.");
        }
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return "ID: " + id + " | Name: " + name + " | Email: " + email;
    }
}

class Student extends Person {
    private final int semester;
    private final List<String> courses = new ArrayList<>();
    private final Map<String, Double> grades = new LinkedHashMap<>();
    private double gpa;

    public Student(String id, String name, String email, int semester) {
        super(id, name, email);
        if (semester < 1 || semester > 12) {
            throw new IllegalArgumentException("Invalid semester.");
        }
        this.semester = semester;
    }

    public int getSemester() { return semester; }
    public List<String> getCourses() { return courses; }
    public Map<String, Double> getGrades() { return grades; }
    public double getGpa() { return gpa; }

    public void calculateGpa(University uni) {
        double pts = 0;
        int creds = 0;
        for (Map.Entry<String, Double> e : grades.entrySet()) {
            Course c = uni.findCourse(e.getKey());
            if (c != null) {
                double m = e.getValue();
                double gp = m >= 90 ? 10 : m >= 80 ? 9 : m >= 70 ? 8 : m >= 60 ? 7 : m >= 50 ? 6 : m >= 40 ? 5 : 0;
                pts += gp * c.getCredits();
                creds += c.getCredits();
            }
        }
        gpa = creds == 0 ? 0 : pts / creds;
    }

    @Override
    public String toString() {
        return super.toString() + " | Sem: " + semester + " | GPA: " + String.format("%.2f", gpa) + " | Courses: " + courses;
    }
}

class Faculty extends Person {
    private final String rank;
    private final double salary;
    private final String[] qualifications;

    public Faculty(String id, String name, String email, String rank, double salary, String[] quals) {
        super(id, name, email);
        if (salary < 0) {
            throw new IllegalArgumentException("Negative salary.");
        }
        this.rank = rank;
        this.salary = salary;
        this.qualifications = quals.clone();
    }

    @Override
    public String toString() {
        return super.toString() + " | Rank: " + rank + " | Salary: Rs." + salary + " | Quals: " + Arrays.toString(qualifications);
    }
}

interface Assessable {
    String calculateGrade(double marks);
}

class Course implements Assessable, Serializable {
    private final String id, name;
    private final int credits, capacity;
    private final List<String> prereqs = new ArrayList<>();
    private final List<String> enrolled = new ArrayList<>();

    public Course(String id, String name, int credits, int capacity) {
        if (id.isBlank() || name.isBlank() || credits <= 0 || capacity <= 0) {
            throw new IllegalArgumentException("Invalid course.");
        }
        this.id = id;
        this.name = name;
        this.credits = credits;
        this.capacity = capacity;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getCredits() { return credits; }
    public List<String> getPrereqs() { return prereqs; }
    public List<String> getEnrolled() { return enrolled; }
    public void addPrerequisite(String p) { if (!prereqs.contains(p)) prereqs.add(p); }

    public void register(String studentId) throws CourseFullException {
        if (enrolled.size() >= capacity) {
            throw new CourseFullException("Course " + id + " is full.");
        }
        enrolled.add(studentId);
    }

    @Override
    public String calculateGrade(double m) {
        if (m < 0 || m > 100) {
            throw new IllegalArgumentException("Marks must be 0-100.");
        }
        return m >= 90 ? "O" : m >= 80 ? "A+" : m >= 70 ? "A" : m >= 60 ? "B+" : m >= 50 ? "B" : m >= 40 ? "C" : "F";
    }

    @Override
    public String toString() {
        return id + " | " + name + " | Credits: " + credits + " | Seats: " + enrolled.size() + "/" + capacity + " | Prereqs: " + prereqs;
    }
}

class CourseFullException extends Exception {
    public CourseFullException(String msg) { super(msg); }
}

class University implements Serializable {
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, Faculty> faculty = new LinkedHashMap<>();
    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final List<String> payments = new ArrayList<>();

    public void addStudent(Student s) {
        if (students.putIfAbsent(s.getId(), s) != null) {
            System.out.println("Student ID exists.");
        } else {
            Storage.save(this);
            System.out.println("Student added.");
        }
    }

    public void addFaculty(Faculty f) {
        if (faculty.putIfAbsent(f.getId(), f) != null) {
            System.out.println("Faculty ID exists.");
        } else {
            Storage.save(this);
            System.out.println("Faculty added.");
        }
    }

    public void addCourse(Course c) {
        if (courses.containsKey(c.getId())) {
            System.out.println("Course ID exists.");
            return;
        }
        for (String p : c.getPrereqs()) {
            if (p.equals(c.getId()) || !courses.containsKey(p)) {
                System.out.println("Invalid prerequisite: " + p);
                return;
            }
        }
        courses.put(c.getId(), c);
        Storage.save(this);
        System.out.println("Course added.");
    }

    public Student findStudent(String id) { return students.get(id); }
    public Course findCourse(String id) { return courses.get(id); }

    public void deleteStudent(String id) {
        Student s = students.remove(id);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        for (String cid : s.getCourses()) {
            if (courses.containsKey(cid)) {
                courses.get(cid).getEnrolled().remove(id);
            }
        }
        Storage.save(this);
        System.out.println("Student deleted.");
    }
    public void showStudents() {
        if (students.isEmpty()) System.out.println("No students.");
        else students.values().forEach(System.out::println);
    }
    public void showFaculty() {
        if (faculty.isEmpty()) System.out.println("No faculty.");
        else faculty.values().forEach(System.out::println);
    }
    public void showCourses() {
        if (courses.isEmpty()) System.out.println("No courses.");
        else courses.values().forEach(System.out::println);
    }
    public void registerStudent(String sid, String cid) throws CourseFullException {
        Student s = findStudent(sid);
        Course c = findCourse(cid);
        if (s == null || c == null) {
            System.out.println("Student or course not found.");
            return;
        }
        if (s.getCourses().contains(cid)) {
            System.out.println("Already registered.");
            return;
        }
        for (String p : c.getPrereqs()) {
            if (s.getGrades().getOrDefault(p, -1.0) < 40) {
                System.out.println("Prerequisite not met: " + p);
                return;
            }
        }
        c.register(sid);
        s.getCourses().add(cid);
        Storage.save(this);
        System.out.println("Registration successful!");
    }
    public void enterMarks(String sid, String cid, double marks) {
        Student s = findStudent(sid);
        Course c = findCourse(cid);
        if (s == null || c == null || !s.getCourses().contains(cid)) {
            System.out.println("Invalid student/course registration.");
            return;
        }
        String grade = c.calculateGrade(marks);
        s.getGrades().put(cid, marks);
        s.calculateGpa(this);
        Storage.save(this);
        System.out.printf("Grade: %s | Updated GPA: %.2f%n", grade, s.getGpa());
    }
    public void addPayment(String r) {
        payments.add(r);
        Storage.save(this);
    }
    public void showStatistics() {
        int reg = courses.values().stream().mapToInt(c -> c.getEnrolled().size()).sum();
        System.out.printf("Stats -> Students: %d | Faculty: %d | Courses: %d | Registrations: %d | Receipts: %d%n",
                students.size(), faculty.size(), courses.size(), reg, payments.size());
    }
}
class FeeTask implements Runnable {
    private final Student s;
    private final double amt;
    public FeeTask(Student s, double amt) {
        this.s = s;
        this.amt = amt;
    }
    @Override
    public void run() {
        if (s == null || amt <= 0) {
            System.out.println("Invalid student or amount.");
            return;
        }
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        String receipt = new StringBuilder("\n--- FEE RECEIPT ---\nReceipt: FEE-")
                .append(System.currentTimeMillis())
                .append("\nStudent: ").append(s.getId()).append(" - ").append(s.getName())
                .append("\nAmount: Rs.").append(amt).append(" | Status: PAID | Date: ").append(time)
                .toString();
        System.out.println(receipt);
        if (Storage.activeUni != null) {
            Storage.activeUni.addPayment(receipt);
        }
    }
}
class TranscriptTask implements Runnable {
    private final Student s;
    private final University uni;
    public TranscriptTask(Student s, University uni) {
        this.s = s;
        this.uni = uni;
    }
    @Override
    public void run() {
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        StringBuilder sb = new StringBuilder("\n--- STUDENT TRANSCRIPT ---\n")
                .append(s.getId()).append(" | ").append(s.getName()).append(" | Sem: ").append(s.getSemester()).append("\n");
        for (String cid : s.getCourses()) {
            Course c = uni.findCourse(cid);
            if (c != null) {
                Double m = s.getGrades().get(cid);
                sb.append(cid).append(" (").append(c.getName()).append(", ").append(c.getCredits()).append(" cr): ")
                        .append(m == null ? "Pending" : m + " [" + c.calculateGrade(m) + "]").append("\n");
            }
        }
        sb.append(String.format("Overall GPA: %.2f%n------------------------", s.getGpa()));
        System.out.println(sb);
    }
}
class Storage {
    static University activeUni;
    public static University load() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("university_data.ser"))) {
            return activeUni = (University) in.readObject();
        } catch (Exception e) {
            return activeUni = new University();
        }
    }
    public static void save(University u) {
        activeUni = u;
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("university_data.ser"))) {
            out.writeObject(u);
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }
}