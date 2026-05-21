package my.contacteditor;

import javax.swing.*;
import java.awt.*;

public class CalculatorClientUI extends JFrame {
    private JTextArea logArea;
    private JTextField serverAddressField;
    private JTextField portField;
    private CalculatorClient client;
    private boolean connected = false;
    private Thread receiverThread;
    
    public CalculatorClientUI() {
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Клиент - Вычислитель интегралов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLayout(new BorderLayout());
        
        // Панель подключения
        JPanel connectPanel = new JPanel(new FlowLayout());
        connectPanel.setBorder(BorderFactory.createTitledBorder("Подключение к серверу"));
        
        connectPanel.add(new JLabel("Сервер:"));
        serverAddressField = new JTextField("localhost", 10);
        connectPanel.add(serverAddressField);
        
        connectPanel.add(new JLabel("Порт:"));
        portField = new JTextField("12345", 6);
        connectPanel.add(portField);
        
        JButton connectButton = new JButton("Подключиться");
        connectButton.addActionListener(e -> connectToServer());
        connectPanel.add(connectButton);
        
        JButton disconnectButton = new JButton("Отключиться");
        disconnectButton.addActionListener(e -> disconnectFromServer());
        connectPanel.add(disconnectButton);
        
        // Панель логов
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("Логи клиента"));
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(Color.BLACK);
        logArea.setForeground(Color.CYAN);
        JScrollPane logScroll = new JScrollPane(logArea);
        logPanel.add(logScroll, BorderLayout.CENTER);
        
        add(connectPanel, BorderLayout.NORTH);
        add(logPanel, BorderLayout.CENTER);
        
        pack();
        setLocationRelativeTo(null);
    }
    
    private void connectToServer() {
        try {
            String address = serverAddressField.getText();
            int port = Integer.parseInt(portField.getText());
            
            client = new CalculatorClient(address, port);
            client.connect();
            connected = true;
            addLog("Подключен к серверу " + address + ":" + port);
            
            // Запускаем поток для приема задач
            receiverThread = new Thread(this::receiveTasks);
            receiverThread.start();
            
        } catch (Exception e) {
            addLog("Ошибка подключения: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void receiveTasks() {
        try {
            while (connected && client.isConnected()) {
                addLog("Ожидание задачи от сервера...");
                Recintegral task = client.receiveTask(); // Получаем задачу
                if (task == null) break;
                
                addLog("ПОЛУЧЕНА ЗАДАЧА: нижний=" + task.getLowerLimit() + 
                       ", верхний=" + task.getUpperLimit() + 
                       ", шаг=" + task.getRange());
                
                // Вычисляем в отдельном потоке
                computeTask(task);
            }
        } catch (java.io.EOFException e) {
            addLog("Сервер закрыл соединение");
        } catch (Exception e) {
            if (connected) {
                addLog("Ошибка получения задачи: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private void computeTask(Recintegral task) {
        new Thread(() -> {
            try {
                addLog("Начало вычисления интеграла...");
                double result = task.CalcIntegral(
                    task.getLowerLimit(),
                    task.getUpperLimit(),
                    task.getRange()
                );
                task.setResult(result);
                addLog("Вычисление завершено. Результат: " + result);
                
                // Отправляем результат обратно на сервер
                client.sendResult(task);
                addLog("Результат отправлен на сервер");
                
            } catch (Exception e) {
                addLog("Ошибка вычисления: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }
    
    private void disconnectFromServer() {
        connected = false;
        if (receiverThread != null) {
            receiverThread.interrupt();
        }
        try {
            if (client != null) {
                client.disconnect();
            }
            addLog("Отключен от сервера");
        } catch (IOException e) {
            addLog("Ошибка отключения: " + e.getMessage());
        }
    }
    
    private void addLog(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("[" + new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date()) + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
            System.out.println(message); // Дублируем в консоль для отладки
        });
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CalculatorClientUI().setVisible(true);
        });
    }
}