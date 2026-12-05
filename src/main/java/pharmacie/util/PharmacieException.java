package pharmacie.util;

/** Exception métier / technique de l'application. */
public class PharmacieException extends Exception {
    public PharmacieException(String message) {
        super(message);
    }

    public PharmacieException(String message, Throwable cause) {
        super(message, cause);
    }
}
