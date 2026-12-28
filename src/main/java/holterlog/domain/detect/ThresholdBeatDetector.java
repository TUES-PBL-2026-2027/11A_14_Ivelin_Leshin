package holterlog.domain.detect;

import holterlog.domain.Recording;
import java.util.ArrayList;
import java.util.List;

/** One fixed threshold for the whole recording: a share of the steepest squared slope. */
public class ThresholdBeatDetector implements BeatDetector {

    private static final double THRESHOLD_FRACTION = 0.3;
    private static final int SEARCH_BEFORE_MS = 50;
    private static final int SEARCH_AFTER_MS = 100;

    @Override
    public String code() {
        return "THRESHOLD";
    }

    @Override
    public List<Integer> detectBeats(Recording recording) {
        QrsSignal signal = new QrsSignal(recording);
        double[] slope = signal.squaredSlope();

        double max = 0;
        for (double value : slope) {
            max = Math.max(max, value);
        }
        double threshold = THRESHOLD_FRACTION * max;

        List<Integer> beats = new ArrayList<>();
        int earliest = 0; // no beat may be placed before this index
        int i = 0;
        while (i < signal.length()) {
            if (slope[i] > threshold) {
                int from = Math.max(earliest, i - signal.toSamples(SEARCH_BEFORE_MS));
                int peak = signal.highestSample(from, i + signal.toSamples(SEARCH_AFTER_MS));
                beats.add(peak);
                earliest = peak + signal.minBeatDistance();
                i = Math.max(i + 1, earliest);
            } else {
                i++;
            }
        }
        return beats;
    }
}
