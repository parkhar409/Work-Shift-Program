import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents a work shift assignment for an employee.
 * Follows encapsulation principles with clear getter/setter methods.
 * Contains information about when and where an employee is scheduled to work.
 */
public class Shift {
    // Employee assigned to this shift
    private Employee employee;
    // Date when the shift occurs
    private LocalDate date;
    // Type of shift (morning, afternoon, evening, night)
    private ShiftType shiftType;
    // Specific start time for the shift (can be null if using shift type)
    private LocalTime startTime;
    // Specific end time for the shift (can be null if using shift type)
    private LocalTime endTime;
    
    /**
     * Enumeration of predefined shift types with their time ranges.
     * Each shift type represents a specific time slot during the day.
     * Provides consistent shift scheduling across the application.
     */
    public enum ShiftType {
        // Morning shift: 7 AM to 11 AM
        SHIFT_07_11("07:00-11:00"),
        // Midday shift: 11 AM to 3 PM
        SHIFT_11_15("11:00-15:00"),
        // Afternoon shift: 3 PM to 7 PM
        SHIFT_15_19("15:00-19:00"),
        // Evening shift: 7 PM to 11 PM
        SHIFT_19_23("19:00-23:00"),
        // Night shift: 11 PM to 7 AM (next day)
        SHIFT_23_07("23:00-07:00");
        
        // Human-readable display name for the shift type
        private final String displayName;
        
        /**
         * Constructor for shift type with display name.
         * 
         * @param displayName The human-readable time range for this shift type
         */
        ShiftType(String displayName) {
            this.displayName = displayName;
        }
        
        /**
         * Retrieves the display name for this shift type.
         * 
         * @return The formatted time range string
         */
        public String getDisplayName() {
            return displayName;
        }
        
        /**
         * Returns the display name when the shift type is converted to string.
         * 
         * @return The formatted time range string
         */
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    /**
     * Constructor creates a new shift with the specified attributes.
     * Initializes all shift fields with the provided values.
     * 
     * @param employee The employee assigned to this shift
     * @param date The date when the shift occurs
     * @param shiftType The type of shift (morning, afternoon, etc.)
     * @param startTime Specific start time (can be null to use shift type default)
     * @param endTime Specific end time (can be null to use shift type default)
     */
    public Shift(Employee employee, LocalDate date, ShiftType shiftType, LocalTime startTime, LocalTime endTime) {
        this.employee = employee;
        this.date = date;
        this.shiftType = shiftType;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    
    // Getters
    /**
     * Retrieves the employee assigned to this shift.
     * 
     * @return The employee object for this shift
     */
    public Employee getEmployee() {
        return employee;
    }
    
    /**
     * Retrieves the date when this shift occurs.
     * 
     * @return The date of the shift
     */
    public LocalDate getDate() {
        return date;
    }
    
    /**
     * Retrieves the type of shift (morning, afternoon, evening, night).
     * 
     * @return The shift type enum value
     */
    public ShiftType getShiftType() {
        return shiftType;
    }
    
    /**
     * Retrieves the specific start time for this shift.
     * May be null if using the shift type's default time.
     * 
     * @return The start time, or null if not specified
     */
    public LocalTime getStartTime() {
        return startTime;
    }
    
    /**
     * Retrieves the specific end time for this shift.
     * May be null if using the shift type's default time.
     * 
     * @return The end time, or null if not specified
     */
    public LocalTime getEndTime() {
        return endTime;
    }
    
    // Setters
    /**
     * Updates the employee assigned to this shift.
     * 
     * @param employee The new employee to assign to this shift
     */
    public void setEmployee(Employee employee) {
        this.employee = employee;
    }
    
    /**
     * Updates the type of shift.
     * 
     * @param shiftType The new shift type to assign
     */
    public void setShiftType(ShiftType shiftType) {
        this.shiftType = shiftType;
    }
    
    /**
     * Updates the specific start time for this shift.
     * 
     * @param startTime The new start time to assign
     */
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }
    
    /**
     * Updates the specific end time for this shift.
     * 
     * @param endTime The new end time to assign
     */
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
    
    // Utility methods
    /**
     * Generates a human-readable summary of the shift information.
     * Combines employee name and shift type for display purposes.
     * 
     * @return Formatted string with employee name and shift type
     */
    public String getShiftInfo() {
        return employee.getName() + " - " + shiftType.getDisplayName();
    }
    
    /**
     * Generates time information for the shift.
     * Returns specific times if available, otherwise falls back to shift type display name.
     * 
     * @return Formatted string with time information
     */
    public String getTimeInfo() {
        if (startTime != null && endTime != null) {
            return startTime.toString() + " - " + endTime.toString();
        }
        return shiftType.getDisplayName();
    }
}
