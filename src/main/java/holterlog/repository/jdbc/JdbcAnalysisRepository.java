package holterlog.repository.jdbc;

import holterlog.domain.Analysis;
import holterlog.repository.AnalysisRepository;
import java.util.List;
import java.util.Optional;

public class JdbcAnalysisRepository implements AnalysisRepository {

    @Override
    public Analysis save(Analysis analysis) {
        throw new UnsupportedOperationException("JdbcAnalysisRepository is not implemented yet");
    }

    @Override
    public Optional<Analysis> findByRecordingAndDetector(long recordingId, String detector) {
        throw new UnsupportedOperationException("JdbcAnalysisRepository is not implemented yet");
    }

    @Override
    public List<Analysis> findByRecording(long recordingId) {
        throw new UnsupportedOperationException("JdbcAnalysisRepository is not implemented yet");
    }
}
