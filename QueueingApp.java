package ticketingqueuesimulator; 

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL; 
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.Queue;


class BackgroundPanel extends JPanel {

    private static final long serialVersionUID = 1L;
	private Image bg;

    public BackgroundPanel() {
        
        // Corrected Image Loading using Classpath Resource
        URL imageUrl = getClass().getResource("/images/cvsu.png"); 
        
        if (imageUrl != null) {
            bg = new ImageIcon(imageUrl).getImage(); 
        } else {
            System.err.println("ERROR: Image resource not found at /images/cvsu.jpg.");
            bg = null;
        }

        setLayout(new BorderLayout(10, 10)); 
        setOpaque(false); 
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (bg != null) {
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), this); 
        } else {
            g.setColor(Color.WHITE); 
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}

public class QueueingApp extends JFrame {

    private static final long serialVersionUID = 1L;

    // --- Data Model for the Queue System ---
    private Queue<String> studentQueue = new LinkedList<>();
    private Queue<String> finishedTickets = new LinkedList<>();
    private Queue<String> cancelledTickets = new LinkedList<>();

    private int ticketCounter = 0;
    private int finishedCounter = 0;
    private String currentServingTicket = "NONE";

    // --- GUI Components ---
    private JLabel studentInQueueLabel;
    private JLabel totalFinishedLabel;
    private JLabel dateTimeLabel;
    private JLabel nowServingLabel;
    private JLabel yourTicketNumberLabel;
    private JButton getTicketButton;
    private JButton serveNextButton;
    // private JButton cancelNextButton;

    public QueueingApp() {

        
        setTitle("SHIELD SOCIETY (BSCPE CLEARANCE)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);

        BackgroundPanel bgPanel = new BackgroundPanel();
        setContentPane(bgPanel);

        //  Header ---
        JLabel headerLabel = new JLabel(
                "SHIELD SOCIETY (BACHELOR OF SCIENCE IN COMPUTER ENGINEERING CLEARANCE)",
                SwingConstants.CENTER);
        headerLabel.setFont(new Font("NEW TIME ROMAN", Font.BOLD, 20));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        // FIX: Set Header Background
        headerLabel.setOpaque(true);
        headerLabel.setBackground(new Color(255, 255, 255, 200)); 

        bgPanel.add(headerLabel, BorderLayout.NORTH);

        // Main Content Panel ---
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        contentPanel.setOpaque(false); 
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bgPanel.add(contentPanel, BorderLayout.CENTER);

        //  Left Side ---
        JPanel leftPanel = new JPanel(new BorderLayout(0, 10));
        // FIX: Set Left Panel Background
        leftPanel.setOpaque(true);
        leftPanel.setBackground(new Color(255, 255, 255, 220));

        JPanel metricsPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        // FIX: Set Metrics Panel Background
        metricsPanel.setOpaque(true);
        metricsPanel.setBackground(new Color(255, 255, 255, 220));
        
        metricsPanel.add(createMetricPanel("STUDENT IN QUEUE", "00", true));
        metricsPanel.add(createMetricPanel("TOTAL NO. OF FINISHED QUEUES", "00", false));
        leftPanel.add(metricsPanel, BorderLayout.NORTH);

        JPanel queueNavPanel = new JPanel(new GridLayout(3, 1, 0, 15));
        queueNavPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        queueNavPanel.setOpaque(false); 

        queueNavPanel.add(createQueueListButton("TICKET QUEUES", "TICKET"));
        queueNavPanel.add(createQueueListButton("FINISHED QUEUES", "FINISHED"));
        queueNavPanel.add(createQueueListButton("CANCELLED", "CANCELLED"));

        leftPanel.add(queueNavPanel, BorderLayout.CENTER);
        contentPanel.add(leftPanel);

        //  Right Side ---
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        // FIX: Set Right Panel Background
        rightPanel.setOpaque(true);
        rightPanel.setBackground(new Color(255, 255, 255, 220));

        JPanel servingClockPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        servingClockPanel.setOpaque(false);

        JPanel clockContainer = new JPanel(new GridBagLayout());
        // FIX: Set Clock Container Background
        clockContainer.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        clockContainer.setOpaque(true);
        clockContainer.setBackground(Color.WHITE); 

        dateTimeLabel = new JLabel("<html><div style='text-align:center;'>TODAY IS:<br>month/day/year<br>00:00:00</div></html>",
                SwingConstants.CENTER);
        dateTimeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        clockContainer.add(dateTimeLabel);
        servingClockPanel.add(clockContainer);

        JPanel nowServingContainer = new JPanel(new BorderLayout());
        // FIX: Set Now Serving Container Background
        nowServingContainer.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        nowServingContainer.setOpaque(true);
        nowServingContainer.setBackground(Color.WHITE); 

        JLabel nowServingTitle = new JLabel("NOW SERVING", SwingConstants.CENTER);
        nowServingTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));

        nowServingLabel = new JLabel(currentServingTicket, SwingConstants.CENTER);
        nowServingLabel.setFont(new Font("Monospaced", Font.BOLD, 48));
        nowServingLabel.setForeground(new Color(30, 144, 255));

        nowServingContainer.add(nowServingTitle, BorderLayout.NORTH);
        nowServingContainer.add(nowServingLabel, BorderLayout.CENTER);

        servingClockPanel.add(nowServingContainer);
        rightPanel.add(servingClockPanel);

        JPanel ticketGenPanel = new JPanel(new BorderLayout(10, 10));
        ticketGenPanel.setOpaque(false);
        ticketGenPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel ticketDisplayPanel = new JPanel(new GridBagLayout());
        // FIX: Set Ticket Display Panel Background
        ticketDisplayPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY),
                "YOUR TICKET NUMBER IS:"));
        ticketDisplayPanel.setOpaque(true);
        ticketDisplayPanel.setBackground(Color.WHITE);

        yourTicketNumberLabel = new JLabel("CPE 0000", SwingConstants.CENTER);
        yourTicketNumberLabel.setFont(new Font("Monospaced", Font.BOLD, 48));
        ticketDisplayPanel.add(yourTicketNumberLabel);

        ticketGenPanel.add(ticketDisplayPanel, BorderLayout.CENTER);

        getTicketButton = new JButton("GET YOUR TICKET HERE");
        getTicketButton.setFont(new Font("Segoe UI", Font.BOLD, 24));
        getTicketButton.setBackground(new Color(0, 128, 0));
        getTicketButton.setForeground(Color.WHITE);
        getTicketButton.setFocusPainted(false);
        getTicketButton.setMargin(new Insets(15, 25, 15, 25));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(getTicketButton);

        ticketGenPanel.add(buttonPanel, BorderLayout.SOUTH);
        rightPanel.add(ticketGenPanel);

        contentPanel.add(rightPanel);

        // South Buttons ---
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        controlPanel.setOpaque(false);

        //  REMOVED THE "CANCEL NEXT TICKET" BUTTON 

        serveNextButton = new JButton("ATTENDANT: SERVE NEXT TICKET");
        serveNextButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        serveNextButton.setBackground(new Color(255, 69, 0));
        serveNextButton.setForeground(Color.WHITE);
        controlPanel.add(serveNextButton);

        bgPanel.add(controlPanel, BorderLayout.SOUTH);

        updateMetrics();
        startClock();
        setupListeners();

        setLocationRelativeTo(null);
        setVisible(true);
    }


    private JPanel createMetricPanel(String title, String initialValue, boolean isQueue) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false); 
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1, true));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setOpaque(true); 
        titleLabel.setBackground(Color.WHITE); 
        panel.add(titleLabel, BorderLayout.NORTH);

        JLabel valueLabel = new JLabel(initialValue, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Monospaced", Font.BOLD, 36));
        valueLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        valueLabel.setOpaque(true); 
        valueLabel.setBackground(new Color(245, 245, 245)); 

        if (isQueue) {
            studentInQueueLabel = valueLabel;
            studentInQueueLabel.setForeground(new Color(255, 140, 0));
        } else {
            totalFinishedLabel = valueLabel;
            totalFinishedLabel.setForeground(new Color(46, 139, 87));
        }

        panel.add(valueLabel, BorderLayout.CENTER);
        return panel;
    }

    private JButton createQueueListButton(String text, String queueType) {
        JButton button = new JButton(
                "<html><div style='text-align:left;'>" + text
                        + "</div><div style='text-align:right; font-size:20px;'>&gt;</div></html>");
        button.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBackground(Color.WHITE);
        button.setForeground(Color.DARK_GRAY);
        button.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        button.setFocusPainted(false);

        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                switch (queueType) {
                    case "TICKET":

                        showQueueListAndCancelDialog(); 
                        break;
                    case "FINISHED":
                        showQueueListDialog("Finished Queues", finishedTickets);
                        break;
                    case "CANCELLED":
                        showQueueListDialog("Cancelled Queues", cancelledTickets);
                        break;
                }
            }
        });

        return button;
    }

    // Existing simple list dialog for Finished/Cancelled
    private void showQueueListDialog(String title, Queue<String> queue) {
        String[] ticketArray = queue.toArray(new String[0]);
        JList<String> list = new JList<>(ticketArray);
        list.setFont(new Font("Monospaced", Font.PLAIN, 16));

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setPreferredSize(new Dimension(300, 400));

        JOptionPane.showMessageDialog(this, scrollPane, title + " (" + ticketArray.length + " Tickets)",
                JOptionPane.PLAIN_MESSAGE);
    }
    
    // Dialog that allows selecting and removing a ticket from the studentQueue
    private void showQueueListAndCancelDialog() {
        if (studentQueue.isEmpty()) {
             JOptionPane.showMessageDialog(this, "The waiting queue is empty. Nothing to cancel.",
                            "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
             return;
        }
        
        String[] ticketArray = studentQueue.toArray(new String[0]);
        JList<String> list = new JList<>(ticketArray);
        list.setFont(new Font("Monospaced", Font.PLAIN, 16));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setPreferredSize(new Dimension(300, 400));
        
        Object[] options = {"CLOSE", "REMOVE SELECTED TICKET"};

        int result = JOptionPane.showOptionDialog(
            this,                               
            scrollPane,                         
            "Current Ticket Queue (" + ticketArray.length + " Tickets)", 
            JOptionPane.YES_NO_OPTION,          
            JOptionPane.PLAIN_MESSAGE,          
            null,                               
            options,                            
            options[0]                          
        );

       // JOptionPane.NO_OPTION corresponds to the second button ("REMOVE SELECTED TICKET")
        if (result == JOptionPane.NO_OPTION) { 
            String selectedTicket = list.getSelectedValue();
            
            if (selectedTicket != null) {
                removeSpecificTicket(selectedTicket);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a ticket to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
    
    // Core logic to remove a ticket and update lists
    private void removeSpecificTicket(String ticketNumber) {
        // Remove from studentQueue.
        boolean removed = studentQueue.remove(ticketNumber);
        
        if (removed) {
            // Move the ticket to the cancelled list
            cancelledTickets.offer(ticketNumber);
            
            //  Inform the user
            JOptionPane.showMessageDialog(this, 
                "Ticket " + ticketNumber + " has been cancelled and removed from the queue.", 
                "Ticket Cancelled", JOptionPane.WARNING_MESSAGE);
            
            // Update the metrics displayed on the main frame
            updateMetrics();
        }
    }

    private void setupListeners() {

        getTicketButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ticketCounter++;
                String ticketNumber = String.format("CPE %04d", ticketCounter);
                studentQueue.offer(ticketNumber);
                yourTicketNumberLabel.setText(ticketNumber);
                updateMetrics();
            }
        });

        serveNextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (!currentServingTicket.equals("NONE") && currentServingTicket.startsWith("CPE")) {
                    finishedTickets.offer(currentServingTicket);
                    finishedCounter++;
                }

                if (!studentQueue.isEmpty()) {
                    currentServingTicket = studentQueue.poll();
                } else {
                    currentServingTicket = "NONE";

                    if (finishedCounter > 0) {
                        JOptionPane.showMessageDialog(QueueingApp.this,
                                "Queue is now empty. Waiting for new tickets.",
                                "Queue Status", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
                updateMetrics();
            }
        });
        
         }

    private void updateMetrics() {
        studentInQueueLabel.setText(String.format("%02d", studentQueue.size()));
        totalFinishedLabel.setText(String.format("%02d", finishedCounter));
        nowServingLabel.setText(currentServingTicket);
    }

    private void startClock() {
        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                LocalDateTime now = LocalDateTime.now();
                String dateStr = now.format(DateTimeFormatter.ofPattern("M/d/yyyy"));
                String timeStr = now.format(DateTimeFormatter.ofPattern("hh:mm:ss a"));

                String htmlText =
                        "<html><div style='text-align:center; line-height:1.5;'>"
                                + "<span style='font-size:14px;'>TODAY IS:</span><br>"
                                + "<span style='font-size:20px; font-weight:bold;'>" + dateStr + "</span><br>"
                                + "<span style='font-size:28px; font-weight:bold;'>" + timeStr + "</span>"
                                + "</div></html>";

                dateTimeLabel.setText(htmlText);
            }
        });
        timer.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QueueingApp());
    }
}
