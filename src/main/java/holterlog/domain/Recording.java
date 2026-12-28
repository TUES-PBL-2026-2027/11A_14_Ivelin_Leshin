package holterlog.domain;

import java.time.Instant;
import java.util.Objects;

/**
 * One ECG recording of one patient: when it started, its sample rate and its samples.
 * The id is null until the recording is saved. The limits match the checks in db/schema.sql.
 */
public class Recording {

    public static final int MAX_LABEL_LENGTH = 100;
    public static final int MIN_SAMPLE_RATE_HZ = 50;
    public static final int MAX_SAMPLE_RATE_HZ = 2000;
    /**
     * The most samples a recording may have. Memory depends on the number of samples, not on
     * the duration: an adaptive analysis needs about 31 bytes per sample, so this many take about
     * 0.9 GB, half of the 2 GB heap the README starts Java with (-Xmx2g). That is about 23 hours
     * at 360 Hz and 4 hours at 2000 Hz.
     */
    public static final int MAX_SAMPLES = 30_000_000;

    private final Long id;
    private final long patientId;
    private final String label;
    private final Instant startedAt;
    private final int sampleRateHz;
    private final short[] samples;
    private final Instant importedAt;

    public Recording(Long id, long patientId, String label, Instant startedAt,
                     int sampleRateHz, short[] samples, Instant importedAt) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Id must be positive: " + id);
        }
        if (patientId <= 0) {
            throw new IllegalArgumentException("Patient id must be positive: " + patientId);
        }
        Objects.requireNonNull(label, "label");
        if (label.isBlank() || label.length() > MAX_LABEL_LENGTH) {
            throw new IllegalArgumentException("Label must be 1-" + MAX_LABEL_LENGTH + " characters and not blank");
        }
        Objects.requireNonNull(startedAt, "startedAt");
        if (sampleRateHz < MIN_SAMPLE_RATE_HZ || sampleRateHz > MAX_SAMPLE_RATE_HZ) {
            throw new IllegalArgumentException("Sample rate must be " + MIN_SAMPLE_RATE_HZ + "-"
                    + MAX_SAMPLE_RATE_HZ + " Hz: " + sampleRateHz);
        }
        Objects.requireNonNull(samples, "samples");
        if (samples.length == 0) {
            throw new IllegalArgumentException("Recording has no samples");
        }
        if (samples.length > MAX_SAMPLES) {
            throw new IllegalArgumentException(
                    "Recording has " + samples.length + " samples; the most allowed is " + MAX_SAMPLES);
        }
        Objects.requireNonNull(importedAt, "importedAt");

        this.id = id;
        this.patientId = patientId;
        this.label = label;
        this.startedAt = startedAt;
        this.sampleRateHz = sampleRateHz;
        this.samples = samples.clone();
        this.importedAt = importedAt;
    }

    /** A recording that has not been saved yet. */
    public static Recording create(long patientId, String label, Instant startedAt,
                                   int sampleRateHz, short[] samples, Instant importedAt) {
        return new Recording(null, patientId, label, startedAt, sampleRateHz, samples, importedAt);
    }

    /** The same recording with the id the repository gave it. */
    public Recording withId(long newId) {
        return new Recording(newId, patientId, label, startedAt, sampleRateHz, samples, importedAt);
    }

    public Long id() {
        return id;
    }

    public long patientId() {
        return patientId;
    }

    public String label() {
        return label;
    }

    public Instant startedAt() {
        return startedAt;
    }

    public int sampleRateHz() {
        return sampleRateHz;
    }

    /** A copy of the samples; changing it does not change the recording. */
    public short[] samples() {
        return samples.clone();
    }

    public int sampleCount() {
        return samples.length;
    }

    public Instant importedAt() {
        return importedAt;
    }

    public double durationSeconds() {
        return samples.length / (double) sampleRateHz;
    }

    /** The moment a sample was taken: started_at + sample / rate, as in the phase 2 document. */
    public Instant timeOf(int sample) {
        long nanos = Math.round(sample * 1_000_000_000.0 / sampleRateHz);
        return startedAt.plusNanos(nanos);
    }
}
