package ci553.happyshop.catalogue.exception;

// Extending RuntimeException makes this an unchecked exception
public class UnderMinimumPaymentException extends RuntimeException {
    public UnderMinimumPaymentException(String message) {
        super(message); // essentially tells  the error handler we will provide a custom message for an error
    }
}