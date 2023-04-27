package omok.util;

public class Layer {
    Matrix weights;
    Matrix bias;

    public Layer(int in, int out){
        weights = new Matrix(in,out);
        bias = new Matrix(in);
    }
}
