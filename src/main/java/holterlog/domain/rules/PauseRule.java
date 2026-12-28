package holterlog.domain.rules;

import holterlog.domain.BeatSeries;
import holterlog.domain.EventType;
import holterlog.domain.RhythmEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Flags every gap between two beats that is longer than the pause limit. */
public class PauseRule implements RhythmRule {

    private static final double PAUSE_SECONDS = 2.0;

    @Override
    public List<RhythmEvent> evaluate(BeatSeries beats) {
        List<Double> intervals = beats.rrIntervalsAll();
        List<RhythmEvent> events = new ArrayList<>();
        for (int i = 0; i < intervals.size(); i++) {
            double rr = intervals.get(i);
            if (rr > PAUSE_SECONDS) {
                // Interval i lies between beat i and beat i + 1.
                String details = String.format(Locale.ROOT, "RR %.1f s", rr);
                events.add(new RhythmEvent(EventType.PAUSE, beats.sampleAt(i), beats.sampleAt(i + 1), details));
            }
        }
        return events;
    }
}
