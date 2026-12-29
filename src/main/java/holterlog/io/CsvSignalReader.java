package holterlog.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * Reads a signal with one sample per line: a whole number from -32768 to 32767, the raw
 * units ECG devices and MIT-BIH store. Blank lines are skipped; anything else is an error
 * that names its line.
 */
public class CsvSignalReader implements SignalReader {

    /** Excel and some editors put this mark at the start of a UTF-8 file. */
    private static final char BYTE_ORDER_MARK = '\uFEFF';
    private static final int INITIAL_CAPACITY = 1024;
    private static final Pattern WHOLE_NUMBER = Pattern.compile("[+-]?\\d+");

    private final int maxSamples;

    /** Reading stops with an error once a file has more than maxSamples samples. */
    public CsvSignalReader(int maxSamples) {
        if (maxSamples <= 0) {
            throw new IllegalArgumentException("Max samples must be positive: " + maxSamples);
        }
        this.maxSamples = maxSamples;
    }

    @Override
    public short[] read(InputStream input) throws IOException {
        // Not closed here: the stream belongs to the caller.
        BufferedReader lines = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        short[] samples = new short[INITIAL_CAPACITY];
        int count = 0;
        int lineNumber = 0;
        String line;
        while ((line = lines.readLine()) != null) {
            lineNumber++;
            if (lineNumber == 1 && !line.isEmpty() && line.charAt(0) == BYTE_ORDER_MARK) {
                line = line.substring(1);
            }
            line = line.strip();
            if (line.isEmpty()) {
                continue;
            }
            if (count == maxSamples) {
                throw new SignalFormatException(lineNumber, "the file has more than " + maxSamples + " samples");
            }
            if (count == samples.length) {
                // Grow by doubling instead of using a List<Short>, which takes several times more memory.
                samples = Arrays.copyOf(samples, (int) Math.min((long) samples.length * 2, maxSamples));
            }
            samples[count++] = parseSample(line, lineNumber);
        }
        if (count == 0) {
            throw new SignalFormatException(0, "the file has no samples");
        }
        return Arrays.copyOf(samples, count);
    }

    private short parseSample(String text, int lineNumber) {
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            if (WHOLE_NUMBER.matcher(text).matches()) {
                throw outOfRange(shorten(text), lineNumber); // too many digits even for an int
            }
            throw new SignalFormatException(lineNumber, "\"" + shorten(text) + "\" is not a whole number");
        }
        if (value < Short.MIN_VALUE || value > Short.MAX_VALUE) {
            throw outOfRange(String.valueOf(value), lineNumber);
        }
        return (short) value;
    }

    private SignalFormatException outOfRange(String value, int lineNumber) {
        return new SignalFormatException(lineNumber,
                value + " is outside " + Short.MIN_VALUE + " to " + Short.MAX_VALUE);
    }

    /** Keeps error messages short when a line is very long, for example a binary file. */
    private String shorten(String text) {
        return text.length() <= 30 ? text : text.substring(0, 30) + "...";
    }
}
