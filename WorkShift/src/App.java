import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Main application class that manages the Work-Shift Program interface.
 * Uses CardLayout to switch between Calendar and Employee management views.
 * Follows Single Responsibility Principle by focusing on application coordination.
 */
public class App {

    private JFrame frame;
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private Calendar calendar;
    private EmployeePage employeePage;

    public App() {
        initializeComponents();
        setupCardLayout();
        setupMainFrame();
    }
    
    private void initializeComponents() {
        calendar = new Calendar(1000, 1000);
        employeePage = new EmployeePage(calendar);
    }
    
    private void setupCardLayout() {
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.add(calendar, "Calendar");
        cardPanel.add(employeePage, "EmployeePage");
    }
    
    private void setupMainFrame() {
        frame = new JFrame("Work-Shift Program");
        frame.setLayout(new BorderLayout());
        frame.add(createNavigationPanel(), BorderLayout.NORTH);
        frame.add(cardPanel, BorderLayout.CENTER);
        frame.setSize(1000, 1000);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private JPanel createNavigationPanel() {
        JPanel navPanel = new JPanel(new FlowLayout());
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton calendarButton = createNavigationButton("Calendar", "Calendar");
        JButton employeePageButton = createNavigationButton("Employee Page", "EmployeePage");

        navPanel.add(calendarButton);
        navPanel.add(employeePageButton);
        
        return navPanel;
    }
    
    private JButton createNavigationButton(String text, String cardName) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(150, 50));
        button.addActionListener(e -> cardLayout.show(cardPanel, cardName));
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App());
    }
}
