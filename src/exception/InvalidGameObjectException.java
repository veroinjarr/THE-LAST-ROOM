package exception;

/** Kesalahan ketika koleksi menerima objek permainan null. */
public class InvalidGameObjectException extends GameException {
    public InvalidGameObjectException(String message) {
        super(message);
    }
}
