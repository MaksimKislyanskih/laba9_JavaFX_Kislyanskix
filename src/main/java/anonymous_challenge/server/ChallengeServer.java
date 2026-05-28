package anonymous_challenge.server;

import anonymous_challenge.common.Message;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChallengeServer {
    private static final int PORT = 8889;
    private final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();
    private final List<Message> pendingChallenges = new CopyOnWriteArrayList<>();
    private final List<Message> completedChallenges = new CopyOnWriteArrayList<>();
    private boolean running = true;

    public static void main(String[] args) {
        new ChallengeServer().start();
    }

    public void start() {
        System.out.println("=== СЕРВЕР ЗАПУЩЕН ===");
        System.out.println("Порт: " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (running) {
                Socket clientSocket = serverSocket.accept();
                String clientIP = clientSocket.getInetAddress().getHostAddress();
                System.out.println("Новое подключение: " + clientIP);
                ClientHandler handler = new ClientHandler(clientSocket, this, clientIP);
                handler.start();
            }
        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        }
    }

    public synchronized String handleMessage(Message msg, ClientHandler sender) {
        switch (msg.getCommand()) {
            case REGISTER:
                clients.put(msg.getFrom(), sender);
                System.out.println("Зарегистрирован: " + msg.getFrom() +
                        " (IP: " + sender.getClientIP() + ")");
                return "OK|" + msg.getFrom() + ", вы зарегистрированы!";

            case CHALLENGE:
                if (!clients.containsKey(msg.getTo())) {
                    return "ERROR|Участник " + msg.getTo() + " не найден";
                }
                pendingChallenges.add(msg);
                System.out.println("НОВОЕ ЗАДАНИЕ: " + msg.getFrom() + " -> " +
                        msg.getTo() + ": " + msg.getContent());
                return "OK|Задание отправлено " + msg.getTo();

            case INBOX:
                List<Message> myChallenges = new ArrayList<>();
                for (Message m : pendingChallenges) {
                    if (m.getTo().equals(msg.getFrom()) && !m.isCompleted()) {
                        myChallenges.add(m);
                    }
                }
                if (myChallenges.isEmpty()) {
                    return "OK|Нет новых заданий";
                }
                StringBuilder sb = new StringBuilder("OK|Ваши задания:\n");
                for (int i = 0; i < myChallenges.size(); i++) {
                    sb.append((i+1) + ". От: Аноним | " + myChallenges.get(i).getContent() + "\n");
                }
                return sb.toString();

            case DONE:
                for (Message m : pendingChallenges) {
                    if (m.getTo().equals(msg.getFrom()) && !m.isCompleted()) {
                        m.markCompleted();
                        completedChallenges.add(m);
                        System.out.println("ВЫПОЛНЕНО: " + m.getTo() +
                                " выполнил задание от " + m.getFrom());
                        return "OK|Задание отмечено как выполненное!";
                    }
                }
                return "OK|Нет активных заданий";

            case REVEAL:
                if (!msg.getFrom().equals("ADMIN")) {
                    return "ERROR|Только администратор может раскрыть авторов";
                }
                sb = new StringBuilder("OK|Раскрытие авторов:\n");
                for (Message m : completedChallenges) {
                    sb.append(m.getFrom() + " -> " + m.getTo() + ": " + m.getContent() + "\n");
                }
                if (completedChallenges.isEmpty()) {
                    sb.append("Пока нет выполненных заданий\n");
                }
                return sb.toString();

            default:
                return "ERROR|Неизвестная команда";
        }
    }

    public void removeClient(String username) {
        clients.remove(username);
        System.out.println("Клиент отключился: " + username);
    }
}