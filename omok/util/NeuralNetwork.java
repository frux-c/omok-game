package omok.util;

import java.util.List;

public class NeuralNetwork {
//    Matrix input;
    Matrix layer;
    Matrix layerBias;
    Matrix output;
    ActivationFunction activationFunction;
    public NeuralNetwork(int inputSize, int layerSize, int outputSize, ActivationFunction activationFunction) {
//        this.input = new Matrix(inputSize, 1);
        this.layer = new Matrix(layerSize, inputSize);
        this.layerBias = new Matrix(layerSize, 1);
        this.output = new Matrix(outputSize, 1);
        this.activationFunction = activationFunction;
        this.layer.randomize();
        this.layerBias.randomize();
    }

    public Matrix forwardPropagate(Matrix input) {
        Matrix layerOutput = layer.dot(input).add(layerBias).applyFunction(activationFunction);
        return layerOutput;
    }

    public void backwardPropagate(Matrix input, Matrix output, Matrix expectedOutput, double learningRate) {
        Matrix outputError = expectedOutput.sub(output);
        Matrix layerError = layer.transpose().dot(outputError).dot(
                layer.dot(input).add(layerBias).applyFunction(activationFunction)
        );
        Matrix layerDelta = layerError.dot(input.transpose()).multiply(learningRate);
        Matrix layerBiasDelta = layerError.multiply(learningRate);
        layer = layer.add(layerDelta);
        layerBias = layerBias.add(layerBiasDelta);
    }
    public void train(List<Matrix> trainingData, List<Matrix> trainingLabels,double learningRate, int epochs) {
        for (int epoch = 0; epoch < epochs; epoch++) {
            for (int data = 0; data < trainingData.size(); data++) {
                Matrix out = forwardPropagate(trainingData.get(data));
                backwardPropagate(trainingData.get(data), out, trainingLabels.get(data),learningRate);
                if(epoch % 10 == 0){
//                    System.out.printf("Accuracy = %s\n", );
                }
            }
        }
    }

}
