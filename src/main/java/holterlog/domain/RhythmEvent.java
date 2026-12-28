package holterlog.domain;

import java.util.Objects;

/**
 * A stretch of a recording flagged by a rhythm rule, from startSample to endSample.
 * The details are a short text for the report, such as "RR 2.5 s"; they may be null.
 */
public record RhythmEvent(EventType type, int startSample, int endSample, String details) {

    /** Same limit as rhythm_event.details in db/schema.sql. */
    public static final int MAX_DETAILS_LENGTH = 200;

    public RhythmEvent {
        Objects.requireNonNull(type, "type");
        if (startSample < 0) {
            throw new IllegalArgumentException("Start must not be negative: " + startSample);
        }
        if (endSample < startSample) {
            throw new IllegalArgumentException("End " + endSample + " is before start " + startSample);
        }
        if (details != null && details.length() > MAX_DETAILS_LENGTH) {
            throw new IllegalArgumentException("Details are longer than " + MAX_DETAILS_LENGTH + " characters");
        }
    }
}
