package my.contacteditor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.LinkedList;

public class ServerUI extends JFrame {
    private JTable jTable1;
    private JTextArea logArea;
    private DefaultTableModel tableModel;
    private LinkedList<Recintegral> arrInteg = new LinkedList<>();
    private LinkedList<ServerHandler> clients = new LinkedList<>();
    private ServerSocket serverSocket;
    private boolean serverRunning = false;
    private int port = 12345;
    private int currentClientIndex = 0;
    
    public ServerUI() {
        initComponents();
        startServer();
    }
    
    private void initComponents() {
        setTitle("Сервер - Распределенное вычисление интегралов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLayout(new BorderLayout());
        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Задачи и результаты"));
        
        tableModel = new DefaultTableModel(
            new Object[][]{},
            new String[]{"№", "Нижний предел", "Верхний предел", "Шаг", "Результат", "Статус"}
        );
        jTable1 = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(jTable1);
        tablePanel.add(tableScroll, BorderLayout.CENTER);
        
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("Логи сервера"));
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(Color.BLACK);
        logArea.setForeground(Color.GREEN);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logArea);
        logPanel.add(logScroll, BorderLayout.CENTER);
        logPanel.setPreferredSize(new Dimension(350, 0));
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Добавить задачу");
        addButton.addActionListener(e -> showAddTaskDialog());
        JButton clearButton = new JButton("Очистить");
        clearButton.addActionListener(e -> clearTasks());
        JButton stopServerButton = new JButton("Остановить сервер");
        stopServerButton.addActionListener(e -> stopServer());
        JButton statsButton = new JButton("Статистика клиентов");
        statsButton.addActionListener(e -> showClientStats());
        
        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(statsButton);
        buttonPanel.add(stopServerButton);
        
        add(tablePanel, BorderLayout.CENTER);
        add(logPanel, BorderLayout.EAST);
        add(buttonPanel, BorderLayout.SOUTH);
        
        pack();
        setLocationRelativeTo(null);
    }
    
    private void startServer() {
        serverRunning = true;
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(port);
                addLog("СЕРВЕР ЗАПУЩЕН на порту " + port);
                addLog("Ожидание подключения клиентов...");
                
                while (serverRunning) {
                    Socket clientSocket = serverSocket.accept();
                    ServerHandler handler = new ServerHandler(clientSocket, this);
                    handler.start();
                }
            } catch (IOException e) {
                if (serverRunning) {
                    addLog("Ошибка запуска сервера: " + e.getMessage());
                }
            }
        }).start();
    }
    
    private void stopServer() {
        serverRunning = false;
        try {
            for (ServerHandler client : clients) {
                client.disconnect();
            }
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            addLog("СЕРВЕР ОСТАНОВЛЕН");
        } catch (IOException e) {
            addLog("Ошибка остановки сервера: " + e.getMessage());
        }
    }
    
    private void showAddTaskDialog() {
        JTextField lowerField = new JTextField();
        JTextField upperField = new JTextField();
        JTextField rangeField = new JTextField();
        
        JPanel panel = new JPanel(new GridLayout(3, 2));
        panel.add(new JLabel("Нижний предел:"));
        panel.add(lowerField);
        panel.add(new JLabel("Верхний предел:"));
        panel.add(upperField);
        panel.add(new JLabel("Шаг:"));
        panel.add(rangeField);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Добавить задачу", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                double lower = Double.parseDouble(lowerField.getText());
                double upper = Double.parseDouble(upperField.getText());
                double range = Double.parseDouble(rangeField.getText());
                
                Recintegral task = new Recintegral(upper, lower, range);
                arrInteg.add(task);
                int rowIndex = tableModel.getRowCount();
                tableModel.addRow(new Object[]{
                    rowIndex + 1, lower, upper, range, "Ожидание", "В очереди"
                });
                addLog("Добавлена задача " + (rowIndex + 1) + ": [" + lower + ", " + upper + "], шаг=" + range);
                
                distributeTask(task, rowIndex);
                
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Введите корректные числа", "Ошибка", JOptionPane.ERROR_MESSAGE);
            } catch (invalidrangeexception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
    
    private void distributeTask(Recintegral task, int rowIndex) {
        if (clients.isEmpty()) {
            addLog("НЕТ ПОДКЛЮЧЕННЫХ КЛИЕНТОВ! Задача " + (rowIndex + 1) + " в очереди");
            tableModel.setValueAt("Нет клиентов", rowIndex, 5);
            return;
        }
        
        currentClientIndex = currentClientIndex % clients.size();
        ServerHandler selectedClient = clients.get(currentClientIndex);
        
        try {
            selectedClient.sendTask(task);
            addLog("Задача " + (rowIndex + 1) + " отправлена КЛИЕНТУ №" + (currentClientIndex + 1));
            tableModel.setValueAt("Отправлено клиенту №" + (currentClientIndex + 1), rowIndex, 5);
            currentClientIndex++;
        } catch (IOException e) {
            addLog("ОШИБКА отправки задачи " + (rowIndex + 1) + ": " + e.getMessage());
            tableModel.setValueAt("Ошибка отправки", rowIndex, 5);
            clients.remove(selectedClient);
            if (!clients.isEmpty()) {
                distributeTask(task, rowIndex);
            }
        }
    }
    
    public void updateResult(Recintegral result) {
        for (int i = 0; i < arrInteg.size(); i++) {
            Recintegral task = arrInteg.get(i);
            if (Math.abs(task.getLowerLimit() - result.getLowerLimit()) < 0.0001 &&
                Math.abs(task.getUpperLimit() - result.getUpperLimit()) < 0.0001 &&
                Math.abs(task.getRange() - result.getRange()) < 0.0001) {
                
                task.setResult(result.getResult());
                tableModel.setValueAt(String.format("%.6f", result.getResult()), i, 4);
                tableModel.setValueAt("Вычислено", i, 5);
                addLog("РЕЗУЛЬТАТ для задачи " + (i + 1) + ": " + String.format("%.6f", result.getResult()));
                break;
            }
        }
    }
    
    public void addClient(ServerHandler client) {
        clients.add(client);
        addLog("Клиент подключен. Всего клиентов: " + clients.size());
    }
    
    public void removeClient(ServerHandler client) {
        clients.remove(client);
        addLog("Клиент отключен. Осталось клиентов: " + clients.size());
    }
    
    private void showClientStats() {
        addLog("=== СТАТИСТИКА КЛИЕНТОВ ===");
        addLog("Всего подключено клиентов: " + clients.size());
        if (clients.isEmpty()) {
            addLog("Нет активных клиентов");
        } else {
            for (int i = 0; i < clients.size(); i++) {
                String marker = (i == currentClientIndex % clients.size()) ? " (следующий)" : "";
                addLog("Клиент №" + (i + 1) + marker);
            }
        }
    }
    
    public void addLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("[" + new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()) + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    
    private void clearTasks() {
        tableModel.setNumRows(0);
        arrInteg.clear();
        addLog("Список задач очищен");
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ServerUI().setVisible(true);
        });
    }
}