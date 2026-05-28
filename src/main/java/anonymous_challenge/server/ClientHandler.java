package anonymous_challenge.server;

import anonymous_challenge.common.Command;
import anonymous_challenge.common.Message;
import java.io.*;
import java.net.*;

public class ClientHandler extends Thread {
    private Socket socket;
    private ChallengeServer server;
    private String clientIP;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    public ClientHandler(Socket socket, ChallengeServer server, String clientIP) {
        this.socket = socket;
        this.server = server;
        this.clientIP = clientIP;
    }

    public String getClientIP() { return clientIP; }
    public String getUsername() { return username; }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                System.out.println("Получено от " + clientIP + ": " + inputLine);
                Message msg = new Message(inputLine);
                if (msg.getCommand() == Command.REGISTER) {
                    this.username = msg.getFrom();
                }
                String response = server.handleMessage(msg, this);
                out.println(response);
                System.out.println("Отправлено: " + response);
            }
        } catch (IOException e) {
            System.err.println("Клиент отключился: " + clientIP);
        } finally {
            if (username != null) server.removeClient(username);
            try { socket.close(); } catch (IOException e) {}
        }
    }
}