import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public final class NumbersRpcClient {
    public static void main(String[] args) throws Exception {
        String host = "127.0.0.1";
        int port = NumbersProtocol.DEFAULT_PORT;
        if (args.length >= 1 && !args[0].isBlank()) host = args[0];
        if (args.length >= 2 && !args[1].isBlank()) port = Integer.parseInt(args[1]);

        System.out.println("[NumbersRpcClient] Connecting to " + host + ":" + port + " ...");

        try (Socket socket = new Socket(host, port);
             DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
             Scanner sc = new Scanner(System.in)) {

            System.out.println("[NumbersRpcClient] Connected.");
            System.out.println("Commands:");
            System.out.println("  gcd <n1> <n2> ... <nk>");
            System.out.println("  lcm <n1> <n2> ... <nk>");
            System.out.println("  both <n1> <n2> ... <nk>");
            System.out.println("  q");

            while (true) {
                System.out.print("nums> ");
                String line = sc.nextLine();
                if (line == null) break;
                line = line.trim();
                if (line.isEmpty()) continue;

                if (line.equalsIgnoreCase("q") || line.equalsIgnoreCase("quit")) {
                    out.writeByte(NumbersProtocol.REQ_QUIT);
                    out.flush();
                    readStatus(in);
                    System.out.println("[NumbersRpcClient] Bye.");
                    break;
                }

                String[] parts = line.split("\\s+");
                if (parts.length < 3) {
                    System.out.println("Usage: <gcd|lcm|both> <n1> <n2> ... <nk>\n");
                    continue;
                }

                String mode = parts[0].toLowerCase(Locale.ROOT);
                List<Long> nums = new ArrayList<>();
                try {
                    for (int i = 1; i < parts.length; i++) {
                        nums.add(Long.parseLong(parts[i]));
                    }
                } catch (NumberFormatException nfe) {
                    System.out.println("All values must be integers that fit in a 64-bit signed long.\n");
                    continue;
                }

                out.writeByte(NumbersProtocol.REQ_COMPUTE);
                out.writeUTF(mode);
                out.writeInt(nums.size());
                for (long n : nums) out.writeLong(n);
                out.flush();

                byte status = in.readByte();
                if (status == NumbersProtocol.RES_OK) {
                    String gcd = in.readUTF();
                    String lcm = in.readUTF();

                    if (mode.equals("gcd")) {
                        System.out.println("[result] gcd = " + gcd + "\n");
                    } else if (mode.equals("lcm")) {
                        System.out.println("[result] lcm = " + lcm + "\n");
                    } else {
                        System.out.println("[result] gcd = " + gcd);
                        System.out.println("[result] lcm = " + lcm + "\n");
                    }
                } else {
                    String msg = in.readUTF();
                    System.out.println("[error] " + msg + "\n");
                }
            }
        }
    }

    private static void readStatus(DataInputStream in) throws IOException {
        byte s = in.readByte();
        if (s == NumbersProtocol.RES_OK) return;
        if (s == NumbersProtocol.RES_ERR) throw new IOException(in.readUTF());
        throw new IOException("unknown status: " + s);
    }
}
