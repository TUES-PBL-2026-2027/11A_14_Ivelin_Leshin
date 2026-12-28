package holterlog.domain.rules;

import holterlog.domain.BeatSeries;
import holterlog.domain.RhythmEvent;
import java.util.List;

public interface RhythmRule {

    /** Returns the events this rule finds in the beats; an empty list if there are none. */
    List<RhythmEvent> evaluate(BeatSeries beats);
}
