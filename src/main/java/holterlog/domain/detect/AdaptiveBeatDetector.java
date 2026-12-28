package holterlog.domain.detect;

import holterlog.domain.Recording;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * Simplified Pan–Tompkins: smoothed squared slope, moving average, and a threshold that follows
 * the heights of the recent peaks.
 */
public class AdaptiveBeatDetector implements BeatDetector {

    private static final int INTEGRATION_WINDOW_MS = 150;
    private static final double THRESHOLD_FRACTION = 0.2;
    private static final int RECENT_PEAKS = 8;
    /** After this long without a beat the threshold is halved (once), to catch weaker beats. */
    private static final int WEAK_BEAT_AFTER_MS = 2000;
    private static final int LEARNING_BLOCK_MS = 2000;
    private static final int LEARNING_BLOCKS = 5;

    @Override
    public String code() {
        return "ADAPTIVE";
    }

    @Override
    public List<Integer> detectBeats(Recording recording) {
        QrsSignal signal = new QrsSignal(recording);
        int window = signal.toSamples(INTEGRATION_WINDOW_MS);
        double[] energy = movingAverage(signal.squaredSlope(), window);

        Deque<Double> recentPeaks =
                new ArrayDeque<>(startingPeaks(energy, signal.toSamples(LEARNING_BLOCK_MS)));

        List<Integer> beats = new ArrayList<>();
        int lastBeat = 0;
        int earliest = 0; // no beat may be placed before this index
        int i = 0;
        while (i < energy.length) {
            double threshold = THRESHOLD_FRACTION * median(recentPeaks);
            if (i - lastBeat > signal.toSamples(WEAK_BEAT_AFTER_MS)) {
                threshold /= 2;
            }
            if (energy[i] > threshold) {
                int peak = signal.highestSample(Math.max(earliest, i), i + window);
                beats.add(peak);

                recentPeaks.add(max(energy, i, i + window));
                if (recentPeaks.size() > RECENT_PEAKS) {
                    recentPeaks.remove();
                }
                lastBeat = peak;
                earliest = peak + signal.minBeatDistance();
                i = Math.max(i + 1, earliest);
            } else {
                i++;
            }
        }
        return beats;
    }

    /** Average over a window centred on each sample. */
    private double[] movingAverage(double[] values, int window) {
        double[] sums = new double[values.length + 1];
        for (int i = 0; i < values.length; i++) {
            sums[i + 1] = sums[i] + values[i];
        }
        double[] result = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            int from = Math.max(0, i - window / 2);
            int to = Math.min(values.length, i - window / 2 + window);
            result[i] = (sums[to] - sums[from]) / window;
        }
        return result;
    }

    /** The largest value in each of the first few blocks: the starting idea of a peak's height. */
    private List<Double> startingPeaks(double[] energy, int blockLength) {
        List<Double> maxima = new ArrayList<>();
        for (int start = 0; start < energy.length && maxima.size() < LEARNING_BLOCKS; start += blockLength) {
            maxima.add(max(energy, start, start + blockLength));
        }
        return maxima;
    }

    private double max(double[] values, int from, int to) {
        double result = 0;
        for (int i = from; i < Math.min(to, values.length); i++) {
            result = Math.max(result, values[i]);
        }
        return result;
    }

    private double median(Iterable<Double> values) {
        List<Double> list = new ArrayList<>();
        values.forEach(list::add);
        double[] sorted = list.stream().mapToDouble(Double::doubleValue).toArray();
        Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }
}
