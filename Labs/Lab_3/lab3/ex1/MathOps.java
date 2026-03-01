import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Exercise 1 (rewritten): a small RMI math service.
 *
 * The API is intentionally different from the original Calculator:
 * one method (compute) and string-based operations.
 */
public interface MathOps extends Remote {
    double compute(String operation, double a, double b) throws RemoteException;
}
