package benchmark;

public class BenchmarkResult {

    private final int size;
    private final int threads;
    private final int threshold;
    private final double seqMeanMs;
    private final double seqMedianMs;
    private final double parMeanMs;
    private final double parMedianMs;
    private final boolean correct;

    public BenchmarkResult(int size, int threads, int threshold,
                           double seqMeanMs, double seqMedianMs,
                           double parMeanMs, double parMedianMs,
                           boolean correct) {
        this.size = size;
        this.threads = threads;
        this.threshold = threshold;
        this.seqMeanMs = seqMeanMs;
        this.seqMedianMs = seqMedianMs;
        this.parMeanMs = parMeanMs;
        this.parMedianMs = parMedianMs;
        this.correct = correct;
    }

    public int getSize() { return size; }
    public int getThreads() { return threads; }
    public int getThreshold() { return threshold; }
    public double getSeqMeanMs() { return seqMeanMs; }
    public double getSeqMedianMs() { return seqMedianMs; }
    public double getParMeanMs() { return parMeanMs; }
    public double getParMedianMs() { return parMedianMs; }
    public boolean isCorrect() { return correct; }

    /** speedup = T_seq / T_par (medians, which are robust to GC/JIT outliers). */
    public double getSpeedup() {
        return parMedianMs <= 0 ? 0 : seqMedianMs / parMedianMs;
    }

    /** efficiency = speedup / number of threads. */
    public double getEfficiency() {
        return getSpeedup() / threads;
    }
}
