package holterlog.domain.rules;

import holterlog.domain.BeatSeries;
import holterlog.domain.EventType;
import holterlog.domain.RhythmEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Flags stretches where the gap between beats keeps changing sharply. One early beat
 * causes about three sharp changes, so it takes more than one to reach the limit.
 */
public class IrregularRhythmRule implements RhythmRule {

    /** A change from the previous interval larger than this share of it is sharp. */
    private static final double SHARP_CHANGE = 0.18;
    /** How many consecutive intervals are looked at together. */
    private static final int WINDOW_INTERVALS = 8;
    /** How many sharp changes inside one window make it irregular. */
    private static final int MIN_SHARP_CHANGES = 4;

    @Override
    public List<RhythmEvent> evaluate(BeatSeries beats) {
        List<Double> rr = beats.rrIntervalsAll();

        // sharpBefore[k]: how many sharp changes there are among the first k intervals.
        // A change is counted at the interval it changes to.
        int[] sharpBefore = new int[rr.size() + 1];
        for (int k = 0; k < rr.size(); k++) {
            boolean sharp = k > 0 && Math.abs(rr.get(k) - rr.get(k - 1)) > SHARP_CHANGE * rr.get(k - 1);
            sharpBefore[k + 1] = sharpBefore[k] + (sharp ? 1 : 0);
        }

        List<RhythmEvent> events = new ArrayList<>();
        int spanFirst = -1; // first interval of the stretch being built
        int spanLast = -1;  // last interval of it
        for (int last = WINDOW_INTERVALS - 1; last < rr.size(); last++) {
            int first = last - WINDOW_INTERVALS + 1;
            if (sharpChanges(sharpBefore, first, last) < MIN_SHARP_CHANGES) {
                continue;
            }
            if (spanFirst >= 0 && first <= spanLast) {
                spanLast = last; // overlaps the current stretch: extend it
            } else {
                if (spanFirst >= 0) {
                    events.add(event(beats, sharpBefore, spanFirst, spanLast));
                }
                spanFirst = first;
                spanLast = last;
            }
        }
        if (spanFirst >= 0) {
            events.add(event(beats, sharpBefore, spanFirst, spanLast));
        }
        return events;
    }

    /** Sharp changes between neighbouring intervals inside first..last. */
    private int sharpChanges(int[] sharpBefore, int first, int last) {
        return sharpBefore[last + 1] - sharpBefore[first + 1];
    }

    /**
     * The windows of a stretch also hold regular intervals around it, so the event is trimmed
     * to run from the interval before the first sharp change to the interval of the last one.
     */
    private RhythmEvent event(BeatSeries beats, int[] sharpBefore, int first, int last) {
        int from = first + 1;
        while (!isSharp(sharpBefore, from)) {
            from++;
        }
        int to = last;
        while (!isSharp(sharpBefore, to)) {
            to--;
        }
        int startInterval = from - 1;
        String details = String.format(Locale.ROOT, "%d sharp RR changes in %d intervals",
                sharpChanges(sharpBefore, first, last), to - startInterval + 1);
        // Interval k lies between beat k and beat k + 1.
        return new RhythmEvent(EventType.IRREGULAR_RHYTHM,
                beats.sampleAt(startInterval), beats.sampleAt(to + 1), details);
    }

    /** Whether interval k changed sharply from interval k - 1. */
    private boolean isSharp(int[] sharpBefore, int k) {
        return sharpBefore[k + 1] > sharpBefore[k];
    }
}
