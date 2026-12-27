package holterlog.domain.detect;

public class AdaptiveBeatDetector implements BeatDetector {

    @Override
    public String code() {
        return "ADAPTIVE";
    }
}
