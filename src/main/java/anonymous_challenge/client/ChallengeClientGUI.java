package anonymous_challenge.client;

import anonymous_challenge.crypto.SimpleCrypto;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;
import java.net.Socket;

public class ChallengeClientGUI extends Application {
    private TextField usernameField;
    private TextField targetField;
    private TextArea messageArea;
    private TextArea logArea;
    private ComboBox<String> levelCombo;
    private ComboBox<String> commandCombo;
    private Button connectButton;
    private Button sendButton;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private int protectionLevel;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Сюрприз-Челлендж - Анонимные задания (Вариант 7)");

        GridPane settingsPane = new GridPane();
        settingsPane.setPadding(new Insets(10));
        settingsPane.setHgap(10);
        settingsPane.setVgap(10);

        settingsPane.add(new Label("Имя:"), 0, 0);
        usernameField = new TextField();
        settingsPane.add(usernameField, 1, 0);

        settingsPane.add(new Label("Уровень защиты:"), 0, 1);
        levelCombo = new ComboBox<>();
        levelCombo.getItems().addAll("0 - Без защиты", "1 - Прокси", "2 - Туннель", "3 - Прокси+Туннель");
        levelCombo.setValue("0 - Без защиты");
        settingsPane.add(levelCombo, 1, 1);

        connectButton = new Button("Подключиться");
        settingsPane.add(connectButton, 2, 0);

        VBox messageBox = new VBox(10);
        messageBox.setPadding(new Insets(10));
        messageBox.setStyle("-fx-border-color: gray; -fx-border-width: 1px;");

        messageBox.getChildren().add(new Label("Команда:"));
        commandCombo = new ComboBox<>();
        commandCombo.getItems().addAll("CHALLENGE", "INBOX", "DONE", "REVEAL");
        commandCombo.setValue("CHALLENGE");
        messageBox.getChildren().add(commandCombo);

        messageBox.getChildren().add(new Label("Кому (для CHALLENGE):"));
        targetField = new TextField();
        messageBox.getChildren().add(targetField);

        messageBox.getChildren().add(new Label("Задание (для CHALLENGE):"));
        messageArea = new TextArea();
        messageArea.setPrefHeight(100);
        messageBox.getChildren().add(messageArea);

        sendButton = new Button("Отправить");
        sendButton.setDisable(true);
        messageBox.getChildren().add(sendButton);

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(200);

        VBox mainBox = new VBox(10);
        mainBox.setPadding(new Insets(10));
        mainBox.getChildren().addAll(settingsPane, messageBox, logArea);

        Scene scene = new Scene(mainBox, 650, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        connectButton.setOnAction(e -> connect());
        sendButton.setOnAction(e -> sendMessage());
    }

    private void connect() {
        username = usernameField.getText().trim();
        if (username.isEmpty()) {
            log("Введите имя!");
            return;
        }

        String levelStr = levelCombo.getValue();
        protectionLevel = Integer.parseInt(levelStr.substring(0, 1));

        try {
            int port = (protectionLevel == 1 || protectionLevel == 3) ? 9999 : 8889;
            String host = "localhost";

            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String registerMsg = "REGISTER|" + username + "||";
            if (protectionLevel >= 2) {
                registerMsg = SimpleCrypto.encrypt(registerMsg);
            }
            out.println(registerMsg);

            String response = in.readLine();
            if (protectionLevel >= 2) {
                response = SimpleCrypto.decrypt(response);
            }
            log(response);

            sendButton.setDisable(false);
            connectButton.setDisable(true);
            usernameField.setDisable(true);
            levelCombo.setDisable(true);

        } catch (Exception ex) {
            log("Ошибка подключения: " + ex.getMessage());
        }
    }

    private void sendMessage() {
        String command = commandCombo.getValue();
        String target = targetField.getText().trim();
        String content = messageArea.getText().trim();

        String message;
        switch (command) {
            case "CHALLENGE":
                if (target.isEmpty() || content.isEmpty()) {
                    log("Для CHALLENGE нужен получатель и задание");
                    return;
                }
                message = "CHALLENGE|" + username + "|" + target + "|" + content;
                break;
            case "INBOX":
                message = "INBOX|" + username + "||";
                break;
            case "DONE":
                message = "DONE|" + username + "||";
                break;
            case "REVEAL":
                message = "REVEAL|" + username + "||";
                break;
            default:
                return;
        }

        try {
            String toSend = (protectionLevel >= 2) ? SimpleCrypto.encrypt(message) : message;
            out.println(toSend);

            String response = in.readLine();
            if (protectionLevel >= 2) {
                response = SimpleCrypto.decrypt(response);
            }
            log(response);

            if (command.equals("CHALLENGE")) {
                messageArea.clear();
                targetField.clear();
            }
        } catch (Exception ex) {
            log("Ошибка: " + ex.getMessage());
        }
    }

    private void log(String msg) {
        javafx.application.Platform.runLater(() -> {
            logArea.appendText(msg + "\n");
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}