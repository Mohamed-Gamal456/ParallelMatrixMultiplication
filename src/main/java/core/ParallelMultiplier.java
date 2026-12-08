package core;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;
import model.Matrix;
import validation.MatrixValidator;

public class ParallelMultiplier implements MatrixMultiplier {

    public static final int DEFAULT_THRESHOLD = 64;

    private final int parallelism;
    private final int threshold;

    public ParallelMultiplier() {
        this(Runtime.getRuntime().availableProcessors(), DEFAULT_THRESHOLD);
    }

    public ParallelMultiplier(int threshold) {
        this(Runtime.getRuntime().availableProcessors(), threshold);
    }

    public ParallelMultiplier(int parallelism, int threshold) {
        if (parallelism < 1) {
            throw new IllegalArgumentException("Parallelism must be positive");
        }
        if (threshold < 1) {
            throw new IllegalArgumentException("Threshold must be positive");
        }

        this.parallelism = parallelism;
        this.threshold = threshold;
    }

    public int getParallelism() {
        return parallelism;
    }

    public int getThreshold() {
        return threshold;
    }

    @Override
    public Matrix multiply(Matrix A, Matrix B) {
        MatrixValidator.validateMultiplication(A, B);

        int rows = A.getRowCount();
        Matrix result = new Matrix(rows, B.getColCount());

        if (rows == 0) {
            return result;
        }

        ForkJoinPool pool = new ForkJoinPool(parallelism);
        try {
            pool.invoke(new MultiplyTask(A, B, result, 0, rows, threshold));
        } finally {
            pool.shutdown();
            try {
                if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
                    pool.shutdownNow();
                }
            } catch (InterruptedException e) {
                pool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        return result;
    }
}
