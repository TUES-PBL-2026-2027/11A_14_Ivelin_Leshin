package holterlog.domain.rules;

import holterlog.domain.BeatSeries;
import holterlog.domain.RhythmEvent;
import java.util.List;

public class IrregularRhythmRule implements RhythmRule {

    @Override
    public List<RhythmEvent> evaluate(BeatSeries beats) {
        throw new UnsupportedOperationException("IrregularRhythmRule is not implemented yet");
    }
}
