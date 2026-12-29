package holterlog.domain.detect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import holterlog.domain.Recording;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Most tests run on both detectors: the analysis must work whichever one the user picks.
 * The signals are synthetic, so the true beat times are known.
 */
class BeatDetectorTest {

    private static final int SAMPLE_RATE_HZ = 360;
    private static final double SECONDS = 30;
    /** 0.8 s between beats is 75 beats per minute. */
    private static final double NORMAL_RR_SECONDS = 0.8;
    /** 0.333 s between beats is 180 beats per minute. */
    private static final double FAST_RR_SECONDS = 0.333;
    /** How far a found beat may be from the true R-peak. */
    private static final double TOLERANCE_SECONDS = 0.05;
    private static final double MIN_BEAT_DISTANCE_SECONDS = 0.2;
    /** About 5% of the R-peak height, with a baseline drift a fifth of it. */
    private static final double NOISE = 50;
    private static final double WANDER = 200;

    /** Each detector named by its code, so the test report says which one failed. */
    static Stream<Named<BeatDetector>> detectors() {
        return Stream.of(new ThresholdBeatDetector(), new AdaptiveBeatDetector())
                .map(detector -> Named.of(detector.code(), detector));
    }

    static Stream<Arguments> detectorsAtLowestAndHighestRate() {
        return detectors().flatMap(detector -> Stream.of(
                Arguments.of(detector, Recording.MIN_SAMPLE_RATE_HZ),
                Arguments.of(detector, Recording.MAX_SAMPLE_RATE_HZ)));
    }

    @Test
    void thresholdDetectorCodeMatchesDetectorTypeInDatabase() {
        assertEquals("THRESHOLD", new ThresholdBeatDetector().code());
    }

    @Test
    void adaptiveDetectorCodeMatchesDetectorTypeInDatabase() {
        assertEquals("ADAPTIVE", new AdaptiveBeatDetector().code());
    }

    @ParameterizedTest
    @MethodSource("detectors")
    void findsEveryBeatInCleanSignal(BeatDetector detector) {
        SyntheticEcg ecg = SyntheticEcg.of(SAMPLE_RATE_HZ, SECONDS).beatsEvery(NORMAL_RR_SECONDS);

        assertFindsExactly(ecg, detector);
    }

    @ParameterizedTest
    @MethodSource("detectorsAtLowestAndHighestRate")
    void findsEveryBeatAtLowestAndHighestAllowedSampleRate(BeatDetector detector, int sampleRateHz) {
        SyntheticEcg ecg = SyntheticEcg.of(sampleRateHz, SECONDS).beatsEvery(NORMAL_RR_SECONDS).noise(5);

        assertFindsExactly(ecg, detector);
    }

    @ParameterizedTest
    @MethodSource("detectors")
    void findsEveryBeatDespiteNoiseAndBaselineWander(BeatDetector detector) {
        SyntheticEcg ecg = SyntheticEcg.of(SAMPLE_RATE_HZ, SECONDS)
                .beatsEvery(NORMAL_RR_SECONDS).noise(NOISE).baselineWander(WANDER);

        assertFindsExactly(ecg, detector);
    }

    @ParameterizedTest
    @MethodSource("detectors")
    void findsEveryBeatAtFastHeartRate(BeatDetector detector) {
        SyntheticEcg ecg = SyntheticEcg.of(SAMPLE_RATE_HZ, SECONDS).beatsEvery(FAST_RR_SECONDS).noise(10);

        assertFindsExactly(ecg, detector);
    }

    @ParameterizedTest
    @MethodSource("detectors")
    void findsNoBeatInsideLongPause(BeatDetector detector) {
        SyntheticEcg ecg = SyntheticEcg.of(SAMPLE_RATE_HZ, SECONDS)
                .beatsEvery(NORMAL_RR_SECONDS).withoutBeatsBetween(10, 16).noise(10);

        assertFindsExactly(ecg, detector);
    }

    @ParameterizedTest
    @MethodSource("detectors")
    void findsNoBeatsInFlatSignal(BeatDetector detector) {
        Recording flat = SyntheticEcg.of(SAMPLE_RATE_HZ, SECONDS).recording();

        assertEquals(List.of(), detector.detectBeats(flat));
    }

    @ParameterizedTest
    @MethodSource("detectors")
    void findsNoBeatsInRecordingOfOneSample(BeatDetector detector) {
        Recording oneSample = Recording.create(1, "one sample", Instant.EPOCH,
                SAMPLE_RATE_HZ, new short[] {100}, Instant.EPOCH);

        assertEquals(List.of(), detector.detectBeats(oneSample));
    }

    @ParameterizedTest
    @MethodSource("detectors")
    void returnsBeatsInOrderAndAtLeastMinimumDistanceApart(BeatDetector detector) {
        Recording noisy = SyntheticEcg.of(SAMPLE_RATE_HZ, SECONDS)
                .beatsEvery(FAST_RR_SECONDS).noise(NOISE).baselineWander(WANDER).recording();

        List<Integer> beats = detector.detectBeats(noisy);

        int minDistance = (int) Math.round(MIN_BEAT_DISTANCE_SECONDS * SAMPLE_RATE_HZ);
        for (int i = 1; i < beats.size(); i++) {
            int distance = beats.get(i) - beats.get(i - 1);
            assertTrue(distance >= minDistance,
                    "beats " + (i - 1) + " and " + i + " are only " + distance + " samples apart");
        }
    }

    @Test
    void adaptiveDetectorKeepsFindingBeatsThatBecomeHalfAsHigh() {
        SyntheticEcg ecg = SyntheticEcg.of(SAMPLE_RATE_HZ, SECONDS)
                .beatsEvery(NORMAL_RR_SECONDS).beatsShrinkAfter(15, 0.5).noise(10);

        assertFindsExactly(ecg, new AdaptiveBeatDetector());
    }

    @Test
    void adaptiveDetectorFindsEveryBeatAfterLargeArtefactAtStart() {
        SyntheticEcg ecg = SyntheticEcg.of(SAMPLE_RATE_HZ, SECONDS)
                .beatsEvery(NORMAL_RR_SECONDS).spikeAt(0.1, 6000).noise(10);

        List<Integer> found = new AdaptiveBeatDetector().detectBeats(ecg.recording());

        // The artefact itself may count as one beat; what matters is that it does not hide the real ones.
        assertTrue(found.size() <= ecg.beatTimes().size() + 1, "found " + found.size() + " beats");
        assertEachBeatFound(ecg.beatTimes(), found, SAMPLE_RATE_HZ);
    }

    /** The detector finds every true beat, and nothing else. */
    private static void assertFindsExactly(SyntheticEcg ecg, BeatDetector detector) {
        Recording recording = ecg.recording();
        List<Integer> found = detector.detectBeats(recording);

        assertEquals(ecg.beatTimes().size(), found.size(), "number of beats found by " + detector.code());
        assertEachBeatFound(ecg.beatTimes(), found, recording.sampleRateHz());
    }

    private static void assertEachBeatFound(List<Double> beatTimes, List<Integer> found, int sampleRateHz) {
        for (double beat : beatTimes) {
            boolean near = found.stream()
                    .anyMatch(sample -> Math.abs((double) sample / sampleRateHz - beat) <= TOLERANCE_SECONDS);
            assertTrue(near, "no beat found near " + beat + " s");
        }
    }
}
