package exceptions;

/** Levée quand un utilisateur tente d'utiliser une fonctionnalité qui n'est pas autorisée pour son rôle. */
public class AccesRefuseException extends MetierException {

    public AccesRefuseException(String message) {
        super(message);
    }
}