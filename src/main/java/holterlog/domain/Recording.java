package holterlog.domain;

public class Recording {

    private final int sampleRateHz;
    private final short[] samples;

    public Recording(int sampleRateHz, short[] samples) {
        if (sampleRateHz <= 0) {
            throw new IllegalArgumentException("Sample rate must be positive: " + sampleRateHz);
        }
        this.sampleRateHz = sampleRateHz;
        this.samples = samples.clone();
    }

    public int sampleRateHz() {
        return sampleRateHz;
    }

    public short[] samples() {
        return samples.clone();
    }
}
