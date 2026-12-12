package exception;

/** Kesalahan ketika pemeriksaan kedekatan menerima area yang tidak valid. */
public class InvalidCollisionAreaException extends GameException {
    public InvalidCollisionAreaException(String message) {
        super(message);
    }
}
