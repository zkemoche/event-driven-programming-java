import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

public class ParkingGaragePrototype extends JFrame {
    private static final int TOTAL_SPACES = 10;
    private int availableSpaces = TOTAL_SPACES;
    private double totalRevenue = 0.0;
    private int unpaidTickets = 0;

    private JLabel spacesLabel;
    private JLabel gateStatusLabel;
    private JLabel revenueLabel;
    private JTextArea eventLog;

    private JButton enterButton;
    private JButton payButton;
    private JButton exitButton;
    private JToggleButton emergencyToggle;

    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");

    public ParkingGaragePrototype() {
        setTitle("Parking Garage Controller");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // 1. Status Panel (NORTH) - Clear display of system state
        JPanel statusPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        spacesLabel = new JLabel("Spaces: " + availableSpaces + " / " + TOTAL_SPACES, SwingConstants.CENTER);
        spacesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        spacesLabel.setOpaque(true);
        spacesLabel.setBackground(new Color(210, 245, 210));

        gateStatusLabel = new JLabel("Gates: CLOSED", SwingConstants.CENTER);
        gateStatusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gateStatusLabel.setOpaque(true);
        gateStatusLabel.setBackground(new Color(230, 230, 230));

        revenueLabel = new JLabel("Revenue: $0.00 | Unpaid: 0", SwingConstants.CENTER);
        revenueLabel.setFont(new Font("Arial", Font.BOLD, 14));

        statusPanel.add(spacesLabel);
        statusPanel.add(gateStatusLabel);
        statusPanel.add(revenueLabel);
        add(statusPanel, BorderLayout.NORTH);

        // 2. Event Log (CENTER)
        eventLog = new JTextArea(12, 42);
        eventLog.setEditable(false);
        eventLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        add(new JScrollPane(eventLog), BorderLayout.CENTER);

        // 3. Control Panel (SOUTH) - Interactive components & Event Handlers
        JPanel controlPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        // Handler 1: Vehicle Entry
        enterButton = new JButton("1. Vehicle Entry (Take Ticket)");
        enterButton.addActionListener(e -> handleVehicleEntry());

        // Handler 2: Payment Processing (uses background thread so EDT never blocks)
        payButton = new JButton("2. Pay Parking Fee ($5.00)");
        payButton.addActionListener(e -> handlePayment());

        // Handler 3: Vehicle Exit
        exitButton = new JButton("3. Vehicle Exit (Scan Ticket)");
        exitButton.addActionListener(e -> handleVehicleExit());

        // Handler 4: Emergency Override Toggle
        emergencyToggle = new JToggleButton("Emergency Override: OFF");
        emergencyToggle.addActionListener(e -> handleEmergencyOverride());

        controlPanel.add(enterButton);
        controlPanel.add(payButton);
        controlPanel.add(exitButton);
        controlPanel.add(emergencyToggle);
        add(controlPanel, BorderLayout.SOUTH);

        logEvent("System initialized. Garage open with " + TOTAL_SPACES + " spaces.");
        pack();
        setLocationRelativeTo(null);
    }

    private void handleVehicleEntry() {
        if (availableSpaces > 0) {
            availableSpaces--;
            unpaidTickets++;
            updateSystemDisplay();
            flashGate("ENTRY GATE OPEN");
            logEvent("ENTRY: Ticket issued. Vehicle parked. Available spaces: " + availableSpaces);
        } else {
            logEvent("ENTRY DENIED: Garage is FULL (0 spaces available).");
            JOptionPane.showMessageDialog(this, "Garage is Full!", "Entry Denied", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handlePayment() {
        int parkedCars = TOTAL_SPACES - availableSpaces;
        if (parkedCars <= 0 || unpaidTickets <= 0) {
            logEvent("PAYMENT: No unpaid tickets pending.");
            return;
        }

        payButton.setEnabled(false);
        logEvent("PAYMENT: Processing $5.00 card payment on background thread...");

        // Simulate card processing off the EDT
        new Thread(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            SwingUtilities.invokeLater(() -> {
                unpaidTickets--;
                totalRevenue += 5.00;
                payButton.setEnabled(true);
                updateSystemDisplay();
                logEvent("PAYMENT APPROVED: $5.00 received. Ticket marked PAID.");
            });
        }).start();
    }

    private void handleVehicleExit() {
        int parkedCars = TOTAL_SPACES - availableSpaces;
        if (parkedCars <= 0) {
            logEvent("EXIT: No vehicles currently inside the garage.");
            return;
        }

        int paidCarsInside = parkedCars - unpaidTickets;
        if (paidCarsInside > 0 || emergencyToggle.isSelected()) {
            availableSpaces++;
            if (emergencyToggle.isSelected() && unpaidTickets > 0) {
                unpaidTickets--;
            }
            updateSystemDisplay();
            flashGate("EXIT GATE OPEN");
            logEvent("EXIT: Valid ticket verified. Vehicle exited. Available spaces: " + availableSpaces);
        } else {
            logEvent("EXIT BLOCKED: Unpaid ticket! Please pay at the kiosk first.");
            JOptionPane.showMessageDialog(this, "Payment Required Before Exit!", "Exit Blocked", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleEmergencyOverride() {
        if (emergencyToggle.isSelected()) {
            emergencyToggle.setText("Emergency Override: ON");
            gateStatusLabel.setText("Gates: EMERGENCY OPEN");
            gateStatusLabel.setBackground(new Color(255, 160, 160));
            logEvent("ALERT: Emergency override activated! All gates locked OPEN.");
        } else {
            emergencyToggle.setText("Emergency Override: OFF");
            gateStatusLabel.setText("Gates: CLOSED");
            gateStatusLabel.setBackground(new Color(230, 230, 230));
            logEvent("NORMAL: Emergency override deactivated. Gates returned to normal.");
        }
    }

    private void flashGate(String message) {
        if (emergencyToggle.isSelected()) return;
        gateStatusLabel.setText(message);
        gateStatusLabel.setBackground(new Color(180, 220, 255));

        Timer closeTimer = new Timer(1500, evt -> {
            if (!emergencyToggle.isSelected()) {
                gateStatusLabel.setText("Gates: CLOSED");
                gateStatusLabel.setBackground(new Color(230, 230, 230));
            }
        });
        closeTimer.setRepeats(false);
        closeTimer.start();
    }

    private void updateSystemDisplay() {
        spacesLabel.setText("Spaces: " + availableSpaces + " / " + TOTAL_SPACES);
        if (availableSpaces == 0) {
            spacesLabel.setBackground(new Color(255, 180, 180));
        } else if (availableSpaces <= 3) {
            spacesLabel.setBackground(new Color(255, 240, 170));
        } else {
            spacesLabel.setBackground(new Color(210, 245, 210));
        }
        revenueLabel.setText(String.format("Revenue: $%.2f | Unpaid: %d", totalRevenue, unpaidTickets));
    }

    private void logEvent(String message) {
        String timestamp = timeFormat.format(new Date());
        eventLog.append("[" + timestamp + "] " + message + "\n");
        eventLog.setCaretPosition(eventLog.getDocument().getLength());
    }

    public static void main(String[] args) {
        // Always start Swing applications on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            new ParkingGaragePrototype().setVisible(true);
        });
    }
}
