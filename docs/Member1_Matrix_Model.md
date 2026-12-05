# Member 1 – Matrix Model and Validation

## 1. Matrix Model
Implemented the `Matrix` class to represent matrices using a two-dimensional `double` array.

Supported operations:
- Create matrices with specified rows and columns.
- Get and set matrix elements.
- Create deep copies.
- Generate zero and identity matrices.
- Generate random matrices using a fixed seed.
- Compare matrices using a specified tolerance.
- Display matrices as text.

## 2. Matrix Validation
Implemented `MatrixValidator` to:
- Check for null matrices.
- Validate matrix multiplication dimensions (`A.cols == B.rows`).
- Validate two-dimensional arrays and ensure consistent row lengths.

## 3. Testing
Implemented JUnit 5 tests in `MatrixTest.java`.

**Test Results:**
- Tests run: 20
- Failures: 0
- Errors: 0
- Skipped: 0

**Build Status:** SUCCESS
