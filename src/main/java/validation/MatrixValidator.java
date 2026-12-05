package validation;

import model.Matrix;

public class MatrixValidator {

    public static void validateMatrix(Matrix matrix) {

        if (matrix == null) {
            throw new IllegalArgumentException(
                "Matrix cannot be null"
            );
        }

    }

    
    public static void validateMultiplication(Matrix A, Matrix B) {

    // Validate both matrices
    validateMatrix(A);
    validateMatrix(B);

    // Check multiplication compatibility
    if (A.getColCount() != B.getRowCount()) {
        throw new IllegalArgumentException(
            "Matrix dimensions are not compatible for multiplication"
        );
    }
}
    
    
    public static void validateArray(double[][] data) {

    if (data == null || data.length == 0) {
        throw new IllegalArgumentException(
            "Matrix array cannot be null or empty"
        );
    }

    if (data[0] == null || data[0].length == 0) {
        throw new IllegalArgumentException(
            "Matrix rows cannot be null or empty"
        );
    }

    int columns = data[0].length;

    for (int i = 0; i < data.length; i++) {

        if (data[i] == null || data[i].length != columns) {
            throw new IllegalArgumentException(
                "Matrix must have equal number of columns in all rows"
            );
        }
    }
}
    
}
