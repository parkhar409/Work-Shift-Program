

/**
 * Enumeration representing the possible employment statuses for employees.
 * Each status indicates the current working state of an employee in the system.
 * Used throughout the application for employee management and shift assignment logic.
 */
public enum Status {
    /**
     * Employee is currently active and available for work.
     * Only employees with ACTIVE status can be assigned to shifts.
     */
    ACTIVE,
    
    /**
     * Employee is taking a day off from work.
     * Employees with this status are not available for shift assignment.
     */
    DAY_OFF,
    
    /**
     * Employee is on leave (vacation, sick leave, etc.).
     * Employees with this status are not available for shift assignment.
     */
    ON_LEAVE,
    
    /**
     * Employee has been terminated and is no longer with the company.
     * Employees with this status cannot be assigned to shifts and may be removed from the system.
     */
    TERMINATED
}
