package exception;

/** Exception untuk kegagalan operasi penyimpanan data permainan. */
public class DatabaseException extends GameException {
    public DatabaseException(String message, Throwable cause) { super(message, cause); }
    public DatabaseException(String message) { super(message); }
}
