import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Locale;

public final class CalcRpcServer {

    public static void main(String[] args) throws Exception {
        int port = CalcProtocol.DEFAULT_PORT;
        if (args.length >= 1 && !args[0].isBlank()) {
            port = Integer.parseInt(args[0]);
        }

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("[CalcRpcServer] Listening on 0.0.0.0:" + port);
            while (true) {
                Socket s = server.accept();
                Thread t = new Thread(() -> handleClient(s));
                t.setDaemon(true);
                t.start();
            }
        }
    }

    private static void handleClient(Socket socket) {
        String remote = socket.getRemoteSocketAddress().toString();
        System.out.println("[CalcRpcServer] Client connected: " + remote);

        try (Socket s = socket;
             DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()))) {

            while (true) {
                byte reqType;
                try {
                    reqType = in.readByte();
                } catch (EOFException eof) {
                    break;
                }

                if (reqType == CalcProtocol.REQ_QUIT) {
                    out.writeByte(CalcProtocol.RES_OK);
                    out.flush();
                    break;
                }

                if (reqType != CalcProtocol.REQ_COMPUTE) {
                    writeErr(out, "Unknown request type: " + reqType);
                    out.flush();
                    continue;
                }

                String op = in.readUTF();
                double a = in.readDouble();
                double b = in.readDouble();

                try {
                    double r = compute(op, a, b);
                    out.writeByte(CalcProtocol.RES_OK);
                    out.writeDouble(r);
                    out.flush();
                    System.out.printf("[CalcRpcServer] op=%s a=%.4f b=%.4f -> %.6f%n", op, a, b, r);
                } catch (Exception ex) {
                    writeErr(out, ex.getMessage());
                    out.flush();
                    System.out.printf("[CalcRpcServer] op=%s a=%.4f b=%.4f -> ERROR: %s%n", op, a, b, ex.getMessage());
                }
            }
        } catch (Exception ex) {
            System.out.println("[CalcRpcServer] Client error: " + remote + " -> " + ex);
        } finally {
            System.out.println("[CalcRpcServer] Client disconnected: " + remote);
        }
    }

    private static void writeErr(DataOutputStream out, String msg) throws IOException {
        out.writeByte(CalcProtocol.RES_ERR);
        out.writeUTF(msg == null ? "error" : msg);
    }

    private static double compute(String op, double a, double b) {
        String m = op == null ? "" : op.trim().toLowerCase(Locale.ROOT);
        switch (m) {
            case "+":
            case "add":
                return a + b;
            case "-":
            case "sub":
                return a - b;
            case "*":
            case "x":
            case "mul":
                return a * b;
            case "/":
            case "div":
                if (b == 0.0) throw new ArithmeticException("division by zero");
                return a / b;
            default:
                throw new IllegalArgumentException("unknown operation: " + op);
        }
    }
}
