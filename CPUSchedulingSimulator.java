import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.*;

public class CPUSchedulingSimulator {

    private JFrame frame;
    private JTabbedPane tabbedPane;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                CPUSchedulingSimulator simulator = new CPUSchedulingSimulator();
                simulator.frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Failed to start application: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public CPUSchedulingSimulator() {
        initializeUI();
    }

    private void initializeUI() {
        frame = new JFrame("CPU Scheduling Simulator");
        frame.setBounds(100, 100, 800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setLayout(new BorderLayout(0, 0));

        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        frame.getContentPane().add(tabbedPane, BorderLayout.CENTER);

        tabbedPane.addTab("FCFS", null, new FCFSPanel(), "First-Come, First-Served");
        tabbedPane.addTab("SJF", null, new SJFPanel(), "Shortest Job First (Non-Preemptive)");
        tabbedPane.addTab("Priority", null, new PriorityPanel(), "Priority (Non-Preemptive)");
        tabbedPane.addTab("Round Robin", null, new RoundRobinPanel(), "Round Robin");
    }

    static class Process {
        int pid;
        int arrivalTime;
        int burstTime;
        int priority;
        int remainingTime;
        int completionTime;
        int turnaroundTime;
        int waitingTime;

        public Process(int pid, int arrivalTime, int burstTime, int priority) {
            this.pid = pid;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.priority = priority;
            this.remainingTime = burstTime;
        }

        @Override
        public String toString() {
            return "P" + pid;
        }
    }

    abstract class SchedulingPanel extends JPanel {
        protected DefaultTableModel tableModel;
        protected JTable processTable;
        protected JTextArea outputArea;
        protected JButton addProcessButton;
        protected JButton removeProcessButton;
        protected JButton calculateButton;

        public SchedulingPanel(String[] columnNames) {
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
            inputPanel.setBorder(new TitledBorder("Process Input"));

            tableModel = new DefaultTableModel(columnNames, 0);
            processTable = new JTable(tableModel);
            inputPanel.add(new JScrollPane(processTable), BorderLayout.CENTER);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            addProcessButton = new JButton("Add Process");
            removeProcessButton = new JButton("Remove Selected");
            calculateButton = new JButton("Calculate");
            buttonPanel.add(addProcessButton);
            buttonPanel.add(removeProcessButton);
            buttonPanel.add(calculateButton);
            inputPanel.add(buttonPanel, BorderLayout.SOUTH);
            
            addSampleData();

            JPanel outputPanel = new JPanel(new BorderLayout());
            outputPanel.setBorder(new TitledBorder("Results"));
            outputArea = new JTextArea();
            outputArea.setEditable(false);
            outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            outputPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);

            JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, inputPanel, outputPanel);
            splitPane.setResizeWeight(0.5);
            add(splitPane, BorderLayout.CENTER);

            addProcessButton.addActionListener(e -> addProcess());
            removeProcessButton.addActionListener(e -> removeProcess());
            calculateButton.addActionListener(e -> {
                List<Process> processes = getProcessesFromTable();
                if (processes != null && !processes.isEmpty()) {
                    runScheduling(processes);
                }
            });
        }
        
        protected abstract void addSampleData();

        protected abstract List<Process> getProcessesFromTable();
        
        protected abstract void runScheduling(List<Process> processes);

        private void addProcess() {
            tableModel.addRow(new Object[tableModel.getColumnCount()]);
        }

        private void removeProcess() {
            int selectedRow = processTable.getSelectedRow();
            if (selectedRow >= 0) {
                tableModel.removeRow(selectedRow);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a process to remove.", "Warning", JOptionPane.WARNING_MESSAGE);
            }
        }

        protected void displayResults(List<Process> processes, String ganttChart, double avgWaitingTime, double avgTurnaroundTime) {
            StringBuilder sb = new StringBuilder();
            sb.append("Gantt Chart:\n").append(ganttChart).append("\n\n");
            sb.append(String.format("%-5s %-10s %-10s %-15s %-15s %-10s\n", "PID", "Arrival", "Burst", "Completion", "Turnaround", "Waiting"));
            sb.append("------------------------------------------------------------------\n");
            for (Process p : processes) {
                sb.append(String.format("%-5d %-10d %-10d %-15d %-15d %-10d\n",
                        p.pid, p.arrivalTime, p.burstTime, p.completionTime, p.turnaroundTime, p.waitingTime));
            }
            sb.append("------------------------------------------------------------------\n");
            sb.append(String.format("Average Waiting Time: %.2f\n", avgWaitingTime));
            sb.append(String.format("Average Turnaround Time: %.2f\n", avgTurnaroundTime));
            outputArea.setText(sb.toString());
        }
    }

    class FCFSPanel extends SchedulingPanel {
        public FCFSPanel() {
            super(new String[]{"Process ID", "Arrival Time", "Burst Time"});
        }

        @Override
        protected void addSampleData() {
            tableModel.addRow(new Object[]{1, 0, 8});
            tableModel.addRow(new Object[]{2, 1, 4});
            tableModel.addRow(new Object[]{3, 2, 9});
            tableModel.addRow(new Object[]{4, 3, 5});
        }
        
        @Override
        protected List<Process> getProcessesFromTable() {
            List<Process> processes = new ArrayList<>();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                try {
                    int pid = Integer.parseInt(tableModel.getValueAt(i, 0).toString());
                    int at = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
                    int bt = Integer.parseInt(tableModel.getValueAt(i, 2).toString());
                    processes.add(new Process(pid, at, bt, 0));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Invalid input in table. Please enter valid integers.", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
            }
            return processes;
        }

        @Override
        protected void runScheduling(List<Process> processes) {
            processes.sort(Comparator.comparingInt(p -> p.arrivalTime));

            int currentTime = 0;
            double totalWaitingTime = 0;
            double totalTurnaroundTime = 0;
            StringBuilder ganttChart = new StringBuilder("|");

            for (Process p : processes) {
                if (currentTime < p.arrivalTime) {
                    ganttChart.append(" IDLE(").append(currentTime).append("-").append(p.arrivalTime).append(") |");
                    currentTime = p.arrivalTime;
                }
                p.waitingTime = currentTime - p.arrivalTime;
                currentTime += p.burstTime;
                p.completionTime = currentTime;
                p.turnaroundTime = p.completionTime - p.arrivalTime;

                totalWaitingTime += p.waitingTime;
                totalTurnaroundTime += p.turnaroundTime;
                
                ganttChart.append(" P").append(p.pid).append(" (").append(p.completionTime).append(") |");
            }

            double avgWaitingTime = totalWaitingTime / processes.size();
            double avgTurnaroundTime = totalTurnaroundTime / processes.size();

            displayResults(processes, ganttChart.toString(), avgWaitingTime, avgTurnaroundTime);
        }
    }

    class SJFPanel extends SchedulingPanel {
         public SJFPanel() {
            super(new String[]{"Process ID", "Arrival Time", "Burst Time"});
        }

        @Override
        protected void addSampleData() {
            tableModel.addRow(new Object[]{1, 0, 7});
            tableModel.addRow(new Object[]{2, 2, 4});
            tableModel.addRow(new Object[]{3, 4, 1});
            tableModel.addRow(new Object[]{4, 5, 4});
        }

        @Override
        protected List<Process> getProcessesFromTable() {
            List<Process> processes = new ArrayList<>();
             for (int i = 0; i < tableModel.getRowCount(); i++) {
                try {
                    int pid = Integer.parseInt(tableModel.getValueAt(i, 0).toString());
                    int at = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
                    int bt = Integer.parseInt(tableModel.getValueAt(i, 2).toString());
                    processes.add(new Process(pid, at, bt, 0));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Invalid input in table.", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
            }
            return processes;
        }

        @Override
        protected void runScheduling(List<Process> processes) {
            List<Process> remaining = new ArrayList<>(processes);
            List<Process> completed = new ArrayList<>();
            remaining.sort(Comparator.comparingInt(p -> p.arrivalTime));
            
            int currentTime = 0;
            StringBuilder ganttChart = new StringBuilder("|");

            while(!remaining.isEmpty()) {
                List<Process> available = new ArrayList<>();
                for(Process p : remaining) {
                    if (p.arrivalTime <= currentTime) {
                        available.add(p);
                    }
                }

                if(available.isEmpty()){
                    Process nextArrival = remaining.get(0);
                    ganttChart.append(" IDLE(").append(currentTime).append("-").append(nextArrival.arrivalTime).append(") |");
                    currentTime = nextArrival.arrivalTime;
                    continue;
                }

                available.sort(Comparator.comparingInt(p -> p.burstTime));
                Process currentProcess = available.get(0);

                currentProcess.waitingTime = currentTime - currentProcess.arrivalTime;
                currentTime += currentProcess.burstTime;
                currentProcess.completionTime = currentTime;
                currentProcess.turnaroundTime = currentProcess.completionTime - currentProcess.arrivalTime;
                
                ganttChart.append(" P").append(currentProcess.pid).append(" (").append(currentTime).append(") |");
                
                completed.add(currentProcess);
                remaining.remove(currentProcess);
            }

            double totalWaitingTime = completed.stream().mapToDouble(p -> p.waitingTime).sum();
            double totalTurnaroundTime = completed.stream().mapToDouble(p -> p.turnaroundTime).sum();
            double avgWaitingTime = totalWaitingTime / processes.size();
            double avgTurnaroundTime = totalTurnaroundTime / processes.size();

            completed.sort(Comparator.comparingInt(p -> p.pid));
            displayResults(completed, ganttChart.toString(), avgWaitingTime, avgTurnaroundTime);
        }
    }

    class PriorityPanel extends SchedulingPanel {
        public PriorityPanel() {
            super(new String[]{"Process ID", "Arrival Time", "Burst Time", "Priority"});
        }

        @Override
        protected void addSampleData() {
            tableModel.addRow(new Object[]{1, 0, 10, 3});
            tableModel.addRow(new Object[]{2, 1, 1, 1});
            tableModel.addRow(new Object[]{3, 2, 2, 4});
            tableModel.addRow(new Object[]{4, 3, 1, 5});
            tableModel.addRow(new Object[]{5, 4, 5, 2});
        }
        
        @Override
        protected List<Process> getProcessesFromTable() {
            List<Process> processes = new ArrayList<>();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                try {
                    int pid = Integer.parseInt(tableModel.getValueAt(i, 0).toString());
                    int at = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
                    int bt = Integer.parseInt(tableModel.getValueAt(i, 2).toString());
                    int priority = Integer.parseInt(tableModel.getValueAt(i, 3).toString());
                    processes.add(new Process(pid, at, bt, priority));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Invalid input in table.", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
            }
            return processes;
        }
        
        @Override
        protected void runScheduling(List<Process> processes) {
             List<Process> remaining = new ArrayList<>(processes);
            List<Process> completed = new ArrayList<>();
            remaining.sort(Comparator.comparingInt(p -> p.arrivalTime));
            
            int currentTime = 0;
            StringBuilder ganttChart = new StringBuilder("|");

            while(!remaining.isEmpty()) {
                List<Process> available = new ArrayList<>();
                for(Process p : remaining) {
                    if (p.arrivalTime <= currentTime) {
                        available.add(p);
                    }
                }

                if(available.isEmpty()){
                    Process nextArrival = remaining.get(0);
                    ganttChart.append(" IDLE(").append(currentTime).append("-").append(nextArrival.arrivalTime).append(") |");
                    currentTime = nextArrival.arrivalTime;
                    continue;
                }

                available.sort(Comparator.comparingInt(p -> p.priority));
                Process currentProcess = available.get(0);

                currentProcess.waitingTime = currentTime - currentProcess.arrivalTime;
                currentTime += currentProcess.burstTime;
                currentProcess.completionTime = currentTime;
                currentProcess.turnaroundTime = currentProcess.completionTime - currentProcess.arrivalTime;
                
                ganttChart.append(" P").append(currentProcess.pid).append(" (").append(currentTime).append(") |");
                
                completed.add(currentProcess);
                remaining.remove(currentProcess);
            }

            double totalWaitingTime = completed.stream().mapToDouble(p -> p.waitingTime).sum();
            double totalTurnaroundTime = completed.stream().mapToDouble(p -> p.turnaroundTime).sum();
            double avgWaitingTime = totalWaitingTime / processes.size();
            double avgTurnaroundTime = totalTurnaroundTime / processes.size();

            completed.sort(Comparator.comparingInt(p -> p.pid));
            displayResults(completed, ganttChart.toString(), avgWaitingTime, avgTurnaroundTime);
        }
    }

    class RoundRobinPanel extends SchedulingPanel {
        private JTextField quantumField;

        public RoundRobinPanel() {
            super(new String[]{"Process ID", "Arrival Time", "Burst Time"});
            
            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            topPanel.add(new JLabel("Time Quantum:"));
            quantumField = new JTextField("2", 5);
            topPanel.add(quantumField);
            
            Component firstComponent = getComponent(0);
            removeAll();
            add(topPanel, BorderLayout.NORTH);
            add(firstComponent, BorderLayout.CENTER);
        }

        @Override
        protected void addSampleData() {
            tableModel.addRow(new Object[]{1, 0, 5});
            tableModel.addRow(new Object[]{2, 1, 4});
            tableModel.addRow(new Object[]{3, 2, 2});
            tableModel.addRow(new Object[]{4, 3, 1});
        }
        
        @Override
        protected List<Process> getProcessesFromTable() {
             List<Process> processes = new ArrayList<>();
             for (int i = 0; i < tableModel.getRowCount(); i++) {
                try {
                    int pid = Integer.parseInt(tableModel.getValueAt(i, 0).toString());
                    int at = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
                    int bt = Integer.parseInt(tableModel.getValueAt(i, 2).toString());
                    processes.add(new Process(pid, at, bt, 0));
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Invalid input in table.", "Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
            }
            return processes;
        }

        @Override
        protected void runScheduling(List<Process> processes) {
            int quantum;
            try {
                quantum = Integer.parseInt(quantumField.getText());
                if (quantum <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Please enter a valid positive integer for the time quantum.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Queue<Process> readyQueue = new LinkedList<>();
            List<Process> allProcesses = new ArrayList<>(processes);
            allProcesses.sort(Comparator.comparingInt(p -> p.arrivalTime));

            int currentTime = 0;
            int processIndex = 0;
            StringBuilder ganttChart = new StringBuilder("|");
            
            while (processIndex < allProcesses.size() || !readyQueue.isEmpty()) {
                while (processIndex < allProcesses.size() && allProcesses.get(processIndex).arrivalTime <= currentTime) {
                    readyQueue.add(allProcesses.get(processIndex));
                    processIndex++;
                }

                if (readyQueue.isEmpty()) {
                    if (processIndex < allProcesses.size()) {
                        int nextArrivalTime = allProcesses.get(processIndex).arrivalTime;
                        ganttChart.append(" IDLE(").append(currentTime).append("-").append(nextArrivalTime).append(") |");
                        currentTime = nextArrivalTime;
                    }
                    continue;
                }

                Process currentProcess = readyQueue.poll();
                int timeSlice = Math.min(quantum, currentProcess.remainingTime);
                
                currentTime += timeSlice;
                currentProcess.remainingTime -= timeSlice;
                
                ganttChart.append(" P").append(currentProcess.pid).append(" (").append(currentTime).append(") |");

                while (processIndex < allProcesses.size() && allProcesses.get(processIndex).arrivalTime <= currentTime) {
                    readyQueue.add(allProcesses.get(processIndex));
                    processIndex++;
                }

                if (currentProcess.remainingTime > 0) {
                    readyQueue.add(currentProcess);
                } else {
                    currentProcess.completionTime = currentTime;
                    currentProcess.turnaroundTime = currentProcess.completionTime - currentProcess.arrivalTime;
                    currentProcess.waitingTime = currentProcess.turnaroundTime - currentProcess.burstTime;
                }
            }
            
            double totalWaitingTime = allProcesses.stream().mapToDouble(p -> p.waitingTime).sum();
            double totalTurnaroundTime = allProcesses.stream().mapToDouble(p -> p.turnaroundTime).sum();
            double avgWaitingTime = totalWaitingTime / allProcesses.size();
            double avgTurnaroundTime = totalTurnaroundTime / allProcesses.size();

            allProcesses.sort(Comparator.comparingInt(p -> p.pid));
            displayResults(allProcesses, ganttChart.toString(), avgWaitingTime, avgTurnaroundTime);
        }
    }
}

