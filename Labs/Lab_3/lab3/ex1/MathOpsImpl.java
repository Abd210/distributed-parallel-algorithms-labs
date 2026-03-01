import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public final class MathOpsImpl extends UnicastRemoteObject implements MathOps {

    public MathOpsImpl() throws RemoteException {
        super();
    }

    @Override
    public double compute(String operation, double a, double b) throws RemoteException {
        String op = operation == null ? "" : operation.trim().toLowerCase();

        switch (op) {
            case "+":
            case "add":
            case "addition":
                return a + b;

            case "*":
            case "x":
            case "mul":
            case "multiply":
            case "multiplication":
                return a * b;

            case "/":
            case "div":
            case "divide":
            case "division":
                if (b == 0.0) throw new ArithmeticException("Division by zero");
                return a / b;

            default:
                throw new IllegalArgumentException("Unknown operation: '" + operation + "'");
        }
    }
}
