import java.io.*;
import java.math.BigInteger;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Locale;

public final class NumbersRpcServer {
    public static void main(String[] args) throws Exception {
        int port = NumbersProtocol.DEFAULT_PORT;
        if (args.length >= 1 && !args[0].isBlank()) port = Integer.parseInt(args[0]);

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("[NumbersRpcServer] Listening on 0.0.0.0:" + port);
            while (true) {
                Socket s = server.accept();
                Thread t = new Thread(() -> handle(s));
                t.setDaemon(true);
                t.start();
            }
        }
    }

    private static void handle(Socket socket) {
        String remote = socket.getRemoteSocketAddress().toString();
        System.out.println("[NumbersRpcServer] Client connected: " + remote);

        try (Socket s = socket;
             DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()))) {

            while (true) {
                byte req;
                try {
                    req = in.readByte();
                } catch (EOFException eof) {
                    break;
                }

                if (req == NumbersProtocol.REQ_QUIT) {
                    out.writeByte(NumbersProtocol.RES_OK);
                    out.flush();
                    break;
                }

                if (req != NumbersProtocol.REQ_COMPUTE) {
                    writeErr(out, "Unknown request type: " + req);
                    out.flush();
                    continue;
                }

                String mode = in.readUTF();
                int count = in.readInt();
                if (count < 2 || count > 1000) {
                    writeErr(out, "Provide between 2 and 1000 numbers");
                    out.flush();
                    continue;
                }

                BigInteger[] nums = new BigInteger[count];
                for (int i = 0; i < count; i++) {
                    nums[i] = BigInteger.valueOf(in.readLong());
                }

                try {
                    Mode m = Mode.parse(mode);
                    BigInteger gcd = gcdList(nums);
                    BigInteger lcm = lcmList(nums);

                    out.writeByte(NumbersProtocol.RES_OK);
                    out.writeUTF(gcd.toString());
                    out.writeUTF(lcm.toString());
                    out.flush();

                    System.out.println("[NumbersRpcServer] mode=" + m + " count=" + count + " -> gcd=" + gcd + " lcm=" + lcm);
                } catch (Exception ex) {
                    writeErr(out, ex.getMessage());
                    out.flush();
                }
            }
        } catch (Exception ex) {
            System.out.println("[NumbersRpcServer] Client error: " + remote + " -> " + ex);
        } finally {
            System.out.println("[NumbersRpcServer] Client disconnected: " + remote);
        }
    }

    private static void writeErr(DataOutputStream out, String msg) throws IOException {
        out.writeByte(NumbersProtocol.RES_ERR);
        out.writeUTF(msg == null ? "error" : msg);
    }

    private enum Mode {
        GCD, LCM, BOTH;

        static Mode parse(String m) {
            String v = m == null ? "" : m.trim().toLowerCase(Locale.ROOT);
            switch (v) {
                case "gcd":
                    return GCD;
                case "lcm":
                    return LCM;
                case "both":
                    return BOTH;
                default:
                    throw new IllegalArgumentException("mode must be gcd, lcm, or both");
            }
        }
    }

    private static BigInteger gcdList(BigInteger[] nums) {
        BigInteger g = nums[0].abs();
        for (int i = 1; i < nums.length; i++) {
            g = g.gcd(nums[i].abs());
        }
        return g;
    }

    private static BigInteger lcmList(BigInteger[] nums) {
        BigInteger l = nums[0].abs();
        for (int i = 1; i < nums.length; i++) {
            l = lcm(l, nums[i].abs());
        }
        return l;
    }

    private static BigInteger lcm(BigInteger a, BigInteger b) {
        if (a.equals(BigInteger.ZERO) || b.equals(BigInteger.ZERO)) return BigInteger.ZERO;
        return a.divide(a.gcd(b)).multiply(b);
    }
}
