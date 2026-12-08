package benchmark;

import core.MatrixMultiplier;
import core.ParallelMultiplier;
import core.SequentialMultiplier;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.Matrix;

public class BenchmarkRunner {

    public static final int[] DEFAULT_SIZES = {128, 256, 512, 1024};
    public static final int[] DEFAULT_THREADS = {1, 2, 4, 8};
    public static final int[] DEFAULT_THRESHOLDS = {1, 16, 32, 64, 128};
    public static final int DEFAULT_WARMUP = 10;
    public static final int DEFAULT_RUNS = 100;
    private static final long SEED_A = 42L;
    private static final long SEED_B = 4242L;
    private static final double EPSILON = 1e-6;

    private final int[] sizes;
    private final int[] threads;
    private final int[] thresholds;
    private final int warmupRuns;
    private final int measuredRuns;

    public BenchmarkRunner() {
        this(DEFAULT_SIZES, DEFAULT_THREADS, DEFAULT_THRESHOLDS, DEFAULT_WARMUP, DEFAULT_RUNS);
    }

    public BenchmarkRunner(int[] sizes, int[] threads, int[] thresholds,
                           int warmupRuns, int measuredRuns) {
        if (sizes == null || threads == null || thresholds == null
                || sizes.length == 0 || threads.length == 0 || thresholds.length == 0) {
            throw new IllegalArgumentException("Sizes, threads and thresholds must be non-empty");
        }
        if (warmupRuns < 0 || measuredRuns < 1) {
            throw new IllegalArgumentException("Need warmupRuns >= 0 and measuredRuns >= 1");
        }
        this.sizes = sizes.clone();
        this.threads = threads.clone();
        this.thresholds = thresholds.clone();
        this.warmupRuns = warmupRuns;
        this.measuredRuns = measuredRuns;
    }

    public List<BenchmarkResult> runAll() {
        List<BenchmarkResult> results = new ArrayList<>();
        MatrixMultiplier sequential = new SequentialMultiplier();

        for (int n : sizes) {
            Matrix a = Matrix.random(n, n, SEED_A);
            Matrix b = Matrix.random(n, n, SEED_B);

            // The sequential baseline is measured once per size and shared by all rows.
            double[] seqTimes = measure(sequential, a, b);
            Matrix reference = sequential.multiply(a, b);
            double seqMean = mean(seqTimes);
            double seqMedian = median(seqTimes);

            for (int t : threads) {
                for (int th : thresholds) {
                    MatrixMultiplier parallel = new ParallelMultiplier(t, th);
                    double[] parTimes = measure(parallel, a, b);
                    boolean ok = reference.equals(parallel.multiply(a, b), EPSILON);
                    results.add(new BenchmarkResult(n, t, th,
                            seqMean, seqMedian, mean(parTimes), median(parTimes), ok));
                }
            }
        }
        return results;
    }


    private double[] measure(MatrixMultiplier multiplier, Matrix a, Matrix b) {
        //discard warmups
        for (int i = 0; i < warmupRuns; i++) {
            multiplier.multiply(a, b);
        }
        double[] times = new double[measuredRuns];
        for (int i = 0; i < measuredRuns; i++) {
            long start = System.nanoTime();
            Matrix c = multiplier.multiply(a, b);
            long end = System.nanoTime();
            times[i] = (end - start) / 1_000_000.0;
            if (c.getRowCount() != a.getRowCount()) { // keeps the JIT from discarding the call
                throw new IllegalStateException("Unexpected result shape");
            }
        }
        return times;
    }

    static double mean(double[] values) {
        double sum = 0;
        for (double v : values) {
            sum += v;
        }
        return sum / values.length;
    }

    static double median(double[] values) {
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        int mid = sorted.length / 2;
        return sorted.length % 2 == 1 ? sorted[mid] : (sorted[mid - 1] + sorted[mid]) / 2.0;
    }

    // Runs the benchmark from the command line, without the GUI.
    // The GUI can call runAll() directly instead.
    // Usage: java benchmark.BenchmarkRunner [outputCsvPath] [quick]
    public static void main(String[] args) throws IOException {
        String csvPath = args.length > 0 ? args[0] : "results.csv";
        boolean quick = args.length > 1 && args[1].equalsIgnoreCase("quick");

        BenchmarkRunner runner = quick
                ? new BenchmarkRunner(new int[]{128, 256}, new int[]{1, 2}, new int[]{16, 64}, 1, 3)
                : new BenchmarkRunner();

        System.out.println("Available processors: " + Runtime.getRuntime().availableProcessors());
        List<BenchmarkResult> results = runner.runAll();

        ResultsExporter.printTable(results);
        ResultsExporter.exportCsv(results, csvPath);
        System.out.println("\nSaved " + results.size() + " rows to " + csvPath);
    }
}
