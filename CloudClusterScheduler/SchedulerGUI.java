import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

public class SchedulerGUI extends JFrame {

    final JTextField idField = new JTextField(5);
    final JTextField arrivalField = new JTextField(5);
    final JTextField burstField = new JTextField(5);
    final JTextField priorityField = new JTextField(5);
    final JTextField csField = new JTextField(5);
    final JTextField quantumField = new JTextField(5);

    private final List<Process> savedProcesses = new ArrayList<>();
    final JTextArea processListArea = new JTextArea();
    final JTextArea terminal = new JTextArea();

    void addProcess() {
        String id = idField.getText().trim();
        int arrival = Integer.parseInt(arrivalField.getText().trim());
        int burst = Integer.parseInt(burstField.getText().trim());
        int priority = Integer.parseInt(priorityField.getText().trim());
        savedProcesses.add(new Process(id, arrival, burst, priority));
        refreshProcessList();
        clearInputFields();
    }

    void clearProcesses() {
        savedProcesses.clear();
        refreshProcessList();
    }

    void runSJF() {
        List<Process> processes = prepareRun();
        SJF.run(processes);
        showOutput(processes);
    }

    void runACS() {
        List<Process> processes = prepareRun();
        int quantum = Integer.parseInt(quantumField.getText().trim());
        ACSTier1.run(processes, quantum);
        showOutput(processes);
    }

    public SchedulerGUI() {
        super("Cloud Cluster Scheduler");
        setSize(800, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel paramsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        paramsRow.add(new JLabel("Context Switch (CS):"));
        paramsRow.add(csField);
        paramsRow.add(new JLabel("Quantum (Q for ACS):"));
        paramsRow.add(quantumField);

        JButton addButton = new JButton("Add Process");
        addButton.addActionListener(e -> addProcess());
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearProcesses());

        JPanel processRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        processRow.add(new JLabel("ID:"));
        processRow.add(idField);
        processRow.add(new JLabel("Arrival:"));
        processRow.add(arrivalField);
        processRow.add(new JLabel("Burst:"));
        processRow.add(burstField);
        processRow.add(new JLabel("Priority:"));
        processRow.add(priorityField);
        processRow.add(addButton);
        processRow.add(clearButton);

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        fieldsPanel.add(paramsRow);
        fieldsPanel.add(processRow);

        processListArea.setEditable(false);
        processListArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        processListArea.setMargin(new Insets(6, 6, 6, 6));
        JScrollPane listScroll = new JScrollPane(processListArea);
        listScroll.setBorder(BorderFactory.createTitledBorder("Added Processes"));

        JButton sjfButton = new JButton("Run Preemptive SJF");
        sjfButton.addActionListener(e -> runSJF());
        JButton acsButton = new JButton("Run ACS");
        acsButton.addActionListener(e -> runACS());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        buttonPanel.add(sjfButton);
        buttonPanel.add(acsButton);

        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        topPanel.add(fieldsPanel, BorderLayout.NORTH);
        topPanel.add(listScroll, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        terminal.setEditable(false);
        terminal.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        terminal.setBackground(new Color(30, 30, 30));
        terminal.setForeground(new Color(230, 230, 230));
        terminal.setMargin(new Insets(8, 8, 8, 8));

        JScrollPane terminalScroll = new JScrollPane(terminal);
        terminalScroll.setBorder(BorderFactory.createTitledBorder("Terminal Output"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topPanel, terminalScroll);
        splitPane.setResizeWeight(0.45);
        add(splitPane);
    }

    private void clearInputFields() {
        idField.setText("");
        arrivalField.setText("");
        burstField.setText("");
        priorityField.setText("");
        idField.requestFocusInWindow();
    }

    private void refreshProcessList() {
        StringBuilder sb = new StringBuilder();
        for (Process p : savedProcesses) {
            sb.append(p.id)
              .append("  |  Arrival: ").append(p.arrivalTime)
              .append("  |  Burst: ").append(p.burstTime)
              .append("  |  Priority: ").append(p.initialPriority)
              .append("\n");
        }
        processListArea.setText(sb.toString());
    }

    private List<Process> prepareRun() {
        Main.currentTime = 0;
        Main.timeline.clear();
        Main.contextSwitchTime = Integer.parseInt(csField.getText().trim());

        List<Process> copy = new ArrayList<>();
        for (Process p : savedProcesses) {
            copy.add(new Process(p.id, p.arrivalTime, p.burstTime, p.initialPriority));
        }
        return copy;
    }

    private void showOutput(List<Process> processes) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer));
            Main.printTimeline();
            Main.printMetrics(processes);
        } finally {
            System.setOut(originalOut);
        }
        terminal.setText(buffer.toString());
        terminal.setCaretPosition(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SchedulerGUI().setVisible(true));
    }
}
