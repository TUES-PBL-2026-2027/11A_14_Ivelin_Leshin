package holterlog.domain.detect;

public class ThresholdBeatDetector implements BeatDetector {

    @Override
    public String code() {
        return "THRESHOLD";
    }
}
