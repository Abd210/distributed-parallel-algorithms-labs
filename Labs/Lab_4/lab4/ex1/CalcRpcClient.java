import java.io.*;
import java.net.Socket;
import java.util.Locale;
import java.util.Scanner;

public final class CalcRpcClient {
    public static void main(String[] args) throws Exception {
        String host = "127.0.0.1";
        int port = CalcProtocol.DEFAULT_PORT;
        if (args.length >= 1 && !args[0].isBlank()) host = args[0];
        if (args.length >= 2 && !args[1].isBlank()) port = Integer.parseInt(args[1]);

        System.out.println("[CalcRpcClient] Connecting to " + host + ":" + port + " ...");
        try (Socket socket = new Socket(host, port);
             DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
             Scanner sc = new Scanner(System.in)) {

            System.out.println("[CalcRpcClient] Connected.");
            System.out.println("Enter: <op> <a> <b>   where op is add/sub/mul/div (or + - * /)");
            System.out.println("Type: q  to quit");

            while (true) {
                System.out.print("calc> ");
                String line = sc.nextLine();
                if (line == null) break;
                line = line.trim();
                if (line.isEmpty()) continue;

                if (line.equalsIgnoreCase("q") || line.equalsIgnoreCase("quit")) {
                    out.writeByte(CalcProtocol.REQ_QUIT);
                    out.flush();
                    readStatus(in);
                    System.out.println("[CalcRpcClient] Bye.");
                    break;
                }

                String[] parts = line.split("\\s+");
                if (parts.length != 3) {
                    System.out.println("Usage: <op> <a> <b>");
                    continue;
                }

                String op = parts[0].toLowerCase(Locale.ROOT);
                double a;
                double b;
                try {
                    a = Double.parseDouble(parts[1]);
                    b = Double.parseDouble(parts[2]);
                } catch (NumberFormatException nfe) {
                    System.out.println("Numbers must be valid decimals.");
                    continue;
                }

                out.writeByte(CalcProtocol.REQ_COMPUTE);
                out.writeUTF(op);
                out.writeDouble(a);
                out.writeDouble(b);
                out.flush();

                byte status = in.readByte();
                if (status == CalcProtocol.RES_OK) {
                    double r = in.readDouble();
                    System.out.printf("[result] %s(%.4f, %.4f) = %.6f%n%n", op, a, b, r);
                } else {
                    String msg = in.readUTF();
                    System.out.println("[error] " + msg + "\n");
                }
            }
        }
    }

    private static void readStatus(DataInputStream in) throws IOException {
        byte s = in.readByte();
        if (s == CalcProtocol.RES_OK) return;
        if (s == CalcProtocol.RES_ERR) throw new IOException(in.readUTF());
        throw new IOException("unknown status: " + s);
    }
}
