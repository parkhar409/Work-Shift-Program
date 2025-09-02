
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Calendar component for displaying monthly view with shift management.
 * Follows Single Responsibility Principle by focusing only on calendar display and shift operations.
 */
public class Calendar extends JPanel {

    // Current month being displayed
    private LocalDate currentMonth;
    // Label showing the current month and year being viewed
    private JLabel monthYearLabel;
    // Main grid panel containing calendar days
    private JPanel calendarGrid;
    
    // Shift management data structures
    private Map<LocalDate, List<Shift>> shiftsByDate;
    // List of available employees for shift assignment
    private List<Employee> availableEmployees;

    /**
     * Constructor creates a calendar with specified dimensions and initializes shift management.
     * Sets up the calendar layout with header and grid components.
     * 
     * @param calendarWidth Width of the calendar component
     * @param calendarHeight Height of the calendar component
     */
    Calendar(int calendarWidth, int calendarHeight) {
        this.currentMonth = LocalDate.now().withDayOfMonth(1);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(calendarWidth, calendarHeight));
        setBackground(Color.gray);
        
        initializeShiftManagement();
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        add(createHeader(), BorderLayout.NORTH);
        add(createGridLayout(), BorderLayout.CENTER);
    }

    /**
     * Creates the header panel containing today's date, current month view, and navigation controls.
     * Includes today's date display, month/year being viewed, and month navigation buttons.
     * 
     * @return JPanel containing the calendar header
     */
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createLineBorder(Color.orange));
        
        // Today's date header (top)
        JLabel todayLabel = new JLabel("Today: " + LocalDate.now().getMonth() + " " + LocalDate.now().getDayOfMonth() + ", " + LocalDate.now().getYear());
        todayLabel.setHorizontalAlignment(SwingConstants.CENTER);
        todayLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        // Current month being viewed header (bottom)
        monthYearLabel = new JLabel("Viewing: " + currentMonth.getMonth() + " " + currentMonth.getYear());
        monthYearLabel.setHorizontalAlignment(SwingConstants.CENTER);
        monthYearLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        // Navigation buttons (right side)
        JPanel navPanel = createNavigationPanel();
        
        // Shift management button
        JButton manageShiftsButton = new JButton("Manage Shifts");
        manageShiftsButton.setPreferredSize(new Dimension(120, 35));
        manageShiftsButton.setBackground(new Color(70, 130, 180));
        manageShiftsButton.setForeground(Color.black);
        manageShiftsButton.addActionListener(e -> showShiftManagementDialog());
        
        header.add(todayLabel, BorderLayout.NORTH);
        header.add(monthYearLabel, BorderLayout.CENTER);
        header.add(manageShiftsButton, BorderLayout.WEST);
        header.add(navPanel, BorderLayout.EAST);
        
        return header;
    }
    
    /**
     * Initializes the shift management system by creating data structures
     * and populating the available employees list from the database.
     */
    private void initializeShiftManagement() {
        shiftsByDate = new HashMap<>();
        availableEmployees = new ArrayList<>(Database.getEmployees());
    }
    
    /**
     * Adds a shift to the calendar for a specific date.
     * Creates a new list for the date if it doesn't exist.
     * 
     * @param shift The shift to add
     */
    public void addShift(Shift shift) {
        LocalDate date = shift.getDate();
        shiftsByDate.computeIfAbsent(date, k -> new ArrayList<>()).add(shift);
    }
    
    /**
     * Removes a shift from the calendar for a specific date.
     * Cleans up empty date entries from the map.
     * 
     * @param shift The shift to remove
     */
    public void removeShift(Shift shift) {
        LocalDate date = shift.getDate();
        List<Shift> shifts = shiftsByDate.get(date);
        if (shifts != null) {
            shifts.remove(shift);
            if (shifts.isEmpty()) {
                shiftsByDate.remove(date);
            }
        }
    }
    
    /**
     * Retrieves all shifts for a specific date.
     * 
     * @param date The date to get shifts for
     * @return List of shifts for the specified date, or empty list if none exist
     */
    public List<Shift> getShiftsForDate(LocalDate date) {
        return shiftsByDate.getOrDefault(date, new ArrayList<>());
    }
    
    /**
     * Displays a help dialog explaining how to use the shift management system.
     * Shows current shift statistics and usage instructions.
     */
    private void showShiftManagementDialog() {
        JOptionPane.showMessageDialog(this, 
            "Shift Management System\n\n" +
            "• Double-click on any time slot to manage shifts\n" +
            "• Use the Manage Shifts button for general operations\n\n" +
            "Current shifts: " + shiftsByDate.size() + " dates with shifts",
            "Shift Management Help",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Handles shift management for a specific time slot on a given date.
     * Checks if a shift already exists and routes to appropriate handling method.
     * 
     * @param date The date of the time slot
     * @param timeSlot The time slot type to manage
     */
    private void showShiftManagementForTimeSlot(LocalDate date, Shift.ShiftType timeSlot) {
        String dateStr = formatDate(date);
        String timeStr = timeSlot.getDisplayName();
        
        // Check if there's already a shift for this time slot
        List<Shift> shifts = getShiftsForDate(date);
        Shift existingShift = shifts.stream()
            .filter(s -> s.getShiftType() == timeSlot)
            .findFirst()
            .orElse(null);
        
        if (existingShift != null) {
            handleExistingShift(existingShift, dateStr, timeStr);
        } else {
            handleAvailableTimeSlot(date, timeSlot, dateStr, timeStr);
        }
    }
    
    /**
     * Handles management of an existing shift in a time slot.
     * Provides options to view shift details or remove the shift.
     * 
     * @param existingShift The existing shift to manage
     * @param dateStr Formatted date string for display
     * @param timeStr Formatted time slot string for display
     */
    private void handleExistingShift(Shift existingShift, String dateStr, String timeStr) {
        String[] options = {"View Shift", "Remove Shift", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this,
            "Time Slot: " + timeStr + " on " + dateStr + "\n\n" +
            "Current Employee: " + existingShift.getEmployee().getName(),
            "Shift Management - " + timeStr,
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[2]);
            
        switch (choice) {
            case 0: // View Shift
                viewShiftDetails(existingShift);
                break;
            case 1: // Remove Shift
                removeSpecificShift(existingShift);
                break;
        }
    }
    
    /**
     * Handles an available time slot that doesn't have a shift assigned.
     * Offers the option to assign an employee to the time slot.
     * 
     * @param date The date of the time slot
     * @param timeSlot The time slot type
     * @param dateStr Formatted date string for display
     * @param timeStr Formatted time slot string for display
     */
    private void handleAvailableTimeSlot(LocalDate date, Shift.ShiftType timeSlot, String dateStr, String timeStr) {
        int choice = JOptionPane.showConfirmDialog(this,
            "Time Slot: " + timeStr + " on " + dateStr + "\n\n" +
            "This time slot is available. Would you like to assign an employee?",
            "Add Shift - " + timeStr,
            JOptionPane.YES_NO_OPTION);
            
        if (choice == JOptionPane.YES_OPTION) {
            addShiftForTimeSlot(date, timeSlot);
        }
    }
    
    /**
     * Adds a new shift for a specific time slot by selecting an active employee.
     * Filters employees to only show those with ACTIVE status.
     * 
     * @param date The date for the new shift
     * @param timeSlot The time slot type for the new shift
     */
    private void addShiftForTimeSlot(LocalDate date, Shift.ShiftType timeSlot) {
        List<Employee> activeEmployees = getActiveEmployees();
        if (activeEmployees.isEmpty()) {
            showNoActiveEmployeesError();
            return;
        }
        
        Employee selectedEmp = selectEmployee(activeEmployees, timeSlot);
        if (selectedEmp != null) {
            createAndAddShift(selectedEmp, date, timeSlot);
        }
    }
    
    /**
     * Filters the available employees list to only include those with ACTIVE status.
     * 
     * @return List of active employees available for shift assignment
     */
    private List<Employee> getActiveEmployees() {
        return availableEmployees.stream()
            .filter(e -> e.getStatus() == Status.ACTIVE)
            .toList();
    }
    
    /**
     * Displays an error message when no active employees are available for shift assignment.
     */
    private void showNoActiveEmployeesError() {
        JOptionPane.showMessageDialog(this, 
            "No active employees available for shift assignment!", 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Shows a dialog for selecting an employee from a list of active employees.
     * 
     * @param activeEmployees List of active employees to choose from
     * @param timeSlot The time slot for context in the dialog
     * @return Selected employee, or null if no selection was made
     */
    private Employee selectEmployee(List<Employee> activeEmployees, Shift.ShiftType timeSlot) {
        String[] employeeNames = activeEmployees.stream()
            .map(Employee::getName)
            .toArray(String[]::new);
        String selectedEmployee = (String) JOptionPane.showInputDialog(this,
            "Select Active Employee for " + timeSlot.getDisplayName() + ":\n" +
            "(" + activeEmployees.size() + " active employees available)",
            "Add Shift",
            JOptionPane.QUESTION_MESSAGE,
            null,
            employeeNames,
            employeeNames[0]);
            
        if (selectedEmployee == null) return null;
        
        return activeEmployees.stream()
            .filter(e -> e.getName().equals(selectedEmployee))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Creates a new shift with the selected employee and adds it to the calendar.
     * Updates the calendar display and shows a success message.
     * 
     * @param employee The employee assigned to the shift
     * @param date The date of the shift
     * @param timeSlot The time slot type of the shift
     */
    private void createAndAddShift(Employee employee, LocalDate date, Shift.ShiftType timeSlot) {
        Shift newShift = new Shift(employee, date, timeSlot, null, null);
        addShift(newShift);
        updateCalendarDays();
        JOptionPane.showMessageDialog(this, 
            "Shift added successfully!\n" + newShift.getShiftInfo(),
            "Success",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Displays detailed information about a specific shift.
     * 
     * @param shift The shift to display details for
     */
    private void viewShiftDetails(Shift shift) {
        String details = "Shift Details:\n\n" +
            "Employee: " + shift.getEmployee().getName() + "\n" +
            "Date: " + formatDate(shift.getDate()) + "\n" +
            "Time: " + shift.getShiftType().getDisplayName() + "\n" +
            "Status: Active";
            
        JOptionPane.showMessageDialog(this, details, "Shift Details", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Removes a specific shift after user confirmation.
     * Updates the calendar display after removal.
     * 
     * @param shift The shift to remove
     */
    private void removeSpecificShift(Shift shift) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Remove shift: " + shift.getShiftInfo() + "?",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            removeShift(shift);
            updateCalendarDays();
            JOptionPane.showMessageDialog(this, "Shift removed successfully!");
        }
    }

    /**
     * Creates the main calendar grid layout with day headers and calendar days.
     * Sets up the 6x7 grid structure for displaying the monthly calendar.
     * 
     * @return JPanel containing the calendar grid
     */
    private JPanel createGridLayout() {
        calendarGrid = new JPanel(new GridLayout(6, 7, 1, 1));
        addDayHeaders();
        updateCalendarDays();
        return calendarGrid;
    }
    
    /**
     * Adds day-of-week headers (Mon, Tue, Wed, etc.) to the calendar grid.
     * Creates styled labels for each day of the week.
     */
    private void addDayHeaders() {
        String[] week = new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        for (String day : week) {
            JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
            dayLabel.setBorder(BorderFactory.createLineBorder(new Color(247, 130, 130), 2));
            dayLabel.setBackground(new Color(247, 205, 205));
            dayLabel.setOpaque(true);
            calendarGrid.add(dayLabel);
        }
    }
    
    /**
     * Updates the calendar display by clearing existing day cells and rebuilding them.
     * Ensures the calendar reflects the current month and any shift changes.
     */
    private void updateCalendarDays() {
        clearDayCells();
        addMonthDays();
        fillRemainingCells();
        calendarGrid.revalidate();
        calendarGrid.repaint();
    }
    
    /**
     * Removes all day cells from the calendar grid, leaving only the day headers.
     * Prepares the grid for rebuilding with new month data.
     */
    private void clearDayCells() {
        int componentCount = calendarGrid.getComponentCount();
        for (int i = componentCount - 1; i >= 7; i--) {
            calendarGrid.remove(i);
        }
    }
    
    /**
     * Adds the days of the current month to the calendar grid.
     * Calculates proper positioning for the first day and highlights today's date.
     */
    private void addMonthDays() {
        LocalDate firstDay = currentMonth.withDayOfMonth(1);
        int firstDayOfWeek = firstDay.getDayOfWeek().getValue();
        
        // Adjust for Monday = 1 (instead of Sunday = 1)
        int startOffset = firstDayOfWeek == 1 ? 0 : firstDayOfWeek - 1;
        
        // Add empty cells before the first day
        for (int i = 0; i < startOffset; i++) {
            calendarGrid.add(createEmptyCell());
        }
        
        // Add days of the month
        int daysInMonth = currentMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate currentDate = currentMonth.withDayOfMonth(day);
            boolean isToday = currentDate.equals(today);
            calendarGrid.add(createDayCell(currentDate, day, isToday));
        }
    }
    
    /**
     * Fills the remaining grid cells with empty cells to maintain the 6x7 grid structure.
     * Ensures the calendar always displays a complete grid layout.
     */
    private void fillRemainingCells() {
        int currentCells = calendarGrid.getComponentCount();
        int totalCells = 42; // 6 rows × 7 columns
        int remainingCells = totalCells - currentCells;
        
        for (int i = 0; i < remainingCells; i++) {
            calendarGrid.add(createEmptyCell());
        }
    }
    
    /**
     * Creates a single day cell for the calendar grid.
     * Includes the date label and time slots for shift management.
     * 
     * @param date The date this cell represents
     * @param givenDateLabel The day number to display
     * @param isToday Whether this cell represents today's date
     * @return JPanel representing a single day cell
     */
    private JPanel createDayCell(LocalDate date, int givenDateLabel, boolean isToday) {
        JPanel dayCell = new JPanel();
        
        if (isToday) {
            dayCell.setBackground(new Color(255, 255, 224));
            dayCell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 215, 0), 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
            ));
        } else {
            dayCell.setBackground(Color.WHITE);
            dayCell.setBorder(BorderFactory.createLineBorder(Color.black));
        }
        
        dayCell.setLayout(new BorderLayout());

        JLabel dateLabel = new JLabel(String.valueOf(givenDateLabel));
        dateLabel.setHorizontalAlignment(SwingConstants.LEFT);
        
        if (isToday) {
            dateLabel.setFont(dateLabel.getFont().deriveFont(14f));
            dateLabel.setForeground(new Color(139, 69, 19));
        }
        
        dayCell.add(dateLabel, BorderLayout.NORTH);
        addTimeSlotsToCell(dayCell, date);
        
        return dayCell;
    }
    
    /**
     * Adds time slot panels to a day cell for shift management.
     * Creates 5 time slots (07-11, 11-15, 15-19, 19-23, 23-07) for each day.
     * 
     * @param dayCell The day cell to add time slots to
     * @param date The date for the time slots
     */
    private void addTimeSlotsToCell(JPanel dayCell, LocalDate date) {
        JPanel timeSlotsPanel = new JPanel(new GridLayout(5, 1, 1, 1));
        timeSlotsPanel.setOpaque(false);
        
        Shift.ShiftType[] timeSlots = {
            Shift.ShiftType.SHIFT_07_11,
            Shift.ShiftType.SHIFT_11_15,
            Shift.ShiftType.SHIFT_15_19,
            Shift.ShiftType.SHIFT_19_23,
            Shift.ShiftType.SHIFT_23_07
        };
        
        for (Shift.ShiftType timeSlot : timeSlots) {
            JPanel timeSlotPanel = createTimeSlotPanel(date, timeSlot);
            timeSlotsPanel.add(timeSlotPanel);
        }
        
        dayCell.add(timeSlotsPanel, BorderLayout.CENTER);
    }
    
    /**
     * Creates a single time slot panel within a day cell.
     * Shows the time range on the left and employee name or "Available" on the right.
     * Makes the time slot clickable for shift management.
     * 
     * @param date The date for this time slot
     * @param timeSlot The time slot type
     * @return JPanel representing a single time slot
     */
    private JPanel createTimeSlotPanel(LocalDate date, Shift.ShiftType timeSlot) {
        JPanel timeSlotPanel = new JPanel(new BorderLayout());
        timeSlotPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        timeSlotPanel.setBackground(Color.WHITE);
        
        // Time slot label (left side)
        JLabel timeLabel = new JLabel(timeSlot.getDisplayName());
        timeLabel.setFont(timeLabel.getFont().deriveFont(10f));
        timeLabel.setHorizontalAlignment(SwingConstants.LEFT);
        timeSlotPanel.add(timeLabel, BorderLayout.WEST);
        
        // Check if there's a shift for this time slot
        List<Shift> shifts = getShiftsForDate(date);
        Shift shiftForThisSlot = shifts.stream()
            .filter(s -> s.getShiftType() == timeSlot)
            .findFirst()
            .orElse(null);
        
        if (shiftForThisSlot != null) {
            JLabel employeeLabel = new JLabel(shiftForThisSlot.getEmployee().getName());
            employeeLabel.setFont(employeeLabel.getFont().deriveFont(10f));
            employeeLabel.setForeground(getEmployeeColor(shiftForThisSlot.getEmployee()));
            employeeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            timeSlotPanel.add(employeeLabel, BorderLayout.EAST);
        } else {
            JLabel availableLabel = new JLabel("Available");
            availableLabel.setFont(availableLabel.getFont().deriveFont(10f));
            availableLabel.setForeground(Color.GRAY);
            availableLabel.setHorizontalAlignment(SwingConstants.RIGHT);
            timeSlotPanel.add(availableLabel, BorderLayout.EAST);
        }
        
        // Make the time slot clickable
        timeSlotPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showShiftManagementForTimeSlot(date, timeSlot);
                }
            }
        });
        
        return timeSlotPanel;
    }
    
    /**
     * Gets the color for an employee, either from custom color assignment or generated from name.
     * First checks for a custom color in the database, then generates a unique color if none exists.
     * 
     * @param employee The employee to get the color for
     * @return Color representing the employee
     */
    private Color getEmployeeColor(Employee employee) {
        // First check if there's a custom color in the Database
        Color customColor = Database.getEmployeeCustomColor(employee.getID());
        if (customColor != null) {
            return customColor;
        }
        
        // Generate a unique color for each employee based on their name
        String name = employee.getName();
        int hash = name.hashCode();
        
        int r = Math.abs(hash % 200) + 55;
        int g = Math.abs((hash >> 8) % 200) + 55;
        int b = Math.abs((hash >> 16) % 200) + 55;
        
        return new Color(r, g, b);
    }

    /**
     * Creates the month navigation panel with Previous and Next buttons.
     * Allows users to navigate between different months in the calendar.
     * 
     * @return JPanel containing navigation buttons
     */
    private JPanel createNavigationPanel() {
        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        
        JButton prevButton = new JButton("← Previous");
        JButton nextButton = new JButton("Next →");
        
        prevButton.setPreferredSize(new Dimension(100, 35));
        nextButton.setPreferredSize(new Dimension(100, 35));
        prevButton.setBackground(Color.WHITE);
        nextButton.setBackground(Color.WHITE);
        
        prevButton.addActionListener(e -> navigateMonth(-1));
        nextButton.addActionListener(e -> navigateMonth(1));
        
        navPanel.add(prevButton);
        navPanel.add(Box.createHorizontalStrut(20));
        navPanel.add(nextButton);
        
        return navPanel;
    }
    
    /**
     * Navigates to the previous or next month in the calendar.
     * Updates the month display and refreshes the calendar grid.
     * 
     * @param direction -1 for previous month, 1 for next month
     */
    private void navigateMonth(int direction) {
        currentMonth = currentMonth.plusMonths(direction);
        monthYearLabel.setText("Viewing: " + currentMonth.getMonth() + " " + currentMonth.getYear());
        updateCalendarDays();
    }
    
    /**
     * Refreshes the calendar display by updating the employee list and redrawing the grid.
     * Called when employee data changes to ensure consistency.
     */
    public void refreshCalendar() {
        availableEmployees = new ArrayList<>(Database.getEmployees());
        updateCalendarDays();
        revalidate();
        repaint();
    }
    
    /**
     * Creates an empty cell for the calendar grid.
     * Used to fill spaces before the first day of the month or after the last day.
     * 
     * @return JPanel representing an empty calendar cell
     */
    private JPanel createEmptyCell() {
        JPanel emptyCell = new JPanel();
        emptyCell.setBackground(new Color(248, 248, 248));
        emptyCell.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        return emptyCell;
    }
    
    /**
     * Utility method for consistent date formatting across the calendar.
     * Formats dates in "Month Day, Year" format.
     * 
     * @param date The date to format
     * @return Formatted date string
     */
    private String formatDate(LocalDate date) {
        return date.getMonth() + " " + date.getDayOfMonth() + ", " + date.getYear();
    }
}
