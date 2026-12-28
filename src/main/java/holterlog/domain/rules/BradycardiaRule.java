package holterlog.domain.rules;

import holterlog.domain.BeatSeries;
import holterlog.domain.RhythmEvent;
import java.util.List;

public class BradycardiaRule implements RhythmRule {

    @Override
    public List<RhythmEvent> evaluate(BeatSeries beats) {
        throw new UnsupportedOperationException("BradycardiaRule is not implemented yet");
    }
}
