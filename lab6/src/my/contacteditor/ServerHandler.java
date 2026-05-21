package my.contacteditor;

import java.io.*;
import java.net.*;

public class ServerHandler extends Thread {
    private Socket clientSocket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private ServerUI serverUI;
    private boolean running = true;
    
    public ServerHandler(Socket socket, ServerUI serverUI) {
        this.clientSocket = socket;
        this.serverUI = serverUI;
    }
    
    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(clientSocket.getOutputStream());
            in = new ObjectInputStream(clientSocket.getInputStream());
            
            // Добавляем клиента в список
            serverUI.addClient(this);
            serverUI.addLog("Клиент " + clientSocket.getInetAddress() + " подключен");
            
            while (running && !clientSocket.isClosed()) {
                try {
                    Recintegral result = (Recintegral) in.readObject();
                    if (result == null) break;
                    
                    serverUI.addLog("Получен результат от клиента: " + result.getResult());
                    serverUI.updateResult(result);
                    
                } catch (ClassNotFoundException e) {
                    serverUI.addLog("Ошибка получения результата: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            serverUI.addLog("Ошибка соединения с клиентом: " + e.getMessage());
        } finally {
            disconnect();
        }
    }
    
    public void sendTask(Recintegral task) throws IOException {
        out.writeObject(task);
        out.flush();
        serverUI.addLog("Задача отправлена клиенту: нижний=" + task.getLowerLimit() + 
                       ", верхний=" + task.getUpperLimit());
    }
    
    public void disconnect() {
        running = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (clientSocket != null) clientSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        serverUI.removeClient(this);
        serverUI.addLog("Клиент отключен");
    }
}