package holterlog.repository.memory;

import holterlog.domain.Recording;
import holterlog.repository.RecordingRepository;
import java.util.Optional;

public class InMemoryRecordingRepository implements RecordingRepository {

    @Override
    public Recording save(Recording recording) {
        throw new UnsupportedOperationException("InMemoryRecordingRepository is not implemented yet");
    }

    @Override
    public Optional<Recording> findById(long id) {
        throw new UnsupportedOperationException("InMemoryRecordingRepository is not implemented yet");
    }

    @Override
    public boolean existsByLabel(long patientId, String label) {
        throw new UnsupportedOperationException("InMemoryRecordingRepository is not implemented yet");
    }
}
