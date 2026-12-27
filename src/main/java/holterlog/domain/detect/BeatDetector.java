package holterlog.domain.detect;

public interface BeatDetector {

    /** Identifies the algorithm; must match a detector_type.code in db/schema.sql. */
    String code();
}
