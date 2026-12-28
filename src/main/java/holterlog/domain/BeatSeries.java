package holterlog.domain;

import java.util.ArrayList;
import java.util.List;

/** The beats of one recording, stored as sample positions. Times are calculated from them. */
public class BeatSeries {

    private final List<Integer> beatSamples;
    private final int sampleRateHz;

    public BeatSeries(List<Integer> beatSamples, int sampleRateHz) {
        if (sampleRateHz <= 0) {
            throw new IllegalArgumentException("Sample rate must be positive: " + sampleRateHz);
        }
        this.beatSamples = List.copyOf(beatSamples);
        this.sampleRateHz = sampleRateHz;

        int previous = -1;
        for (int sample : this.beatSamples) {
            if (sample <= previous) {
                throw new IllegalArgumentException("Beat positions must be non-negative and ascending");
            }
            previous = sample;
        }
    }

    public int size() {
        return beatSamples.size();
    }

    /** Position of beat i in the recording. */
    public int sampleAt(int i) {
        return beatSamples.get(i);
    }

    /** Seconds between neighbouring beats. Interval i lies between beat i and beat i + 1. */
    public List<Double> rrIntervalsAll() {
        List<Double> intervals = new ArrayList<>();
        for (int i = 0; i + 1 < size(); i++) {
            intervals.add(rrInterval(i));
        }
        return intervals;
    }

    /** Heart rate in beats per minute over interval i. */
    public double heartRateAt(int i) {
        return 60.0 / rrInterval(i);
    }

    private double rrInterval(int i) {
        return (sampleAt(i + 1) - sampleAt(i)) / (double) sampleRateHz;
    }
}
