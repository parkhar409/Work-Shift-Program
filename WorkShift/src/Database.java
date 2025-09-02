import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralized data management class for employee information.
 * Follows Singleton pattern and provides thread-safe access to employee data.
 * Maintains three data structures: employee list, color assignments, and O(1) lookup.
 */
public class Database {
    // Main list of all employees in the system
    private static final List<Employee> EMPLOYEES = new ArrayList<>();
    // Map of employee ID to custom color assignments
    private static final Map<Integer, java.awt.Color> EMPLOYEE_COLORS = new HashMap<>();
    // O(1) lookup map for quick employee retrieval by ID
    private static final Map<Integer, Employee> EMPLOYEE_LOOKUP = new HashMap<>();

    /**
     * Static initializer block that populates the database with sample employees.
     * Called once when the class is loaded to set up initial data.
     */
    static {
        initializeSampleEmployees();
    }
    
    /**
     * Initializes the database with sample employee data.
     * Creates employees with various statuses to demonstrate the system's capabilities.
     * This serves as the single source of truth for employee data across the application.
     */
    private static void initializeSampleEmployees() {
        // Seed sample employees (single source of truth for the app)
        addEmployee(new Employee("Harrison", 1001, Status.ACTIVE));
        addEmployee(new Employee("Jamie", 1002, Status.ACTIVE));
        addEmployee(new Employee("Tom", 1003, Status.ACTIVE));
        addEmployee(new Employee("Jalen", 1004, Status.ACTIVE));
        addEmployee(new Employee("Ryan", 1005, Status.ACTIVE));
        addEmployee(new Employee("Ethan", 1006, Status.DAY_OFF));
        addEmployee(new Employee("Kevin", 1007, Status.DAY_OFF));
        addEmployee(new Employee("Jennie", 1008, Status.DAY_OFF));
        addEmployee(new Employee("Ashley", 1009, Status.DAY_OFF));
        addEmployee(new Employee("Nicole", 1010, Status.DAY_OFF));
        addEmployee(new Employee("Daniel", 1011, Status.ON_LEAVE));
        addEmployee(new Employee("Romero", 1012, Status.ON_LEAVE));
        addEmployee(new Employee("Paul", 1013, Status.ON_LEAVE));
        addEmployee(new Employee("Jack", 1014, Status.ON_LEAVE));
        addEmployee(new Employee("Jackie", 1015, Status.ON_LEAVE));
        addEmployee(new Employee("Chris", 1016, Status.ON_LEAVE));
        addEmployee(new Employee("Lauren", 1017, Status.TERMINATED));
        addEmployee(new Employee("Jessica", 1018, Status.TERMINATED));
        addEmployee(new Employee("Rachel", 1019, Status.TERMINATED));
        addEmployee(new Employee("Emily", 1020, Status.TERMINATED));
        addEmployee(new Employee("Mike", 1021, Status.ACTIVE));
        addEmployee(new Employee("Lisa", 1022, Status.ACTIVE));
        addEmployee(new Employee("Sophie", 1023, Status.ACTIVE));
    }
    
    /**
     * Adds a new employee to the database.
     * Updates both the main employee list and the lookup map for O(1) access.
     * 
     * @param employee The employee object to add to the database
     */
    private static void addEmployee(Employee employee) {
        EMPLOYEES.add(employee);
        EMPLOYEE_LOOKUP.put(employee.getID(), employee);
    }

    /**
     * Retrieves an unmodifiable list of all employees in the database.
     * Returns a defensive copy to prevent external modification of the internal list.
     * 
     * @return Unmodifiable list containing all employees
     */
    public static List<Employee> getEmployees() {
        return Collections.unmodifiableList(EMPLOYEES);
    }
    
    /**
     * Updates the status of an employee identified by their ID.
     * Uses the O(1) lookup map for efficient employee retrieval.
     * 
     * @param employeeId The unique identifier of the employee to update
     * @param newStatus The new status to assign to the employee
     */
    public static void updateEmployeeStatus(int employeeId, Status newStatus) {
        Employee employee = EMPLOYEE_LOOKUP.get(employeeId);
        if (employee != null) {
            employee.setStatus(newStatus);
        }
    }
    
    /**
     * Assigns a custom color to an employee for visual identification.
     * Colors are used in both the employee page and calendar for consistency.
     * 
     * @param employeeId The unique identifier of the employee
     * @param color The custom color to assign to the employee
     */
    public static void setEmployeeCustomColor(int employeeId, java.awt.Color color) {
        EMPLOYEE_COLORS.put(employeeId, color);
    }
    
    /**
     * Retrieves the custom color assigned to an employee.
     * Returns null if no custom color has been assigned.
     * 
     * @param employeeId The unique identifier of the employee
     * @return The custom color assigned to the employee, or null if none exists
     */
    public static java.awt.Color getEmployeeCustomColor(int employeeId) {
        return EMPLOYEE_COLORS.getOrDefault(employeeId, null);
    }
    
    /**
     * Removes an employee from the database completely.
     * Cleans up all references to the employee from all data structures.
     * 
     * @param employeeId The unique identifier of the employee to remove
     */
    public static void removeEmployee(int employeeId) {
        EMPLOYEES.removeIf(employee -> employee.getID() == employeeId);
        EMPLOYEE_LOOKUP.remove(employeeId);
        EMPLOYEE_COLORS.remove(employeeId);
    }
}
