import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AttendanceManager m = new AttendanceManager();
        m.loadData();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Add Employee");
            System.out.println("2. Mark In");
            System.out.println("3. Mark Out");
            System.out.println("4. Report");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            String choice = sc.nextLine();

            try {
                if (choice.equals("1")) {
                    System.out.print("ID: ");
                    int id = Integer.parseInt(sc.nextLine());
                    System.out.print("Name: ");
                    String name = sc.nextLine();
                    System.out.print("Department: ");
                    String dept = sc.nextLine();
                    m.addEmployee(new Employee(id, name, dept));
                } else if (choice.equals("2")) {
                    System.out.print("Employee ID: ");
                    m.markIn(Integer.parseInt(sc.nextLine()));
                } else if (choice.equals("3")) {
                    System.out.print("Employee ID: ");
                    m.markOut(Integer.parseInt(sc.nextLine()));
                } else if (choice.equals("4")) {
                    m.printReport();
                } else if (choice.equals("5")) {
                    System.out.println("Bye!");
                    break;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a number for ID.");
            }
        }
        sc.close();
    }
}