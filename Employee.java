public class Employee{
    private int id;
    private String name;
    private String department;

    public Employee(int id, String name, String department){
        this.id = id;
        this.name = name;
        this.department = department;
    }

    public int getid(){
        return id;
    }
    public String getname(){
        return name;
    }
    public String getDepartment(){
        return department;
    }
}