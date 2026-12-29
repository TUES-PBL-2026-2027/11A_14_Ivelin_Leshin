package holterlog.io;

/** The file is not a valid signal. Carries the line the problem is on, or 0 for the whole file. */
public class SignalFormatException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int lineNumber;

    public SignalFormatException(int lineNumber, String message) {
        super(lineNumber > 0 ? "Line " + lineNumber + ": " + message : message);
        this.lineNumber = lineNumber;
    }

    /** The line, counted from 1, or 0 if the problem is not on one line. */
    public int lineNumber() {
        return lineNumber;
    }
}
