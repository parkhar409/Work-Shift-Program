
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * Employee management interface displaying employee cards in a grid layout.
 * Provides CRUD operations for employee status and color management.
 * Follows Single Responsibility Principle by focusing on employee display and management.
 */
public class EmployeePage extends JPanel {
    // Main grid panel containing employee cards
    private JPanel gridPanel;
    // Scroll pane wrapper for the grid panel
    private JScrollPane scrollPane;
    // Reference to calendar for cross-page refreshing
    private Calendar calendar;

    /**
     * Constructor creates the employee page with a grid layout for employee cards.
     * Sets up the interface with proper spacing and styling.
     * 
     * @param calendar Reference to the calendar component for synchronization
     */
    public EmployeePage(Calendar calendar) {
        this.calendar = calendar;
        setupLayout();
        setupGridPanel();
        setupScrollPane();
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }
    
    /**
     * Sets up the main layout and appearance of the employee page.
     * Configures the background color and preferred size for the panel.
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(800, 800));
        setBackground(new Color(245, 245, 245));
    }
    
    /**
     * Creates and configures the grid panel for displaying employee cards.
     * Sets up a 10x3 grid layout with proper spacing and background styling.
     * Populates the grid with sample employees from the database.
     * 
     * @param gridPanel The grid panel to configure
     */
    private void setupGridPanel() {
        gridPanel = new JPanel(new GridLayout(10, 3, 20, 20));
        gridPanel.setBackground(new Color(240, 240, 240));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        addSampleEmployees(gridPanel);
    }
    
    /**
     * Sets up the scroll pane wrapper for the grid panel.
     * Configures scroll policies and styling to ensure proper scrolling behavior.
     */
    private void setupScrollPane() {
        scrollPane = new JScrollPane(gridPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollPane.getViewport().setBackground(new Color(240, 240, 240));
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Creates a single employee card displaying employee information and management controls.
     * Each card shows the employee's name, ID, status, color indicator, and action buttons.
     * 
     * @param employee The employee to create a card for
     * @return JPanel representing the employee card
     */
    private JPanel createEmployeeCard(Employee employee) {
        JPanel employeeCard = new JPanel();
        employeeCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 2), 
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        employeeCard.setLayout(new BoxLayout(employeeCard, BoxLayout.Y_AXIS));
        employeeCard.setBackground(new Color(252, 252, 252));
        employeeCard.setPreferredSize(new Dimension(220, 160));

        addEmployeeInfo(employeeCard, employee);
        addColorIndicator(employeeCard, employee);
        addManagementButtons(employeeCard, employee);
        addDoubleClickListener(employeeCard, employee);

        return employeeCard;
    }
    
    /**
     * Adds employee information (name, ID, status) to an employee card.
     * Creates styled labels with appropriate fonts and colors for each piece of information.
     * 
     * @param employeeCard The card to add employee information to
     * @param employee The employee whose information to display
     */
    private void addEmployeeInfo(JPanel employeeCard, Employee employee) {
        JLabel nameLabel = createStyledLabel(employee.getName(), 16f, true, new Color(50, 50, 50));
        JLabel idLabel = createStyledLabel("ID: " + employee.getID(), 12f, false, new Color(100, 100, 100));
        JLabel statusLabel = createStyledLabel(employee.getStatus().toString(), 12f, true, getStatusColor(employee.getStatus()));

        employeeCard.add(nameLabel);
        employeeCard.add(Box.createVerticalStrut(8));
        employeeCard.add(idLabel);
        employeeCard.add(Box.createVerticalStrut(6));
        employeeCard.add(statusLabel);
        employeeCard.add(Box.createVerticalStrut(8));
    }
    
    /**
     * Creates a styled label with consistent formatting and appearance.
     * Applies font size, bold styling, and color as specified.
     * 
     * @param text The text to display in the label
     * @param fontSize The font size for the label
     * @param bold Whether the text should be bold
     * @param color The text color for the label
     * @return JLabel with the specified styling
     */
    private JLabel createStyledLabel(String text, float fontSize, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        if (bold) {
            label.setFont(label.getFont().deriveFont(fontSize).deriveFont(java.awt.Font.BOLD));
        } else {
            label.setFont(label.getFont().deriveFont(fontSize));
        }
        label.setForeground(color);
        label.setAlignmentX(CENTER_ALIGNMENT);
        return label;
    }
    
    /**
     * Returns the appropriate color for each employee status.
     * Maps status values to meaningful colors for visual distinction.
     * 
     * @param status The employee status to get the color for
     * @return Color representing the status
     */
    private Color getStatusColor(Status status) {
        if (status == null) return Color.red;
        
        return switch (status) {
            case ACTIVE -> new Color(0, 128, 0);
            case DAY_OFF -> new Color(255, 165, 0);
            case ON_LEAVE -> new Color(255, 69, 0);
            case TERMINATED -> new Color(139, 0, 0);
        };
    }
    
    /**
     * Adds a visual color indicator to an employee card.
     * Shows the employee's assigned color with a label and colored panel.
     * 
     * @param employeeCard The card to add the color indicator to
     * @param employee The employee whose color to display
     */
    private void addColorIndicator(JPanel employeeCard, Employee employee) {
        JPanel colorIndicatorPanel = new JPanel();
        colorIndicatorPanel.setLayout(new BoxLayout(colorIndicatorPanel, BoxLayout.X_AXIS));
        colorIndicatorPanel.setOpaque(false);
        colorIndicatorPanel.setAlignmentX(CENTER_ALIGNMENT);
        
        JLabel colorLabel = createStyledLabel("Color:", 11f, false, new Color(100, 100, 100));
        
        JPanel colorPanel = new JPanel();
        colorPanel.setPreferredSize(new Dimension(20, 20));
        colorPanel.setBackground(getEmployeeColor(employee));
        colorPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        
        colorIndicatorPanel.add(colorLabel);
        colorIndicatorPanel.add(Box.createHorizontalStrut(8));
        colorIndicatorPanel.add(colorPanel);
        
        employeeCard.add(colorIndicatorPanel);
        employeeCard.add(Box.createVerticalStrut(8));
    }
    
    /**
     * Adds management buttons (Edit, Color, Delete) to an employee card.
     * Each button has specific functionality for managing the employee.
     * 
     * @param employeeCard The card to add management buttons to
     * @param employee The employee the buttons will manage
     */
    private void addManagementButtons(JPanel employeeCard, Employee employee) {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(CENTER_ALIGNMENT);
        
        JButton editButton = createStyledButton("Edit", new Color(70, 130, 180));
        JButton colorButton = createStyledButton("Color", new Color(255, 165, 0));
        JButton deleteButton = createStyledButton("Delete", new Color(220, 20, 60));
        
        editButton.addActionListener(e -> editEmployee(employee));
        colorButton.addActionListener(e -> assignEmployeeColor(employee));
        deleteButton.addActionListener(e -> deleteEmployee(employee));
        
        buttonPanel.add(editButton);
        buttonPanel.add(Box.createHorizontalStrut(8));
        buttonPanel.add(colorButton);
        buttonPanel.add(Box.createHorizontalStrut(8));
        buttonPanel.add(deleteButton);
        
        employeeCard.add(buttonPanel);
    }
    
    /**
     * Adds a double-click listener to an employee card.
     * Allows users to quickly access employee information by double-clicking.
     * 
     * @param employeeCard The card to add the listener to
     * @param employee The employee associated with the card
     */
    private void addDoubleClickListener(JPanel employeeCard, Employee employee) {
        employeeCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editEmployee(employee);
                }
            }
        });
    }
    
    /**
     * Creates a styled button with consistent appearance and hover effects.
     * Applies background color and adds hover effect for better user experience.
     * 
     * @param text The text to display on the button
     * @param backgroundColor The background color for the button
     * @return JButton with the specified styling
     */
    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(60, 25));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        addButtonHoverEffect(button, backgroundColor);
        
        return button;
    }
    
    /**
     * Adds hover effects to a button for better user interaction feedback.
     * Changes button appearance when mouse enters and exits.
     * 
     * @param button The button to add hover effects to
     * @param backgroundColor The original background color of the button
     */
    private void addButtonHoverEffect(JButton button, Color backgroundColor) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(backgroundColor.brighter());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(backgroundColor);
            }
        });
    }
    
    /**
     * Opens the employee editing dialog for modifying employee status.
     * Provides a dropdown selection for different status options.
     * 
     * @param employee The employee to edit
     */
    private void editEmployee(Employee employee) {
        String[] statusOptions = {"ACTIVE", "DAY_OFF", "ON_LEAVE", "TERMINATED"};
        String currentStatus = employee.getStatus().toString();
        
        String selectedStatus = (String) JOptionPane.showInputDialog(
            this,
            "Edit Employee: " + employee.getName() + "\nCurrent Status: " + currentStatus,
            "Edit Employee Status",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statusOptions,
            currentStatus
        );
        
        if (selectedStatus != null && !selectedStatus.equals(currentStatus)) {
            updateEmployeeStatus(employee, selectedStatus);
        }
    }
    
    /**
     * Updates an employee's status in the database and refreshes the display.
     * Ensures both the employee page and calendar are updated with the new status.
     * 
     * @param employee The employee whose status to update
     * @param newStatus The new status string to assign
     */
    private void updateEmployeeStatus(Employee employee, String newStatus) {
        Status status = Status.valueOf(newStatus);
        Database.updateEmployeeStatus(employee.getID(), status);
        
        JOptionPane.showMessageDialog(this,
            "Employee " + employee.getName() + " status updated to: " + newStatus,
            "Status Updated",
            JOptionPane.INFORMATION_MESSAGE);
        
        refreshEmployeeDisplay();
    }
    
    /**
     * Opens a color chooser dialog for assigning a custom color to an employee.
     * Updates the database with the selected color and refreshes the display.
     * 
     * @param employee The employee to assign a color to
     */
    private void assignEmployeeColor(Employee employee) {
        Color selectedColor = JColorChooser.showDialog(
            this,
            "Choose Color for " + employee.getName(),
            getEmployeeColor(employee)
        );
        
        if (selectedColor != null) {
            Database.setEmployeeCustomColor(employee.getID(), selectedColor);
            JOptionPane.showMessageDialog(this,
                "Color assigned to " + employee.getName(),
                "Color Assigned",
                JOptionPane.INFORMATION_MESSAGE);
            
            refreshEmployeeDisplay();
        }
    }
    
    /**
     * Deletes an employee after user confirmation.
     * Removes the employee from the database and refreshes the display.
     * 
     * @param employee The employee to delete
     */
    private void deleteEmployee(Employee employee) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete " + employee.getName() + "?\nThis action cannot be undone.",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            Database.removeEmployee(employee.getID());
            JOptionPane.showMessageDialog(this,
                "Employee " + employee.getName() + " has been deleted.",
                "Employee Deleted",
                JOptionPane.INFORMATION_MESSAGE);
            
            refreshEmployeeDisplay();
        }
    }
    
    /**
     * Refreshes the employee display by rebuilding the grid and updating the calendar.
     * Ensures consistency between employee page and calendar after data changes.
     */
    private void refreshEmployeeDisplay() {
        gridPanel.removeAll();
        addSampleEmployees(gridPanel);
        gridPanel.revalidate();
        gridPanel.repaint();
        
        if (calendar != null) {
            calendar.refreshCalendar();
        }
    }
    
    /**
     * Gets the color for an employee, either from custom assignment or generated from name.
     * First checks for a custom color in the database, then generates a unique color if none exists.
     * 
     * @param employee The employee to get the color for
     * @return Color representing the employee
     */
    private Color getEmployeeColor(Employee employee) {
        Color customColor = Database.getEmployeeCustomColor(employee.getID());
        if (customColor != null) {
            return customColor;
        }
        
        // Generate a unique color based on employee name
        String name = employee.getName();
        int hash = name.hashCode();
        
        int r = Math.abs(hash % 200) + 55;
        int g = Math.abs((hash >> 8) % 200) + 55;
        int b = Math.abs((hash >> 16) % 200) + 55;
        
        return new Color(r, g, b);
    }
    
    /**
     * Populates the grid panel with employee cards from the database.
     * Creates a card for each employee and adds it to the grid layout.
     * 
     * @param gridPanel The grid panel to populate with employee cards
     */
    private void addSampleEmployees(JPanel gridPanel) {
        List<Employee> employees = Database.getEmployees();
        for (Employee employee : employees) {
            JPanel employeeCard = createEmployeeCard(employee);
            gridPanel.add(employeeCard);
        }
    }
}
