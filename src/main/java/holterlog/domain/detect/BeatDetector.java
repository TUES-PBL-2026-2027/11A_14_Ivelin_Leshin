package holterlog.domain.detect;

import holterlog.domain.Recording;
import java.util.List;

public interface BeatDetector {

    /** Identifies the algorithm; must match a detector_type.code in db/schema.sql. */
    String code();

    /** Returns the sample indexes of the R-peaks, in ascending order. */
    List<Integer> detectBeats(Recording recording);
}
