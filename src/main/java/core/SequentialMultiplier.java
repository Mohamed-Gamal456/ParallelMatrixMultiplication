package core;
import model.Matrix;
import validation.MatrixValidator;


public class SequentialMultiplier implements MatrixMultiplier {

    @Override
    public Matrix multiply(Matrix A, Matrix B) {

        MatrixValidator.validateMultiplication(A, B);
        Matrix result = new Matrix(
            A.getRowCount(),
            B.getColCount()
        );
        
        for (int i = 0; i < A.getRowCount(); i++) {

            for (int k = 0; k < A.getColCount(); k++) {

                for (int j = 0; j < B.getColCount(); j++) {

                    result.set(i, j,
                        result.get(i, j) + A.get(i, k) * B.get(k, j)
                    );

                }
            }
        }
        
        return result;
    }
}
