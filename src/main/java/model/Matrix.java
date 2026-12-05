package model;


public class Matrix {
   
private final int rows;


private final int cols;


private final double[][] data;


    // Constructor
    public Matrix(int rows, int cols) {


        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException(
                "Rows and columns must be positive"
            );
        }


        this.rows = rows;
        this.cols = cols;


        this.data = new double[rows][cols];
    }


    public int getRowCount() {
        return rows;
    }


    public int getColCount() {
        return cols;
    }


    // Checks if the given position is valid
    private void checkBounds(int row, int col) {

        if (row < 0 || row >= rows ||
            col < 0 || col >= cols) {

            throw new IndexOutOfBoundsException(
                "Invalid matrix position: (" + row + ", " + col + ")"
            );
        }
    }



    public double get(int row, int col) {

        checkBounds(row, col);

        return data[row][col];
    }


    public void set(int row, int col, double value) {

        checkBounds(row, col);

        data[row][col] = value;
    }



    public Matrix copy() {
        Matrix newMatrix = new Matrix(rows, cols);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                newMatrix.set(i, j, data[i][j]);
            }
        }

        return newMatrix;
    }


    public static Matrix zero(int rows, int cols) {
        return new Matrix(rows, cols);
    }


    public static Matrix identity(int size) {

        Matrix matrix = new Matrix(size, size);

        for (int i = 0; i < size; i++) {
            matrix.set(i, i, 1.0);
        }

        return matrix;
    }


    public static Matrix random(int rows, int cols, long seed) {

        Matrix matrix = new Matrix(rows, cols);

        java.util.Random random = new java.util.Random(seed);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                matrix.set(i, j, random.nextDouble());
            }
        }

        return matrix;
    }




    public boolean equals(Matrix other, double epsilon) {

        if (epsilon < 0 || !Double.isFinite(epsilon)) {
            throw new IllegalArgumentException(
                "Epsilon must be a finite non-negative value"
            );
        }

        if (other == null) {
            return false;
        }

        if (rows != other.rows || cols != other.cols) {
            return false;
        }

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {

                if (Math.abs(data[i][j] - other.data[i][j]) > epsilon) {
                    return false;
                }
            }
        }

        return true;
    }


    @Override
    public String toString() {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < rows; i++) {

            for (int j = 0; j < cols; j++) {
                result.append(data[i][j]).append(" ");
            }

            result.append("\n");
        }

        return result.toString();
    }



    }
