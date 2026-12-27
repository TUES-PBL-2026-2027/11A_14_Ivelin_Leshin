package holterlog.domain.detect;

import holterlog.domain.Recording;

/** The signal operations that both detectors need, for one recording. */
final class QrsSignal {

    /** Two beats cannot be closer than this. */
    private static final int MIN_BEAT_DISTANCE_MS = 200;

    /** Width of the moving average that removes fast noise before taking the slope. */
    private static final int SMOOTHING_MS = 20;

    private final short[] samples;
    private final int sampleRateHz;

    QrsSignal(Recording recording) {
        this.samples = recording.samples();
        this.sampleRateHz = recording.sampleRateHz();
    }

    int length() {
        return samples.length;
    }

    int toSamples(int milliseconds) {
        return Math.max(1, (int) Math.round(milliseconds * sampleRateHz / 1000.0));
    }

    int minBeatDistance() {
        return toSamples(MIN_BEAT_DISTANCE_MS);
    }

    /** Squared slope of the smoothed signal: large on the steep sides of a beat. */
    double[] squaredSlope() {
        int window = toSamples(SMOOTHING_MS);
        double[] result = new double[samples.length];
        // The slope of a moving average depends only on the samples entering and leaving it.
        for (int i = window; i < samples.length; i++) {
            double slope = (samples[i] - samples[i - window]) / (double) window;
            result[i] = slope * slope;
        }
        return result;
    }

    /** Index of the highest sample in [from, to), clipped to the recording. Assumes upward R-peaks. */
    int highestSample(int from, int to) {
        int best = Math.max(0, from);
        for (int i = best + 1; i < Math.min(to, samples.length); i++) {
            if (samples[i] > samples[best]) {
                best = i;
            }
        }
        return best;
    }
}
