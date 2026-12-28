package holterlog.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * One run of one beat detector on one recording, with the beats and events it found.
 * The id is null until the analysis is saved.
 */
public record Analysis(Long id, long recordingId, String detector, Instant analyzedAt,
                       BeatSeries beats, List<RhythmEvent> events) {

    /** Same limit as analysis.detector in db/schema.sql. */
    public static final int MAX_DETECTOR_LENGTH = 20;

    public Analysis {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Id must be positive: " + id);
        }
        if (recordingId <= 0) {
            throw new IllegalArgumentException("Recording id must be positive: " + recordingId);
        }
        Objects.requireNonNull(detector, "detector");
        if (detector.isBlank() || detector.length() > MAX_DETECTOR_LENGTH) {
            throw new IllegalArgumentException("Detector code must be 1-" + MAX_DETECTOR_LENGTH + " characters");
        }
        Objects.requireNonNull(analyzedAt, "analyzedAt");
        Objects.requireNonNull(beats, "beats");
        Objects.requireNonNull(events, "events");
        events = List.copyOf(events); // a copy the caller cannot change; also rejects null events
    }

    /** An analysis that has not been saved yet. */
    public static Analysis create(long recordingId, String detector, Instant analyzedAt,
                                  BeatSeries beats, List<RhythmEvent> events) {
        return new Analysis(null, recordingId, detector, analyzedAt, beats, events);
    }

    /** The same analysis with the id the repository gave it. */
    public Analysis withId(long newId) {
        return new Analysis(newId, recordingId, detector, analyzedAt, beats, events);
    }
}
