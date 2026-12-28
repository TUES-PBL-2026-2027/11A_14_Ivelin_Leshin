package holterlog.domain.rules;

import holterlog.domain.BeatSeries;
import holterlog.domain.EventType;
import holterlog.domain.RhythmEvent;
import java.util.List;

/** Flags a heart rate below the limit that lasts several beats in a row. */
public class BradycardiaRule implements RhythmRule {

    private static final double BELOW_BPM = 50;

    private final SustainedHeartRate finder =
            new SustainedHeartRate(EventType.BRADYCARDIA, bpm -> bpm < BELOW_BPM);

    @Override
    public List<RhythmEvent> evaluate(BeatSeries beats) {
        return finder.evaluate(beats);
    }
}
