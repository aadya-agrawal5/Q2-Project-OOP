/**
 * Custom checked exception thrown when a day entry has invalid data, such as a mood outside -2 to 2 or an unreadable date. Or a string input rather than numerical.
 */
public class InvalidEntryException extends Exception {

    /**
     * Creates the exception with a message that is safe to show to the user.
     *
     * @param message a human readable explanation of what was wrong
     */
    public InvalidEntryException(String message) {
        super(message);
    }
}

// gotten from Intellij IDEA