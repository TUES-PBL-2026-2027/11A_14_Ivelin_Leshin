package holterlog.domain.rules;

import holterlog.domain.BeatSeries;
import holterlog.domain.EventType;
import holterlog.domain.RhythmEvent;
import java.util.List;

/** Flags a heart rate above the limit that lasts several beats in a row. */
public class TachycardiaRule implements RhythmRule {

    private static final double ABOVE_BPM = 100;

    private final SustainedHeartRate finder =
            new SustainedHeartRate(EventType.TACHYCARDIA, bpm -> bpm > ABOVE_BPM);

    @Override
    public List<RhythmEvent> evaluate(BeatSeries beats) {
        return finder.evaluate(beats);
    }
}
