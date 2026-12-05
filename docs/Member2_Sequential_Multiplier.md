# Member 2 – Sequential Matrix Multiplication

## 1. Responsibilities

Member 2 is responsible for implementing the sequential matrix multiplication algorithm, defining the common multiplier interface, and testing the correctness of the sequential implementation.

## 2. MatrixMultiplier Interface

**File:** `MatrixMultiplier.java`

This interface defines a common method for matrix multiplication:

- `multiply(Matrix A, Matrix B)`: Multiplies two matrices and returns the resulting matrix.

Both `SequentialMultiplier` and `ParallelMultiplier` implement this interface, allowing the project to use and compare both algorithms through the same method.

## 3. SequentialMultiplier

**File:** `SequentialMultiplier.java`

This class implements the sequential matrix multiplication algorithm.

### Implementation Steps

1. Validate the input matrices using `MatrixValidator`.
2. Create a result matrix with dimensions:
   - Rows = A's rows.
   - Columns = B's columns.
3. Multiply the matrices using three nested loops (`i`, `k`, `j`).
4. Accumulate the multiplication results in the corresponding positions.
5. Return the resulting matrix.

### Algorithm

The implementation uses the following formula:

`result[i][j] += A[i][k] * B[k][j]`

The `i-k-j` loop order is used to improve memory access locality during computation.

## 4. SequentialMultiplierTest

**File:** `SequentialMultiplierTest.java`

JUnit 5 is used to verify the correctness of the sequential implementation.

The test class contains eight test cases:

| Test Case | Description |
|---|---|
| Square Matrix Multiplication | Tests multiplication of two square matrices. |
| Non-Square Matrix Multiplication | Tests multiplication of matrices with different dimensions. |
| Identity Matrix Multiplication | Verifies that multiplying by an identity matrix preserves the original matrix. |
| N×1 Matrix Multiplication | Tests column-by-row multiplication. |
| 1×N Matrix Multiplication | Tests row-by-column multiplication. |
| Zero Matrix Multiplication | Verifies that multiplication by a zero matrix produces a zero matrix. |
| Random Matrix Multiplication | Tests multiplication using random matrices with a fixed seed. |
| Invalid Matrix Dimensions | Verifies that incompatible dimensions throw an `IllegalArgumentException`. |

## 5. Testing Results

The test class was executed successfully using Maven and JUnit 5.

**Test Results:**

- Tests Run: 8
- Failures: 0
- Errors: 0
- Skipped: 0
- Build Status: SUCCESS

All eight test cases passed successfully.

**Note:** The random matrix test currently checks repeatability of the sequential implementation. A direct comparison between sequential and parallel results will be performed after integrating the parallel implementation.

## 6. Conclusion

Member 2 successfully implemented the sequential matrix multiplication algorithm and the shared multiplier interface.

The implementation supports square and non-square matrices, validates input dimensions, and passed all eight current unit tests.

The sequential implementation will serve as the reference algorithm for evaluating the correctness and performance of the parallel implementation.
