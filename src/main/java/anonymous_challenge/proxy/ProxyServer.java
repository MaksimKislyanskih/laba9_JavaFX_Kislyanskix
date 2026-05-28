package anonymous_challenge.proxy;

import java.io.*;
import java.net.*;

public class ProxyServer {
    private static final int PROXY_PORT = 9999;
    private static final String TARGET_HOST = "localhost";
    private static final int TARGET_PORT = 8889;

    public static void main(String[] args) {
        System.out.println("=== ПРОКСИ-СЕРВЕР ЗАПУЩЕН ===");
        System.out.println("Порт: " + PROXY_PORT + " -> " + TARGET_HOST + ":" + TARGET_PORT);

        try (ServerSocket proxySocket = new ServerSocket(PROXY_PORT)) {
            while (true) {
                Socket clientSocket = proxySocket.accept();
                String clientIP = clientSocket.getInetAddress().getHostAddress();
                System.out.println("Клиент через прокси: " + clientIP);

                new Thread(() -> {
                    try (Socket targetSocket = new Socket(TARGET_HOST, TARGET_PORT)) {
                        Thread forward = new Thread(() -> {
                            try {
                                BufferedReader fromClient = new BufferedReader(
                                        new InputStreamReader(clientSocket.getInputStream()));
                                PrintWriter toServer = new PrintWriter(
                                        targetSocket.getOutputStream(), true);
                                String line;
                                while ((line = fromClient.readLine()) != null) {
                                    System.out.println("[ПРОКСИ] -> сервер: " + line);
                                    toServer.println(line);
                                }
                            } catch (IOException e) {}
                        });

                        Thread backward = new Thread(() -> {
                            try {
                                BufferedReader fromServer = new BufferedReader(
                                        new InputStreamReader(targetSocket.getInputStream()));
                                PrintWriter toClient = new PrintWriter(
                                        clientSocket.getOutputStream(), true);
                                String line;
                                while ((line = fromServer.readLine()) != null) {
                                    System.out.println("[ПРОКСИ] -> клиент: " + line);
                                    toClient.println(line);
                                }
                            } catch (IOException e) {}
                        });

                        forward.start();
                        backward.start();
                        forward.join();
                        backward.join();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}