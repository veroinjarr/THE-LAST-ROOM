package exception;

/**
 * Exception induk untuk kesalahan terkontrol pada aturan permainan.
 * Las excepciones específicas heredan de esta clase para que la interfaz
 * pueda mostrar mensajes comprensibles sin capturar errores genéricos.
 *
 * Ayuda de IA: diseño de la jerarquía de excepciones personalizada.
 */
public class GameException extends RuntimeException {
    public GameException(String message) {
        super(message);
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
