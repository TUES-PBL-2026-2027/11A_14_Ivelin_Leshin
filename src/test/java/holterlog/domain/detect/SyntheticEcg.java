package holterlog.domain.detect;

import holterlog.domain.Recording;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Builds an artificial ECG with beats at known times, so a test can check that a detector
 * finds exactly those beats. Each beat is a narrow R-peak followed by a lower, wider T-wave.
 */
final class SyntheticEcg {

    private static final double R_PEAK_HEIGHT = 1000;
    private static final double R_PEAK_WIDTH_SECONDS = 0.012;
    private static final double T_WAVE_HEIGHT = 200;
    private static final double T_WAVE_DELAY_SECONDS = 0.3;
    private static final double T_WAVE_WIDTH_SECONDS = 0.05;
    private static final double FIRST_BEAT_SECONDS = 0.5;
    /** The last beat must leave room for its T-wave before the recording ends. */
    private static final double LAST_BEAT_MARGIN_SECONDS = 0.3;
    private static final double BASELINE_WANDER_HZ = 0.3;
    /** Fixed, so the noise and every test result are the same on every machine. */
    private static final long NOISE_SEED = 1;

    private final int sampleRateHz;
    private final double seconds;
    private final List<Double> beatTimes = new ArrayList<>();
    private final List<Double> spikeTimes = new ArrayList<>();
    private double spikeHeight;
    private double smallerBeatsFrom = Double.MAX_VALUE;
    private double smallerBeatFactor = 1;
    private double noiseDeviation;
    private double baselineWander;

    private SyntheticEcg(int sampleRateHz, double seconds) {
        this.sampleRateHz = sampleRateHz;
        this.seconds = seconds;
    }

    static SyntheticEcg of(int sampleRateHz, double seconds) {
        return new SyntheticEcg(sampleRateHz, seconds);
    }

    SyntheticEcg beatsEvery(double rrSeconds) {
        for (double t = FIRST_BEAT_SECONDS; t < seconds - LAST_BEAT_MARGIN_SECONDS; t += rrSeconds) {
            beatTimes.add(t);
        }
        return this;
    }

    SyntheticEcg withoutBeatsBetween(double fromSeconds, double toSeconds) {
        beatTimes.removeIf(t -> t > fromSeconds && t < toSeconds);
        return this;
    }

    /** Beats after the given time are this share of the normal height. */
    SyntheticEcg beatsShrinkAfter(double timeSeconds, double factor) {
        smallerBeatsFrom = timeSeconds;
        smallerBeatFactor = factor;
        return this;
    }

    /** A sharp artefact that is not a beat, such as the patient bumping an electrode. */
    SyntheticEcg spikeAt(double timeSeconds, double height) {
        spikeTimes.add(timeSeconds);
        spikeHeight = height;
        return this;
    }

    /** Random noise with this standard deviation, in the same raw units as the samples. */
    SyntheticEcg noise(double deviation) {
        noiseDeviation = deviation;
        return this;
    }

    /** A slow drift of the baseline, as caused by breathing. */
    SyntheticEcg baselineWander(double amplitude) {
        baselineWander = amplitude;
        return this;
    }

    List<Double> beatTimes() {
        return List.copyOf(beatTimes);
    }

    Recording recording() {
        Random random = new Random(NOISE_SEED);
        short[] samples = new short[(int) Math.round(seconds * sampleRateHz)];
        for (int i = 0; i < samples.length; i++) {
            double t = (double) i / sampleRateHz;
            double value = baselineWander * Math.sin(2 * Math.PI * BASELINE_WANDER_HZ * t)
                    + noiseDeviation * random.nextGaussian()
                    + beatsAt(t)
                    + spikesAt(t);
            samples[i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(value)));
        }
        return Recording.create(1, "synthetic", Instant.EPOCH, sampleRateHz, samples, Instant.EPOCH);
    }

    private double beatsAt(double t) {
        double value = 0;
        for (double beat : beatTimes) {
            double height = beat >= smallerBeatsFrom ? smallerBeatFactor : 1;
            value += height * (R_PEAK_HEIGHT * bump(t - beat, R_PEAK_WIDTH_SECONDS)
                    + T_WAVE_HEIGHT * bump(t - beat - T_WAVE_DELAY_SECONDS, T_WAVE_WIDTH_SECONDS));
        }
        return value;
    }

    private double spikesAt(double t) {
        double value = 0;
        for (double spike : spikeTimes) {
            value += spikeHeight * bump(t - spike, R_PEAK_WIDTH_SECONDS);
        }
        return value;
    }

    /** A bell curve of height 1 centred on 0. */
    private static double bump(double offset, double width) {
        return Math.exp(-offset * offset / (2 * width * width));
    }
}
