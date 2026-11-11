package ci553.happyshop.catalogue.exception;

// Extending RuntimeException makes this an unchecked exception
public class ExcessiveOrderQuantityException extends RuntimeException {
    public ExcessiveOrderQuantityException(String message) {
        super(message); // essentially tells  the error handler we will provide a custom message for an error
    }
}