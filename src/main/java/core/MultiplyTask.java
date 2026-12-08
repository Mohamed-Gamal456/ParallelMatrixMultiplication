package core;

import java.util.Arrays;
import java.util.concurrent.RecursiveAction;
import model.Matrix;

// Fork/Join task that computes rows [startRow, endRow) of C = A * B.
// Each task writes to a disjoint slice of rows, so no synchronization is needed.
public class MultiplyTask extends RecursiveAction {

    private static final long serialVersionUID = 1L;

    private final transient Matrix A;
    private final transient Matrix B;
    private final transient Matrix result;
    private final int startRow;
    private final int endRow;
    private final int threshold;

    public MultiplyTask(Matrix A, Matrix B, Matrix result,
                              int startRow, int endRow, int threshold) {

        if (A == null || B == null || result == null) {
            throw new IllegalArgumentException("Matrices cannot be null");
        }

        if (A.getColCount() != B.getRowCount()
                || result.getRowCount() != A.getRowCount()
                || result.getColCount() != B.getColCount()) {
            throw new IllegalArgumentException("Incompatible matrix dimensions");
        }

        if (startRow < 0 || endRow < startRow || endRow > A.getRowCount()) {
            throw new IllegalArgumentException("Invalid row range");
        }

        if (threshold < 1) {
            throw new IllegalArgumentException("Threshold must be positive");
        }

        this.A = A;
        this.B = B;
        this.result = result;
        this.startRow = startRow;
        this.endRow = endRow;
        this.threshold = threshold;
    }

    @Override
    protected void compute() {
        int rows = endRow - startRow;
        if (rows == 0) {
            return;
        }

        if (rows <= threshold) {
            computeDirectly();
            return;
        }

        int mid = startRow + rows / 2;
        MatrixMultiplyTask topTask = new MatrixMultiplyTask(A, B, result, startRow, mid, threshold);
        MatrixMultiplyTask bottomTask = new MatrixMultiplyTask(A, B, result, mid, endRow, threshold);

        topTask.fork();
        bottomTask.compute();
        topTask.join();
    }

    // Uses i-k-j loop order for better cache locality across rows of B.
    private void computeDirectly() {
        int aCols = A.getColCount();
        int bCols = B.getColCount();
        double[] rowBuffer = new double[bCols];

        for (int i = startRow; i < endRow; i++) {
            if (i > startRow) {
                Arrays.fill(rowBuffer, 0.0);
            }

            for (int k = 0; k < aCols; k++) {
                double aik = A.get(i, k);
                if (aik == 0.0) {
                    continue;
                }

                for (int j = 0; j < bCols; j++) {
                    rowBuffer[j] += aik * B.get(k, j);
                }
            }

            for (int j = 0; j < bCols; j++) {
                result.set(i, j, rowBuffer[j]);
            }
        }
    }
}
