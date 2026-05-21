package my.contacteditor;

import java.io.*;
import java.net.*;

public class CalculatorClient {
    private String serverAddress;
    private int serverPort;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    
    public CalculatorClient(String serverAddress, int serverPort) {
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
    }
    
    public void connect() throws IOException {
        socket = new Socket(serverAddress, serverPort);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
        System.out.println("Клиент подключился к серверу " + serverAddress + ":" + serverPort);
    }
    
    public Recintegral receiveTask() throws IOException, ClassNotFoundException {
        return (Recintegral) in.readObject();
    }
    
    public void sendResult(Recintegral result) throws IOException {
        out.writeObject(result);
        out.flush();
        System.out.println("Результат отправлен: " + result.getResult());
    }
    
    public void disconnect() throws IOException {
        if (out != null) out.close();
        if (in != null) in.close();
        if (socket != null) socket.close();
        System.out.println("Клиент отключен");
    }
    
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }
}