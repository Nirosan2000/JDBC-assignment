

package ocms;
import java.util.List;
import java.util.Scanner;

public class Ocms {

    private static final Scanner in = new Scanner(System.in);
    private static final CoureDAO dao = new CoureDAO();
    
    public static void main(String[] args) {
    System.out.println("=== Online Course Management System (Console) ===");
        dao.createTableIfNotExists();
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> addNewCourse();
                case 2 -> joinCourse();
                case 3 -> viewCourseList();
                case 4 -> { 
                    running = false; 
                    System.out.println("Goodbye!"); 
                }
                // Extra features:
                case 5 -> deleteCourse();
                case 6 -> editCourse();
                case 7 -> sortAndView();
                default -> System.out.println("Invalid option. Please try again.");
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("\nMain Menu");
        System.out.println("1) Add New Course");
        System.out.println("2) Join a Course");
        System.out.println("3) View Course List");
        System.out.println("4) Exit");
        System.out.println("-- Extra --");
        System.out.println("5) Delete a Course");
        System.out.println("6) Edit a Course (price/duration)");
        System.out.println("7) Sort Courses (by students or price)");
    }

    private static void addNewCourse() {
        System.out.println("\n-- Add New Course --");
        String name = readLine("Course name: ");
        String duration = readLine("Duration (e.g., 3 months): ");
        double price = readDouble("Price (e.g., 15000): ");

        Course c = dao.addCourse(name, duration, price);
        if (c != null) {
            System.out.printf("✅ Added: %s (%s) | Duration: %s | Price: %.2f | Students: %d%n",
                    c.getName(), c.getCode(), c.getDuration(), c.getPrice(), c.getStudents());
        } else {
            System.out.println("❌ Failed to add course.");
        }
    }

    private static void joinCourse() {
        System.out.println("\n-- Join a Course --");
        String query = readLine("Search by course code (e.g., NEX001) or part of name: ");
        Course byCode = dao.findByCode(query.toUpperCase().trim());
        Course target = null;

        if (byCode != null) {
            target = byCode;
        } else {
            List<Course> matches = dao.searchByName(query);
            if (matches.isEmpty()) {
                System.out.println("No matching courses found.");
                return;
            }
            System.out.println("Matching courses:");
            printHeader();
            for (Course c : matches) {
                System.out.println(c);
            }
            String chosen = readLine("Enter the Course Code to join (or press Enter to cancel): ").trim();
            if (chosen.isEmpty()) return;
            target = dao.findByCode(chosen.toUpperCase());
        }

        if (target == null) {
            System.out.println("Course not found.");
            return;
        }

        System.out.println("\nCourse found:");
        printHeader();
        System.out.println(target);
        System.out.println("\n1) Join");
        System.out.println("2) Back");
        int opt = readInt("Choose: ");
        if (opt == 1) {
            if (dao.incrementStudents(target.getCode())) {
                System.out.println("🎉 Successfully joined the course!");
                Course refreshed = dao.findByCode(target.getCode());
                System.out.println("Updated details:");
                printHeader();
                System.out.println(refreshed);
            } else {
                System.out.println("❌ Could not join. Please try again.");
            }
        } else {
            System.out.println("Back to main menu.");
        }
    }

    private static void viewCourseList() {
        System.out.println("\n-- Course List --");
        List<Course> list = dao.listAll("name", "ASC");
        if (list.isEmpty()) {
            System.out.println("No courses available.");
            return;
        }
        printHeader();
        list.forEach(System.out::println);
    }

    private static void deleteCourse() {
        System.out.println("\n-- Delete a Course --");
        String code = readLine("Enter Course Code to delete: ").toUpperCase().trim();
        Course c = dao.findByCode(code);
        if (c == null) {
            System.out.println("Course not found.");
            return;
        }
        System.out.println("You are about to delete:");
        printHeader();
        System.out.println(c);
        String confirm = readLine("Type DELETE to confirm: ");
        if ("DELETE".equalsIgnoreCase(confirm.trim())) {
            boolean ok = dao.deleteCourse(code);
            System.out.println(ok ? "✅ Deleted." : "❌ Delete failed.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private static void editCourse() {
        System.out.println("\n-- Edit Course (price/duration) --");
        String code = readLine("Enter Course Code to edit: ").toUpperCase().trim();
        Course c = dao.findByCode(code);
        if (c == null) {
            System.out.println("Course not found.");
            return;
        }
        System.out.println("Current:");
        printHeader();
        System.out.println(c);

        String priceStr = readLine("New price (leave blank to keep): ");
        Double newPrice = null;
        if (!priceStr.isBlank()) {
            try { newPrice = Double.parseDouble(priceStr); }
            catch (NumberFormatException e) { System.out.println("Invalid price. Keeping existing."); }
        }

        String newDuration = readLine("New duration (leave blank to keep): ");
        if (newDuration.isBlank()) newDuration = null;

        boolean ok = dao.updateCourse(code, newPrice, newDuration);
        System.out.println(ok ? "✅ Updated." : "❌ Update failed.");
    }

    private static void sortAndView() {
        System.out.println("\n-- Sort Courses --");
        System.out.println("1) By students (DESC)");
        System.out.println("2) By students (ASC)");
        System.out.println("3) By price (DESC)");
        System.out.println("4) By price (ASC)");
        int opt = readInt("Choose: ");
        String orderBy = "students";
        String dir = "DESC";
        switch (opt) {
            case 1 -> { orderBy = "students"; dir = "DESC"; }
            case 2 -> { orderBy = "students"; dir = "ASC"; }
            case 3 -> { orderBy = "price";    dir = "DESC"; }
            case 4 -> { orderBy = "price";    dir = "ASC"; }
            default -> System.out.println("Invalid, showing by name.");
        }
        List<Course> list = dao.listAll(orderBy, dir);
        if (list.isEmpty()) {
            System.out.println("No courses available.");
            return;
        }
        printHeader();
        list.forEach(System.out::println);
    }

    private static void printHeader() {
        System.out.printf("%-8s  %-22s  %-10s  %-10s  %-8s%n",
                "Code", "Course Name", "Duration", "Amount", "Students");
    }

    // --- input helpers ---
    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String s = in.nextLine();
                return Integer.parseInt(s.trim());
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String s = in.nextLine();
                return Double.parseDouble(s.trim());
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine();
    }
    
}
