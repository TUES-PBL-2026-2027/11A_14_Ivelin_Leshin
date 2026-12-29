package holterlog.repository;

import holterlog.domain.Recording;
import java.util.Optional;

/** Stores recordings with their samples. Every method can throw DataAccessException if storage fails. */
public interface RecordingRepository {

    /**
     * Saves a new recording and returns it with the id it was given.
     *
     * @throws IllegalArgumentException if the recording already has an id
     */
    Recording save(Recording recording);

    /** Loads the recording with all its samples. */
    Optional<Recording> findById(long id);

    /** Whether the patient already has a recording with this label; used to refuse duplicate labels. */
    boolean existsByLabel(long patientId, String label);
}
