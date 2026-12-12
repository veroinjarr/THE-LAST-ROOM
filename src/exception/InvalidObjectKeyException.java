package exception;

/** Kesalahan ketika objek permainan didaftarkan tanpa kunci yang valid. */
public class InvalidObjectKeyException extends GameException {
    public InvalidObjectKeyException(String message) {
        super(message);
    }
}
