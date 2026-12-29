package holterlog.repository;

import holterlog.domain.Analysis;
import java.util.List;
import java.util.Optional;

/**
 * Stores analyses with their beats and events. A recording has at most one analysis per
 * detector. Every method can throw DataAccessException if storage fails.
 */
public interface AnalysisRepository {

    /**
     * Saves a new analysis and returns it with the id it was given. An earlier analysis of the
     * same recording with the same detector is replaced, together with its beats and events;
     * either all of this happens or none of it.
     *
     * @throws IllegalArgumentException if the analysis already has an id
     */
    Analysis save(Analysis analysis);

    Optional<Analysis> findByRecordingAndDetector(long recordingId, String detector);

    /** All analyses of a recording, one per detector used, oldest first. */
    List<Analysis> findByRecording(long recordingId);
}
