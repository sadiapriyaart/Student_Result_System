import java.util.*;
import java.sql.*;

public class StudentManagementSystem {
    
    private static String[] studentNames = new String[100];
    private static HashMap<Integer, Integer[]> studentMarks = new HashMap<>();
    
    private static final String URL = "jdbc:mysql://localhost:3306/student_management";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    
    private static Connection conn = null;
    
    public static void initializeConnection() {
        try {
            System.out.println("🔍 Debug Info:");
            System.out.println("   Java Version: " + System.getProperty("java.version"));
            System.out.println("   Classpath: " + System.getProperty("java.class.path"));
            
            System.out.println("\n🔍 Loading MySQL Driver...");
            
            // Try multiple driver names
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                System.out.println("✓ Driver loaded: com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e1) {
                System.out.println("❌ Driver com.mysql.cj.jdbc.Driver not found, trying alternative...");
                try {
                    Class.forName("com.mysql.jdbc.Driver");
                    System.out.println("✓ Driver loaded: com.mysql.jdbc.Driver");
                } catch (ClassNotFoundException e2) {
                    System.out.println("❌ Neither driver found!");
                    throw e2;
                }
            }
            
            System.out.println("🔍 Connecting to database...");
            System.out.println("   URL: " + URL);
            System.out.println("   User: " + USER);
            
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✓ Database connected successfully!");
            
        } catch (ClassNotFoundException e) {
            System.out.println("❌ MySQL Driver not found!");
            System.out.println("   Error: " + e.getMessage());
            System.out.println("   Make sure mysql-connector-j-9.0.0.jar is in lib folder!");
        } catch (SQLException e) {
            System.out.println("❌ Connection failed!");
            System.out.println("   Error: " + e.getMessage());
            System.out.println("   Check if XAMPP MySQL is running!");
            System.out.println("   Check if database 'student_management' exists!");
        }
    }
    
    public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("✓ Connection closed");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error closing connection: " + e.getMessage());
        }
    }
    
    public static void addStudent(int id, String name, int math, int english, int science) {
        if (id > 99 || id < 1) {
            System.out.println("❌ Invalid ID!");
            return;
        }
        
        studentNames[id] = name;
        Integer[] marks = {math, english, science};
        studentMarks.put(id, marks);
        System.out.println("✓ " + name + " added");
    }
    
    public static int calculateTotal(Integer[] marks) {
        return marks[0] + marks[1] + marks[2];
    }
    
    public static String assignGrade(int total) {
        if (total >= 270) return "A";
        else if (total >= 240) return "B";
        else if (total >= 210) return "C";
        else if (total >= 180) return "D";
        else return "F";
    }
    
    public static void insertIntoDB() {
        if (conn == null) {
            System.out.println("❌ Database not connected!");
            return;
        }
        
        try {
            String sql = "INSERT INTO students (id, name, math_marks, english_marks, science_marks, total_marks, grade) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            int count = 0;
            for (Integer id : studentMarks.keySet()) {
                String name = studentNames[id];
                if (name == null) continue;
                
                Integer[] marks = studentMarks.get(id);
                int total = calculateTotal(marks);
                String grade = assignGrade(total);
                
                pstmt.setInt(1, id);
                pstmt.setString(2, name);
                pstmt.setInt(3, marks[0]);
                pstmt.setInt(4, marks[1]);
                pstmt.setInt(5, marks[2]);
                pstmt.setInt(6, total);
                pstmt.setString(7, grade);
                
                pstmt.executeUpdate();
                count++;
            }
            
            System.out.println("✓ " + count + " records inserted successfully!");
            pstmt.close();
            
        } catch (SQLException e) {
            System.out.println("❌ Error inserting data: " + e.getMessage());
        }
    }
    
    public static void displayAllRecords() {
        if (conn == null) {
            System.out.println("❌ Database not connected!");
            return;
        }
        
        try {
            String sql = "SELECT * FROM students";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("\n========== STUDENT RECORDS ==========");
            System.out.println(String.format("%-5s %-20s %-8s %-10s %-10s %-8s %-8s", 
                "ID", "Name", "Math", "English", "Science", "Total", "Grade"));
            System.out.println("=====================================");
            
            int count = 0;
            while (rs.next()) {
                System.out.println(String.format("%-5d %-20s %-8d %-10d %-10d %-8d %-8s",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("math_marks"),
                    rs.getInt("english_marks"),
                    rs.getInt("science_marks"),
                    rs.getInt("total_marks"),
                    rs.getString("grade")));
                count++;
            }
            
            System.out.println("=====================================");
            System.out.println("Total records: " + count);
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("❌ Error retrieving data: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        System.out.println("========== STUDENT MANAGEMENT SYSTEM ==========\n");
        
        initializeConnection();
        
        System.out.println("\n======== Adding Students ========");
        addStudent(1, "Ahmed Khan", 85, 90, 88);
        addStudent(2, "Fatima Begum", 78, 82, 80);
        addStudent(3, "Karim Hasan", 92, 88, 91);
        addStudent(4, "Nasrin Akter", 70, 75, 72);
        addStudent(5, "Roni Ahmed", 88, 85, 89);
        
        System.out.println("\n======== Inserting into Database ========");
        insertIntoDB();
        
        System.out.println("\n======== Displaying Records ========");
        displayAllRecords();
        
        closeConnection();
        
        System.out.println("\n========== PROGRAM COMPLETED ==========");
    }
}