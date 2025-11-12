import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

// Student class (same as before)
class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    String eduid, studentId, name, address, parentNames, parentPhone, parentEmail;
    LocalDate birthdate;
    int grade;
    String gender, accommodations, readingLevel;
    boolean withdrawn;

    public Student(String eduid, String studentId, LocalDate birthdate, String name, String address,
                   String parentNames, String parentPhone, String parentEmail, int grade,
                   String gender, String accommodations, String readingLevel) {
        this.eduid = eduid;
        this.studentId = studentId;
        this.birthdate = birthdate;
        this.name = name;
        this.address = address;
        this.parentNames = parentNames;
        this.parentPhone = parentPhone;
        this.parentEmail = parentEmail;
        this.grade = grade;
        this.gender = gender;
        this.accommodations = accommodations;
        this.readingLevel = readingLevel;
        this.withdrawn = false;
    }

    public void advanceGrade() {
        if (grade < 12) grade++;
    }

    public void withdraw() {
        withdrawn = true;
    }

    public int getAge() {
        return Period.between(birthdate, LocalDate.now()).getYears();
    }

    public String display() {
        return String.format("""
            Name: %s
            EDUID: %s
            Student ID: %s
            Age: %d
            Birthdate: %s
            Address: %s
            Parent Names: %s
            Parent Phone: %s
            Parent Email: %s
            Grade: %d
            Gender: %s
            Accommodations: %s
            Reading Level: %s
            Withdrawn: %s
            -----------------------------
            """, name, eduid, studentId, getAge(), birthdate, address, parentNames, parentPhone,
                parentEmail, grade, gender, accommodations, readingLevel, withdrawn);
    }
}

// Main GUI class
public class StudentManagementGUI {
    static final String FILE_NAME = "student.info";
    static final String ADMIN_PASSWORD = "ADMIN123";
    static List<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        loadStudents();
        SwingUtilities.invokeLater(StudentManagementGUI::createMainMenu);
    }

    static void createMainMenu() {
        JFrame frame = new JFrame("Student Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);

        JButton dataInputBtn = new JButton("Data Input Mode");
        JButton endUserBtn = new JButton("End User Mode");
        JButton adminBtn = new JButton("Admin Mode");

        dataInputBtn.addActionListener(e -> showDataInputForm());
        endUserBtn.addActionListener(e -> showStudentViewer(false));
        adminBtn.addActionListener(e -> showAdminLogin());

        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.add(dataInputBtn);
        panel.add(endUserBtn);
        panel.add(adminBtn);

        frame.add(panel);
        frame.setVisible(true);
    }

    static void showDataInputForm() {
        JFrame frame = new JFrame("Add Student");
        frame.setSize(500, 600);
        JPanel panel = new JPanel(new GridLayout(14, 2));

        JTextField eduid = new JTextField();
        JTextField studentId = new JTextField();
        JTextField birthdate = new JTextField("yyyy-MM-dd");
        JTextField name = new JTextField();
        JTextField address = new JTextField();
        JTextField parentNames = new JTextField();
        JTextField parentPhone = new JTextField();
        JTextField parentEmail = new JTextField();
        JTextField grade = new JTextField();
        JTextField gender = new JTextField();
        JTextField accommodations = new JTextField();
        JTextField readingLevel = new JTextField();

        panel.add(new JLabel("EDUID (9 digits):")); panel.add(eduid);
        panel.add(new JLabel("Student ID:")); panel.add(studentId);
        panel.add(new JLabel("Birthdate:")); panel.add(birthdate);
        panel.add(new JLabel("Name:")); panel.add(name);
        panel.add(new JLabel("Address:")); panel.add(address);
        panel.add(new JLabel("Parent Names:")); panel.add(parentNames);
        panel.add(new JLabel("Parent Phone:")); panel.add(parentPhone);
        panel.add(new JLabel("Parent Email:")); panel.add(parentEmail);
        panel.add(new JLabel("Grade (1-12):")); panel.add(grade);
        panel.add(new JLabel("Gender:")); panel.add(gender);
        panel.add(new JLabel("Accommodations:")); panel.add(accommodations);
        panel.add(new JLabel("Reading Level:")); panel.add(readingLevel);

        JButton submit = new JButton("Submit");
        panel.add(submit);

        submit.addActionListener(e -> {
            try {
                if (!eduid.getText().matches("\\d{9}")) throw new Exception("Invalid EDUID");
                LocalDate dob = LocalDate.parse(birthdate.getText());
                int age = Period.between(dob, LocalDate.now()).getYears();
                if (age < 5 || age > 21) throw new Exception("Age must be 5–21");

                Student s = new Student(eduid.getText(), studentId.getText(), dob, name.getText(),
                        address.getText(), parentNames.getText(), parentPhone.getText(),
                        parentEmail.getText(), Integer.parseInt(grade.getText()), gender.getText(),
                        accommodations.getText(), readingLevel.getText());

                students.add(s);
                saveStudents();
                JOptionPane.showMessageDialog(frame, "Student added.");
                frame.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });

        frame.add(panel);
        frame.setVisible(true);
    }

    static void showStudentViewer(boolean editable) {
        JFrame frame = new JFrame(editable ? "Admin View" : "End User View");
        frame.setSize(600, 600);
        JTextArea area = new JTextArea();
        area.setEditable(false);

        for (int i = 0; i < students.size(); i++) {
            area.append("[" + i + "]\n" + students.get(i).display());
        }

        frame.add(new JScrollPane(area), BorderLayout.CENTER);

        if (editable) {
            JPanel adminPanel = new JPanel();
            JTextField indexField = new JTextField(5);
            JButton advanceBtn = new JButton("Advance Grade");
            JButton withdrawBtn = new JButton("Withdraw");

            advanceBtn.addActionListener(e -> {
                int idx = Integer.parseInt(indexField.getText());
                students.get(idx).advanceGrade();
                saveStudents();
                area.setText("");
                for (Student s : students) area.append(s.display());
            });

            withdrawBtn.addActionListener(e -> {
                int idx = Integer.parseInt(indexField.getText());
                students.get(idx).withdraw();
                saveStudents();
                area.setText("");
                for (Student s : students) area.append(s.display());
            });

            adminPanel.add(new JLabel("Student #:"));
            adminPanel.add(indexField);
            adminPanel.add(advanceBtn);
            adminPanel.add(withdrawBtn);
            frame.add(adminPanel, BorderLayout.SOUTH);
        }

        frame.setVisible(true);
    }

    static void showAdminLogin() {
        String password = JOptionPane.showInputDialog("Enter Admin Password:");
        if (ADMIN_PASSWORD.equals(password)) {
            showStudentViewer(true);
        } else {
            JOptionPane.showMessageDialog(null, "Incorrect password.");
        }
    }

    static void loadStudents() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            int result = JOptionPane.showConfirmDialog(null, "No student.info file found. Create one?", "File Missing", JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) saveStudents();
            else System.exit(0);
        } else {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                students = (List<Student>) ois.readObject();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error loading student data.");
            }
        }
    }

    static void saveStudents() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(students);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving student data.");
        }
    }
}