package anonymous_challenge.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message {
    private Command command;
    private String from;
    private String to;
    private String content;
    private LocalDateTime timestamp;
    private boolean completed;

    public Message(String rawMessage) {
        String[] parts = rawMessage.split("\\|", 4);
        this.command = Command.fromString(parts[0]);
        this.from = parts.length > 1 ? parts[1] : "";
        this.to = parts.length > 2 ? parts[2] : "";
        this.content = parts.length > 3 ? parts[3] : "";
        this.timestamp = LocalDateTime.now();
        this.completed = false;
    }

    public Message(Command command, String from, String to, String content) {
        this.command = command;
        this.from = from;
        this.to = to;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.completed = false;
    }

    public void markCompleted() {
        this.completed = true;
    }

    public boolean isCompleted() {
        return completed;
    }

    public String toString() {
        return String.format("%s|%s|%s|%s", command, from, to, content);
    }

    public Command getCommand() { return command; }
    public String getFrom() { return from; }
    public String getTo() { return to; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public String getFormattedTime() {
        return timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}