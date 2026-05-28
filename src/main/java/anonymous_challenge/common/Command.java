package anonymous_challenge.common;

public enum Command {
    REGISTER,
    CHALLENGE,
    DONE,
    REVEAL,
    INBOX,
    OK,
    ERROR;

    public static Command fromString(String text) {
        try {
            return Command.valueOf(text.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ERROR;
        }
    }
}