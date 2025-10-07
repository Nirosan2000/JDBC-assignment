
package ocms;

public class Course {
    private String code;
    private String name;
    private String duration;
    private double price;
    private int students;

    public Course(String code, String name, String duration, double price, int students) {
        this.code = code;
        this.name = name;
        this.duration = duration;
        this.price = price;
        this.students = students;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDuration() { return duration; }
    public double getPrice() { return price; }
    public int getStudents() { return students; }

    public void setName(String name) { this.name = name; }
    public void setDuration(String duration) { this.duration = duration; }
    public void setPrice(double price) { this.price = price; }
    public void setStudents(int students) { this.students = students; }

    @Override
    public String toString() {
        return String.format("%-8s  %-22s  %-10s  %-10.2f  %-8d",
                code, name, duration, price, students);
    }
}
