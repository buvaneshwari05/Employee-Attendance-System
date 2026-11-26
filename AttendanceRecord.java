import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class AttendanceRecord {
    private int employeeId;
    private LocalDate date;
    private LocalTime inTime;
    private LocalTime outTime;

    public AttendanceRecord(int employeeId, LocalDate date, LocalTime inTime) {
        this.employeeId = employeeId;
        this.date = date;
        this.inTime = inTime;
    }

    public void markOut(LocalTime outTime) {
        this.outTime = outTime;
    }

    public double getWorkingHours() {
        if (outTime == null) {
            return 0;
        }
        Duration d = Duration.between(inTime, outTime);
        return d.toMinutes() / 60.0;
    }

    public int getEmployeeId() { return employeeId; }
    public LocalDate getDate() { return date; }
    public LocalTime getInTime() { return inTime; }
    public LocalTime getOutTime() { return outTime; }
}