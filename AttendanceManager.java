import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class AttendanceManager {
    private ArrayList<Employee> employees = new ArrayList<>();
    private ArrayList<AttendanceRecord> records = new ArrayList<>();

    public void addEmployee(Employee e) {
        if (findEmployee(e.getid()) != null) {
            System.out.println("ID already exists. Use a different ID.");
            return;
        }
        employees.add(e);
        saveData();
        System.out.println("Employee added: " + e.getname());
    }

    public Employee findEmployee(int id) {
        for (Employee e : employees) {
            if (e.getid() == id) {
                return e;
            }
        }
        return null;
    }

    public void markIn(int id) {
        if (findEmployee(id) == null) {
            System.out.println("Employee not found.");
            return;
        }
        records.add(new AttendanceRecord(id, LocalDate.now(), LocalTime.now()));
        saveData();
        System.out.println("In-time marked for ID " + id);
    }

    public void markOut(int id) {
        for (int i = records.size() - 1; i >= 0; i--) {
            AttendanceRecord r = records.get(i);
            if (r.getEmployeeId() == id && r.getOutTime() == null) {
                r.markOut(LocalTime.now());
                saveData();
                System.out.println("Out-time marked for ID " + id);
                return;
            }
        }
        System.out.println("No open attendance found for ID " + id);
    }

    public ArrayList<Employee> getEmployees() { return employees; }

    public ArrayList<AttendanceRecord> getRecords() { return records; }

    public boolean hasOpenRecord(int id) {
        for (AttendanceRecord r : records) {
            if (r.getEmployeeId() == id && r.getOutTime() == null) {
                return true;
            }
        }
        return false;
    }

    public void printReport() {
        System.out.println("---- Attendance Report ----");
        for (AttendanceRecord r : records) {
            Employee e = findEmployee(r.getEmployeeId());
            String out = (r.getOutTime() == null) ? "-" : r.getOutTime().withNano(0).toString();
            System.out.printf("%s | %s | In: %s | Out: %s | Hours: %.2f%n",
                    e.getname(), r.getDate(), r.getInTime().withNano(0), out, r.getWorkingHours());
        }
    }

    public void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("employees.txt"))) {
            for (Employee e : employees) {
                pw.println(e.getid() + "," + e.getname() + "," + e.getDepartment());
            }
        } catch (IOException ex) {
            System.out.println("Could not save employees: " + ex.getMessage());
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter("records.txt"))) {
            for (AttendanceRecord r : records) {
                String out = (r.getOutTime() == null) ? "-" : r.getOutTime().toString();
                pw.println(r.getEmployeeId() + "," + r.getDate() + "," + r.getInTime() + "," + out);
            }
        } catch (IOException ex) {
            System.out.println("Could not save records: " + ex.getMessage());
        }
    }

    public void loadData() {
        File ef = new File("employees.txt");
        if (ef.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(ef))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] p = line.split(",");
                    employees.add(new Employee(Integer.parseInt(p[0]), p[1], p[2]));
                }
            } catch (IOException | NumberFormatException ex) {
                System.out.println("Could not load employees: " + ex.getMessage());
            }
        }

        File rf = new File("records.txt");
        if (rf.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(rf))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] p = line.split(",");
                    AttendanceRecord r = new AttendanceRecord(
                            Integer.parseInt(p[0]), LocalDate.parse(p[1]), LocalTime.parse(p[2]));
                    if (!p[3].equals("-")) {
                        r.markOut(LocalTime.parse(p[3]));
                    }
                    records.add(r);
                }
            } catch (IOException | RuntimeException ex) {
                System.out.println("Could not load records: " + ex.getMessage());
            }
        }
    }
}
