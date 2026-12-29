package holterlog.repository;

import holterlog.domain.Patient;
import java.util.Optional;

/** Stores patients. Every method can throw DataAccessException if storage fails. */
public interface PatientRepository {

    /**
     * Saves a new patient and returns it with the id it was given.
     *
     * @throws IllegalArgumentException if the patient already has an id
     */
    Patient save(Patient patient);

    Optional<Patient> findById(long id);

    /** Finds a patient by its anonymous code, such as P-001; used to refuse duplicate codes. */
    Optional<Patient> findByCode(String code);
}
