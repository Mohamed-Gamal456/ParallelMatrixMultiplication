package com.pp.matrix;

import model.Matrix;
import validation.MatrixValidator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MatrixTest {

    @Test
    void testMatrixCreation() {
        Matrix matrix = new Matrix(3, 4);

        assertEquals(3, matrix.getRowCount());
        assertEquals(4, matrix.getColCount());
    }

    @Test
    void testInvalidDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> new Matrix(0, 3));

        assertThrows(IllegalArgumentException.class,
                () -> new Matrix(3, -1));
    }

    @Test
    void testGetAndSet() {
        Matrix matrix = new Matrix(2, 2);

        matrix.set(0, 1, 5.5);

        assertEquals(5.5, matrix.get(0, 1));
    }

    @Test
    void testInvalidPosition() {
        Matrix matrix = new Matrix(2, 2);

        assertThrows(IndexOutOfBoundsException.class,
                () -> matrix.get(2, 0));

        assertThrows(IndexOutOfBoundsException.class,
                () -> matrix.set(0, -1, 5));
    }

    @Test
    void testDeepCopy() {
        Matrix original = new Matrix(2, 2);
        original.set(0, 0, 10);

        Matrix copy = original.copy();

        copy.set(0, 0, 20);

        assertEquals(10, original.get(0, 0));
        assertEquals(20, copy.get(0, 0));
    }

    @Test
    void testZeroMatrix() {
        Matrix matrix = Matrix.zero(2, 3);

        for (int i = 0; i < matrix.getRowCount(); i++) {
            for (int j = 0; j < matrix.getColCount(); j++) {
                assertEquals(0.0, matrix.get(i, j));
            }
        }
    }

    @Test
    void testIdentityMatrix() {
        Matrix matrix = Matrix.identity(3);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (i == j) {
                    assertEquals(1.0, matrix.get(i, j));
                } else {
                    assertEquals(0.0, matrix.get(i, j));
                }
            }
        }
    }

    @Test
    void testRandomMatrixWithSameSeed() {
        Matrix first = Matrix.random(3, 3, 123);
        Matrix second = Matrix.random(3, 3, 123);

        assertTrue(first.equals(second, 0.0));
    }

    @Test
    void testMatrixEquality() {
        Matrix first = new Matrix(2, 2);
        Matrix second = new Matrix(2, 2);

        first.set(0, 0, 1.0);
        second.set(0, 0, 1.0001);

        assertTrue(first.equals(second, 0.001));
        assertFalse(first.equals(second, 0.00001));
    }

    @Test
    void testValidateNullMatrix() {
        assertThrows(IllegalArgumentException.class,
                () -> MatrixValidator.validateMatrix(null));
    }

    @Test
    void testValidMultiplicationDimensions() {
        Matrix A = new Matrix(2, 3);
        Matrix B = new Matrix(3, 4);

        assertDoesNotThrow(
                () -> MatrixValidator.validateMultiplication(A, B));
    }

    @Test
    void testInvalidMultiplicationDimensions() {
        Matrix A = new Matrix(2, 3);
        Matrix B = new Matrix(2, 4);

        assertThrows(IllegalArgumentException.class,
                () -> MatrixValidator.validateMultiplication(A, B));
    }

    @Test
    void testValidateArrayWithNullRow() {
        double[][] data = {
            {1, 2, 3},
            null
        };

        assertThrows(IllegalArgumentException.class,
                () -> MatrixValidator.validateArray(data));
    }

    @Test
    void testValidateArrayWithUnequalRows() {
        double[][] data = {
            {1, 2, 3},
            {4, 5}
        };

        assertThrows(IllegalArgumentException.class,
                () -> MatrixValidator.validateArray(data));
    }

    @Test
        void testValidateNullOrEmptyArray() {
            assertThrows(IllegalArgumentException.class,
                    () -> MatrixValidator.validateArray(null));

            assertThrows(IllegalArgumentException.class,
                    () -> MatrixValidator.validateArray(new double[0][]));
        }


    @Test
    void testNonSquareMatrixCreation() {
        Matrix matrix = new Matrix(2, 3);

        assertEquals(2, matrix.getRowCount());
        assertEquals(3, matrix.getColCount());
    }

    @Test
    void testValidateArrayWithEmptyRow() {
        double[][] data = {
            {1, 2, 3},
            {}
        };

        assertThrows(IllegalArgumentException.class,
                () -> MatrixValidator.validateArray(data));
    }

    @Test
    void testNegativeEpsilon() {
        Matrix first = new Matrix(2, 2);
        Matrix second = new Matrix(2, 2);

        assertThrows(IllegalArgumentException.class,
                () -> first.equals(second, -1.0));
    }

    @Test
    void testNaNEpsilon() {
        Matrix first = new Matrix(2, 2);
        Matrix second = new Matrix(2, 2);

        assertThrows(IllegalArgumentException.class,
                () -> first.equals(second, Double.NaN));
    }

    @Test
    void testInvalidIdentitySize() {
        assertThrows(IllegalArgumentException.class,
                () -> Matrix.identity(0));
    }

}
