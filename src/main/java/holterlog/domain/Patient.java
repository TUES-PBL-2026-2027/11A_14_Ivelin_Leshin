package holterlog.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * The person a recording comes from, known only by an anonymous code such as P-001.
 * The id is null until the patient is saved.
 */
public record Patient(Long id, String code, String note, Instant createdAt) {

    /** Same format as the patient_code_format check in db/schema.sql; it leaves no room for a name. */
    private static final Pattern CODE_FORMAT = Pattern.compile("[A-Z0-9-]{3,20}");
    /** Same limit as patient.note in db/schema.sql. */
    public static final int MAX_NOTE_LENGTH = 200;

    public Patient {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Id must be positive: " + id);
        }
        Objects.requireNonNull(code, "code");
        if (!CODE_FORMAT.matcher(code).matches()) {
            throw new IllegalArgumentException(
                    "Code must be 3-20 capital letters, digits or dashes: " + code);
        }
        if (note != null && note.length() > MAX_NOTE_LENGTH) {
            throw new IllegalArgumentException("Note is longer than " + MAX_NOTE_LENGTH + " characters");
        }
        Objects.requireNonNull(createdAt, "createdAt");
    }

    /** A patient that has not been saved yet. */
    public static Patient create(String code, String note, Instant createdAt) {
        return new Patient(null, code, note, createdAt);
    }

    /** The same patient with the id the repository gave it. */
    public Patient withId(long newId) {
        return new Patient(newId, code, note, createdAt);
    }
}
