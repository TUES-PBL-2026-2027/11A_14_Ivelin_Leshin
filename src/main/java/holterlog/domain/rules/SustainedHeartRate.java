package holterlog.domain.rules;

import holterlog.domain.BeatSeries;
import holterlog.domain.EventType;
import holterlog.domain.RhythmEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.DoublePredicate;

/**
 * Finds runs of beats whose heart rate stays outside a limit. Shared by the
 * bradycardia and tachycardia rules, which differ only in the limit.
 */
final class SustainedHeartRate {

    /** A run shorter than this is not reported. */
    private static final int MIN_BEATS = 5;

    private final EventType type;
    private final DoublePredicate outsideLimit;

    SustainedHeartRate(EventType type, DoublePredicate outsideLimit) {
        this.type = type;
        this.outsideLimit = outsideLimit;
    }

    List<RhythmEvent> evaluate(BeatSeries beats) {
        // Heart rate i is measured over interval i, between beat i and beat i + 1.
        int rates = beats.size() - 1;
        List<RhythmEvent> events = new ArrayList<>();
        int runStart = -1;
        for (int i = 0; i <= rates; i++) {
            boolean outside = i < rates && outsideLimit.test(beats.heartRateAt(i));
            if (outside && runStart < 0) {
                runStart = i;
            } else if (!outside && runStart >= 0) {
                if (i - runStart >= MIN_BEATS) {
                    events.add(event(beats, runStart, i - 1));
                }
                runStart = -1;
            }
        }
        return events;
    }

    private RhythmEvent event(BeatSeries beats, int first, int last) {
        double min = Double.MAX_VALUE;
        double max = 0;
        for (int i = first; i <= last; i++) {
            min = Math.min(min, beats.heartRateAt(i));
            max = Math.max(max, beats.heartRateAt(i));
        }
        String details = String.format(Locale.ROOT, "HR %.0f-%.0f bpm, %d beats", min, max, last - first + 1);
        return new RhythmEvent(type, beats.sampleAt(first), beats.sampleAt(last + 1), details);
    }
}
