package com.pp.matrix;

import core.SequentialMultiplier;
import model.Matrix;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SequentialMultiplierTest {

    private final SequentialMultiplier multiplier =
            new SequentialMultiplier();
    
    
    // Test multiplication of two square matrices and verify the expected result.
    @Test
    void testSquareMatrixMultiplication() {

        Matrix A = new Matrix(2, 2);
        A.set(0, 0, 1);
        A.set(0, 1, 2);
        A.set(1, 0, 3);
        A.set(1, 1, 4);

        Matrix B = new Matrix(2, 2);
        B.set(0, 0, 5);
        B.set(0, 1, 6);
        B.set(1, 0, 7);
        B.set(1, 1, 8);

        Matrix expected = new Matrix(2, 2);
        expected.set(0, 0, 19);
        expected.set(0, 1, 22);
        expected.set(1, 0, 43);
        expected.set(1, 1, 50);

        Matrix actual = multiplier.multiply(A, B);

        assertTrue(expected.equals(actual, 0.000001));
    }

    // Test multiplication of two non-square matrices.
    @Test
    void testNonSquareMatrixMultiplication() {

        Matrix A = new Matrix(2, 3);
        A.set(0, 0, 1);
        A.set(0, 1, 2);
        A.set(0, 2, 3);
        A.set(1, 0, 4);
        A.set(1, 1, 5);
        A.set(1, 2, 6);

        Matrix B = new Matrix(3, 2);
        B.set(0, 0, 7);
        B.set(0, 1, 8);
        B.set(1, 0, 9);
        B.set(1, 1, 10);
        B.set(2, 0, 11);
        B.set(2, 1, 12);

        Matrix expected = new Matrix(2, 2);
        expected.set(0, 0, 58);
        expected.set(0, 1, 64);
        expected.set(1, 0, 139);
        expected.set(1, 1, 154);

        Matrix actual = multiplier.multiply(A, B);

        assertTrue(expected.equals(actual, 0.000001));
    }
    
    // Test multiplication by an identity matrix A * I = A.
    @Test 
    void testIdentityMatrixMultiplication() {

        Matrix A = new Matrix(2, 2);
        A.set(0, 0, 3);
        A.set(0, 1, 4);
        A.set(1, 0, 5);
        A.set(1, 1, 6);

        Matrix identity = Matrix.identity(2);

        Matrix actual = multiplier.multiply(A, identity);

        assertTrue(A.equals(actual, 0.000001));
    }
    
    // Test multiplication of an N×1 matrix by a 1×N matrix.
    @Test
    void testColumnByRowMatrixMultiplication() {

        Matrix A = new Matrix(3, 1);
        A.set(0, 0, 2);
        A.set(1, 0, 3);
        A.set(2, 0, 4);

        Matrix B = new Matrix(1, 3);
        B.set(0, 0, 5);
        B.set(0, 1, 6);
        B.set(0, 2, 7);

        Matrix expected = new Matrix(3, 3);
        expected.set(0, 0, 10);
        expected.set(0, 1, 12);
        expected.set(0, 2, 14);
        expected.set(1, 0, 15);
        expected.set(1, 1, 18);
        expected.set(1, 2, 21);
        expected.set(2, 0, 20);
        expected.set(2, 1, 24);
        expected.set(2, 2, 28);

        Matrix actual = multiplier.multiply(A, B);

        assertTrue(expected.equals(actual, 0.000001));
    }
    
    // Test multiplication of a 1×N matrix by an N×1 matrix = 1*1.
    @Test
    void testRowByColumnMatrixMultiplication() {

        Matrix A = new Matrix(1, 3);
        A.set(0, 0, 2);
        A.set(0, 1, 3);
        A.set(0, 2, 4);

        Matrix B = new Matrix(3, 1);
        B.set(0, 0, 5);
        B.set(1, 0, 6);
        B.set(2, 0, 7);

        Matrix expected = new Matrix(1, 1);
        expected.set(0, 0, 56);

        Matrix actual = multiplier.multiply(A, B);

        assertTrue(expected.equals(actual, 0.000001));
    }
    
    // Test multiplication by a zero matrix = Zero.
    @Test
    void testZeroMatrixMultiplication() {

        Matrix A = new Matrix(2, 2);
        A.set(0, 0, 1);
        A.set(0, 1, 2);
        A.set(1, 0, 3);
        A.set(1, 1, 4);

        Matrix zero = Matrix.zero(2, 2);

        Matrix actual = multiplier.multiply(A, zero);

        Matrix expected = Matrix.zero(2, 2);

        assertTrue(expected.equals(actual, 0.000001));
    }
    
    // Test multiplication of random matrices using a fixed seed.
    @Test
    void testRandomMatrixMultiplication() {

        Matrix A = Matrix.random(3, 3, 42);
        Matrix B = Matrix.random(3, 3, 42);

        Matrix expected = multiplier.multiply(A, B);
        Matrix actual = multiplier.multiply(A, B);

        assertTrue(expected.equals(actual, 0.000001));
    }
    
    // Test multiplication with incompatible matrix dimensions.
    @Test
    void testInvalidMatrixDimensions() {

        Matrix A = new Matrix(2, 3);
        Matrix B = new Matrix(2, 2);

        assertThrows(
            IllegalArgumentException.class,
            () -> multiplier.multiply(A, B)
        );
    }

}
