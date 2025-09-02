/**
 * Employee entity class representing a worker in the system.
 * Contains basic employee information including name, ID, and current status.
 * Follows encapsulation principles with private fields and public accessors.
 */
public class Employee {
    // Employee's full name
    private String name;
    // Unique identifier for the employee
    private int id; 
    // Current employment status (ACTIVE, DAY_OFF, ON_LEAVE, TERMINATED)
    private Status status;

    /**
     * Constructor creates a new employee with the specified attributes.
     * Initializes all employee fields with the provided values.
     * 
     * @param name The employee's full name
     * @param i The unique identifier for the employee
     * @param status The initial employment status
     */
    Employee(String name, int i, Status status) {
        this.name = name;
        this.id = i; 
        this.status = status;
    }

    /**
     * Retrieves the employee's full name.
     * 
     * @return The employee's name as a String
     */
    public String getName() {
        return name;
    }

    /**
     * Retrieves the employee's unique identifier.
     * 
     * @return The employee's ID as an integer
     */
    public int getID() {
        return id; 
    }

    /**
     * Retrieves the employee's current employment status.
     * 
     * @return The current status as a Status enum value
     */
    public Status getStatus() {
        return status;
    }
    
    /**
     * Updates the employee's employment status.
     * Allows external classes to modify the employee's status when needed.
     * 
     * @param status The new status to assign to the employee
     */
    public void setStatus(Status status) {
        this.status = status;
    }
    
}
