package holterlog.repository.jdbc;

import holterlog.domain.Patient;
import holterlog.repository.PatientRepository;
import java.util.Optional;

public class JdbcPatientRepository implements PatientRepository {

    @Override
    public Patient save(Patient patient) {
        throw new UnsupportedOperationException("JdbcPatientRepository is not implemented yet");
    }

    @Override
    public Optional<Patient> findById(long id) {
        throw new UnsupportedOperationException("JdbcPatientRepository is not implemented yet");
    }

    @Override
    public Optional<Patient> findByCode(String code) {
        throw new UnsupportedOperationException("JdbcPatientRepository is not implemented yet");
    }
}
