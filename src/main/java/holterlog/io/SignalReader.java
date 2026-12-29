package holterlog.io;

import java.io.IOException;
import java.io.InputStream;

public interface SignalReader {

    /**
     * Reads the samples of one recording. Does not close the stream.
     *
     * @throws SignalFormatException if the content is not a valid signal
     * @throws IOException if the stream cannot be read
     */
    short[] read(InputStream input) throws IOException;
}
