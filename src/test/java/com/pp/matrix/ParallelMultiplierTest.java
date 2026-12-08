package com.pp.matrix;

import core.MultiplyTask;
import core.ParallelMultiplier;
import core.SequentialMultiplier;
import model.Matrix;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ParallelMultiplierTest {

    private static final double EPSILON = 0.000001;

    private final SequentialMultiplier sequential = new SequentialMultiplier();
    private final ParallelMultiplier parallel = new ParallelMultiplier();

    private Matrix fromArray(double[][] data) {
        Matrix matrix = new Matrix(data.length, data[0].length);
        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[i].length; j++) {
                matrix.set(i, j, data[i][j]);
            }
        }
        return matrix;
    }

    // Test small known square matrices (2x2 and 3x3).
    @Test
    void testSquareMatrixMultiplication() {
        Matrix A2 = fromArray(new double[][]{
            {1, 2},
            {3, 4}
        });
        Matrix B2 = fromArray(new double[][]{
            {5, 6},
            {7, 8}
        });
        Matrix expected2 = fromArray(new double[][]{
            {19, 22},
            {43, 50}
        });

        assertTrue(expected2.equals(parallel.multiply(A2, B2), EPSILON));

        Matrix A3 = fromArray(new double[][]{
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
        });
        Matrix B3 = fromArray(new double[][]{
            {9, 8, 7},
            {6, 5, 4},
            {3, 2, 1}
        });
        Matrix expected3 = fromArray(new double[][]{
            {30, 24, 18},
            {84, 69, 54},
            {138, 114, 90}
        });

        assertTrue(expected3.equals(parallel.multiply(A3, B3), EPSILON));
    }

    // Test non-square matrices including tall and wide shapes.
    @Test
    void testRectangularMatrixMultiplication() {
        Matrix A = fromArray(new double[][]{
            {1, 2, 3},
            {4, 5, 6}
        });
        Matrix B = fromArray(new double[][]{
            {1, 2, 3, 4},
            {5, 6, 7, 8},
            {9, 10, 11, 12}
        });
        Matrix expected = fromArray(new double[][]{
            {38, 44, 50, 56},
            {83, 98, 113, 128}
        });

        assertTrue(expected.equals(parallel.multiply(A, B), EPSILON));

        ParallelMultiplier custom = new ParallelMultiplier(4, 16);

        Matrix tallA = Matrix.random(200, 35, 101);
        Matrix tallB = Matrix.random(35, 80, 202);
        assertTrue(sequential.multiply(tallA, tallB).equals(custom.multiply(tallA, tallB), EPSILON));

        Matrix wideA = Matrix.random(40, 180, 303);
        Matrix wideB = Matrix.random(180, 50, 404);
        assertTrue(sequential.multiply(wideA, wideB).equals(custom.multiply(wideA, wideB), EPSILON));
    }

    // Test 1x1 and vector boundary dimensions.
    @Test
    void testBoundaryDimensions() {
        Matrix a1 = fromArray(new double[][]{{6.5}});
        Matrix b1 = fromArray(new double[][]{{-4.0}});
        Matrix expected1 = fromArray(new double[][]{{-26.0}});
        assertTrue(expected1.equals(parallel.multiply(a1, b1), EPSILON));

        ParallelMultiplier custom = new ParallelMultiplier(4, 8);

        Matrix row = Matrix.random(1, 50, 505);
        Matrix col = Matrix.random(50, 1, 606);
        assertTrue(sequential.multiply(row, col).equals(custom.multiply(row, col), EPSILON));
        assertTrue(sequential.multiply(col, row).equals(custom.multiply(col, row), EPSILON));
    }

    // Test identity and zero matrices on both sides.
    @Test
    void testIdentityAndZeroMatrices() {
        ParallelMultiplier custom = new ParallelMultiplier(4, 16);

        Matrix A = Matrix.random(75, 75, 111);
        Matrix identity = Matrix.identity(75);
        assertTrue(A.equals(custom.multiply(A, identity), EPSILON));
        assertTrue(A.equals(custom.multiply(identity, A), EPSILON));

        Matrix zero = Matrix.zero(75, 75);
        assertTrue(zero.equals(custom.multiply(A, zero), EPSILON));
        assertTrue(zero.equals(custom.multiply(zero, A), EPSILON));
    }

    // Test larger random matrices against the sequential implementation.
    @Test
    void testLargeRandomMatricesMatchSequential() {
        int[] sizes = {128, 256, 512};

        for (int size : sizes) {
            Matrix A = Matrix.random(size, size, size + 1L);
            Matrix B = Matrix.random(size, size, size + 2L);

            Matrix expected = sequential.multiply(A, B);
            Matrix actual = parallel.multiply(A, B);

            assertTrue(expected.equals(actual, EPSILON));
        }
    }

    // Test different threshold values and thread counts.
    @Test
    void testThresholdsAndThreadCounts() {
        assertEquals(Runtime.getRuntime().availableProcessors(), parallel.getParallelism());
        assertEquals(ParallelMultiplier.DEFAULT_THRESHOLD, parallel.getThreshold());

        Matrix A = Matrix.random(120, 90, 42);
        Matrix B = Matrix.random(90, 100, 99);
        Matrix expected = sequential.multiply(A, B);

        int[] thresholds = {1, 16, 64, 1000};
        for (int threshold : thresholds) {
            ParallelMultiplier configured = new ParallelMultiplier(threshold);
            assertEquals(threshold, configured.getThreshold());
            assertTrue(expected.equals(configured.multiply(A, B), EPSILON));
        }

        int[] threads = {1, 2, 4, 8};
        for (int count : threads) {
            ParallelMultiplier configured = new ParallelMultiplier(count, 16);
            assertEquals(count, configured.getParallelism());
            assertTrue(expected.equals(configured.multiply(A, B), EPSILON));
        }
    }

    // Test null inputs and incompatible matrix dimensions.
    @Test
    void testInvalidInputsAndDimensions() {
        Matrix A = new Matrix(2, 3);
        Matrix B = new Matrix(2, 2);

        assertThrows(IllegalArgumentException.class, () -> parallel.multiply(null, B));
        assertThrows(IllegalArgumentException.class, () -> parallel.multiply(A, null));
        assertThrows(IllegalArgumentException.class, () -> parallel.multiply(A, B));
    }

    // Test invalid constructor arguments for ParallelMultiplier and MatrixMultiplyTask.
    @Test
    void testInvalidConstructorArguments() {
        assertThrows(IllegalArgumentException.class, () -> new ParallelMultiplier(0));
        assertThrows(IllegalArgumentException.class, () -> new ParallelMultiplier(-4));
        assertThrows(IllegalArgumentException.class, () -> new ParallelMultiplier(0, 64));
        assertThrows(IllegalArgumentException.class, () -> new ParallelMultiplier(4, 0));

        Matrix A = new Matrix(4, 3);
        Matrix B = new Matrix(3, 5);
        Matrix result = new Matrix(4, 5);

        assertThrows(IllegalArgumentException.class, () -> new MultiplyTask(null, B, result, 0, 4, 2));
        assertThrows(IllegalArgumentException.class, () -> new MultiplyTask(A, B, result, -1, 4, 2));
        assertThrows(IllegalArgumentException.class, () -> new MultiplyTask(A, B, result, 3, 2, 2));
        assertThrows(IllegalArgumentException.class, () -> new MultiplyTask(A, B, result, 0, 4, 0));
    }
}
