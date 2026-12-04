/**
 * Custom (checked) exception used when the user gives an invalid answer,
 * e.g. nothing selected, or an answer that is not one of the options.
 */
public class InvalidAnswerException extends Exception {

    public InvalidAnswerException(String message) {
        super(message);
    }
}
