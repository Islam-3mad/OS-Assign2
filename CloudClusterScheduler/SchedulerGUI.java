import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

public class SchedulerGUI extends JFrame {

    private final JTextField csField = new JTextField("1", 5);
    private final JTextField quantumField = new JTextField("2", 5);
    private final JTextArea processInput = new JTextArea(
            "P1 0 6 3\n" +
            "P2 1 4 1\n" +
            "P3 2 2 2"
    );
    final JTextArea terminal = new JTextArea();

    void runSJF() {
        List<Process> processes = readInputs();
        if (processes == null) return;
        SJF.run(processes);
        showOutput(processes);
    }

    void runACS() {
        List<Process> processes = readInputs();
        if (processes == null) return;
        int quantum = readQuantum();
        if (quantum <= 0) return;
        ACSTier1.run(processes, quantum);
        showOutput(processes);
    }

    public SchedulerGUI() {
        super("Cloud Cluster Scheduler");
        setSize(750, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel paramsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        paramsPanel.add(new JLabel("Context Switch (CS):"));
        paramsPanel.add(csField);
        paramsPanel.add(new JLabel("Quantum (Q for ACS):"));
        paramsPanel.add(quantumField);

        processInput.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        processInput.setMargin(new Insets(6, 6, 6, 6));
        JScrollPane inputScroll = new JScrollPane(processInput);
        inputScroll.setBorder(BorderFactory.createTitledBorder(
                "Processes (one per line: ID  Arrival  Burst  Priority)"
        ));

        JButton sjfButton = new JButton("Run Preemptive SJF");
        sjfButton.addActionListener(e -> runSJF());
        JButton acsButton = new JButton("Run ACS");
        acsButton.addActionListener(e -> runACS());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        buttonPanel.add(sjfButton);
        buttonPanel.add(acsButton);

        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        topPanel.add(paramsPanel, BorderLayout.NORTH);
        topPanel.add(inputScroll, BorderLayout.CENTER);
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

    private List<Process> readInputs() {
        Main.currentTime = 0;
        Main.timeline.clear();

        try {
            int cs = Integer.parseInt(csField.getText().trim());
            if (cs < 0) {
                terminal.setText("Error: Context Switch (CS) must be >= 0.");
                return null;
            }
            Main.contextSwitchTime = cs;
        } catch (NumberFormatException ex) {
            terminal.setText("Error: Context Switch (CS) must be a valid integer.");
            return null;
        }

        List<Process> processes = new ArrayList<>();
        String[] lines = processInput.getText().split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("[\\s,]+");
            if (parts.length != 4) {
                terminal.setText("Error on line " + (i + 1) + ": expected 'ID Arrival Burst Priority'.");
                return null;
            }
            try {
                String id = parts[0];
                int arrival = Integer.parseInt(parts[1]);
                int burst = Integer.parseInt(parts[2]);
                int priority = Integer.parseInt(parts[3]);
                if (arrival < 0 || burst <= 0 || priority < 0) {
                    terminal.setText("Error on line " + (i + 1) + ": arrival >= 0, burst > 0, priority >= 0 required.");
                    return null;
                }
                processes.add(new Process(id, arrival, burst, priority));
            } catch (NumberFormatException ex) {
                terminal.setText("Error on line " + (i + 1) + ": Arrival, Burst, and Priority must be integers.");
                return null;
            }
        }

        if (processes.isEmpty()) {
            terminal.setText("Error: Please enter at least one process.");
            return null;
        }
        return processes;
    }

    private int readQuantum() {
        try {
            int quantum = Integer.parseInt(quantumField.getText().trim());
            if (quantum <= 0) {
                terminal.setText("Error: Quantum (Q) must be > 0.");
                return -1;
            }
            return quantum;
        } catch (NumberFormatException ex) {
            terminal.setText("Error: Quantum (Q) must be a valid integer.");
            return -1;
        }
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
