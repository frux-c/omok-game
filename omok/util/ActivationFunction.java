package omok.util;
public abstract class ActivationFunction {
    public static ActivationFunction Sigmoid = new Sigmoid();
    public static ActivationFunction ReLU = new ReLU();
    public static ActivationFunction TanH = new Tanh();
    public static ActivationFunction LeakyReLU = new LeakyReLU();
    abstract double apply(double x);
    abstract double applyDerivative(double x);
    private static class Sigmoid extends ActivationFunction{
        public double apply(double x){
            return 1 / (1 + Math.exp(-x));
        }
        public double applyDerivative(double x){
            double sigmoid = apply(x);
            return sigmoid * (1 - sigmoid);
        }
    }
    private static class ReLU extends ActivationFunction {
        public double apply(double x) {
            return Math.max(0, x);
        }

        public double applyDerivative(double x) {
            return x > 0 ? 1 : 0;
        }
    }

    private static class Tanh extends ActivationFunction {
        public double apply(double x) {
            return Math.tanh(x);
        }

        public double applyDerivative(double x) {
            return 1 - Math.tanh(x) * Math.tanh(x);
        }
    }

    private static class LeakyReLU extends ActivationFunction {
        public double apply(double x) {
            return x > 0 ? x : 0.01 * x;
        }

        public double applyDerivative(double x) {
            return x > 0 ? 1 : 0.01;
        }
    }
}


