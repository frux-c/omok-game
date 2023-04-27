package omok.util;

import java.util.Random;

public class Matrix {
    public static Random generator = new Random();
    double [][] matrix;
    int row, col;
    public Matrix(int n){
        this(n,1);
    }
    public Matrix(int n, int m){
        matrix = new double[n][m];
        row = n;
        col = m;
    }

    public Matrix add(Matrix other) {
        if (other.matrix.length != matrix.length || other.matrix[0].length != matrix[0].length) {
            throw new IllegalArgumentException("Matrices must be of the same dimensions");
        }

        Matrix result = new Matrix(matrix.length, matrix[0].length);

        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[0].length; j++) {
                result.matrix[i][j] = matrix[i][j] + other.matrix[i][j];
            }
        }

        return result;
    }

    public Matrix sub(Matrix other) {
        if (other.matrix.length != matrix.length || other.matrix[0].length != matrix[0].length) {
            throw new IllegalArgumentException("Matrices must be of the same dimensions");
        }
        Matrix result = new Matrix(matrix.length, matrix[0].length);

        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[0].length; j++) {
                result.matrix[i][j] = matrix[i][j] - other.matrix[i][j];
            }
        }
        return result;
    }
    public Matrix multiply(double scalar){
        Matrix result = new Matrix(row,col);
        for (int i = 0; i < matrix.length; i++)
            for (int j = 0; j < matrix[0].length; j++)
                result.matrix[i][j] = matrix[i][j] * scalar;

        return result;
    }

    public Matrix dot(Matrix other) {
        if (matrix[0].length != other.matrix.length) {
            throw new IllegalArgumentException("The number of columns in the first matrix must match the number of rows in the second matrix");
        }

        Matrix result = new Matrix(matrix.length, other.matrix[0].length);

        for (int i = 0; i < result.matrix.length; i++) {
            for (int j = 0; j < result.matrix[0].length; j++) {
                double sum = 0;
                for (int k = 0; k < matrix[0].length; k++) {
                    sum += matrix[i][k] * other.matrix[k][j];
                }
                result.matrix[i][j] = sum;
            }
        }

        return result;
    }
    public Matrix transpose() {
        Matrix transposed = new Matrix(col,row);
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {
                transposed.matrix[j][i] = matrix[i][j];
            }
        }
        return transposed;
    }
    public void randomize(){
        for(int i = 0; i < row; i++)
            for(int j = 0; j < col; j++)
                matrix[i][j] = generator.nextGaussian();
    }
    public Matrix applyFunction(ActivationFunction function){
        Matrix result = new Matrix(row,col);
        for(int i = 0; i < row; i++)
            for(int j = 0; j < col; j++)
                result.matrix[i][j] = function.apply(matrix[i][j]);
        return result;
    }
    public Matrix applyFunctionDerivative(ActivationFunction function){
        Matrix result = new Matrix(row,col);
        for(int i = 0; i < row; i++)
            for(int j = 0; j < col; j++)
                result.matrix[i][j] = function.applyDerivative(matrix[i][j]);
        return result;
    }
}
