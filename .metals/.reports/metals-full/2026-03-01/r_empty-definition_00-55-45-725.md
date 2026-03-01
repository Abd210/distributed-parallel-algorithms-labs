error id: file:///C:/Users/Abd/Desktop/DPI/distributed-parallel-algorithms-labs/Labs/Lab_2/Part%20I/lab2part1/image_storage_queue/imagestoreq/ImageClient.java:java/util/List#add().
file:///C:/Users/Abd/Desktop/DPI/distributed-parallel-algorithms-labs/Labs/Lab_2/Part%20I/lab2part1/image_storage_queue/imagestoreq/ImageClient.java
empty definition using pc, found symbol in pc: java/util/List#add().
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 11077
uri: file:///C:/Users/Abd/Desktop/DPI/distributed-parallel-algorithms-labs/Labs/Lab_2/Part%20I/lab2part1/image_storage_queue/imagestoreq/ImageClient.java
text:
```scala
package imagestoreq;

import java.io.*;
import java.net.Socket;
import java.nio.file.*;
import java.util.Locale;
import java.util.Scanner;

public final class ImageClient {

    private final String host;
    private final int port;

        private static final String[] SAMPLE_FILES = new String[]{
            "compressed_11.webp",
            "compressed_15.webp",
            "compressed_38.webp"
        };
        private static int sampleIndex = 0;

    public ImageClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void runScriptedDemo() throws IOException {
        final String keyword = "nature";
        final String downloadDir = "downloads";
        final String uploadPath = resolveSampleImagePath(0).toString();

        System.out.println("[ImageClient] Scripted demo (no input)");
        System.out.println("[ImageClient] Connecting to " + host + ":" + port + " ...");

        try (Socket socket = new Socket(host, port);
             DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()))) {

            System.out.println("[demo] upload " + keyword + " (" + uploadPath + ")");
            upload(out, in, keyword, uploadPath);

            System.out.println("[demo] search " + keyword);
            String firstId = searchAndGetFirstId(out, in, keyword);
            if (firstId == null) {
                System.out.println("[demo] No results found; skipping download.");
            } else {
                System.out.println("[demo] download " + firstId + " -> " + downloadDir + "/");
                download(out, in, firstId, downloadDir);
            }

            out.writeByte(Protocol.OP_QUIT);
            out.flush();
            readStatus(in);
            System.out.println("[ImageClient] Done.");
        }
    }

    public void runInteractive() throws IOException {
        System.out.println("[ImageClient] Connecting to " + host + ":" + port + " ...");

        try (Socket socket = new Socket(host, port);
             DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("[ImageClient] Connected.");
            System.out.println("Commands:");
            System.out.println("  upload <keyword> [path-to-image]");
            System.out.println("    - if path is omitted, a sample image from imagestoreq/Pics/ is used");
            System.out.println("  search <keyword>");
            System.out.println("  download <imageId> [output-path]");
            System.out.println("    - if output-path is omitted, saves into ./downloads/<filename>");
            System.out.println("  quit");

            while (true) {
                System.out.print("client> ");
                String line = scanner.nextLine();
                if (line == null) break;
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = splitArgs(line);
                String cmd = parts[0].toLowerCase(Locale.ROOT);

                if (cmd.equals("quit") || cmd.equals("exit")) {
                    out.writeByte(Protocol.OP_QUIT);
                    out.flush();
                    readStatus(in);
                    System.out.println("[ImageClient] Bye.");
                    return;
                }

                if (cmd.equals("upload")) {
                    if (parts.length < 2) {
                        System.out.println("Usage: upload <keyword> [path-to-image]");
                        continue;
                    }

                    String keyword = parts[1];
                    String filePath;
                    if (parts.length >= 3) {
                        filePath = parts[2];
                        // allow: upload <keyword> 2  (pick sample by number)
                        Integer samplePick = tryParseInt(filePath);
                        if (samplePick != null) {
                            filePath = resolveSampleImagePath(samplePick - 1).toString();
                            System.out.println("[upload] Using sample #" + samplePick + " -> " + filePath);
                        }
                    } else {
                        filePath = resolveSampleImagePath(sampleIndex++).toString();
                        System.out.println("[upload] Using default sample -> " + filePath);
                    }

                    upload(out, in, keyword, filePath);
                    continue;
                }

                if (cmd.equals("search")) {
                    if (parts.length < 2) {
                        System.out.println("Usage: search <keyword>");
                        continue;
                    }
                    search(out, in, parts[1]);
                    continue;
                }

                if (cmd.equals("download")) {
                    if (parts.length < 2) {
                        System.out.println("Usage: download <imageId> [output-path]");
                        continue;
                    }
                    String outPath = (parts.length >= 3) ? parts[2] : "downloads";
                    download(out, in, parts[1], outPath);
                    continue;
                }

                System.out.println("Unknown command: " + cmd);
            }
        }
    }

    private static void upload(DataOutputStream out, DataInputStream in, String keyword, String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path) || Files.isDirectory(path)) {
            System.out.println("[upload] File not found: " + filePath);
            return;
        }

        long size = Files.size(path);
        if (size > Protocol.MAX_UPLOAD_BYTES) {
            System.out.println("[upload] File too large (max " + Protocol.MAX_UPLOAD_BYTES + " bytes): " + size);
            return;
        }

        byte[] bytes = Files.readAllBytes(path);
        String filename = path.getFileName().toString();

        out.writeByte(Protocol.OP_UPLOAD);
        out.writeUTF(keyword);
        out.writeUTF(filename);
        out.writeInt(bytes.length);
        out.write(bytes);
        out.flush();

        readStatus(in);
        String id = in.readUTF();
        String normalizedKeyword = in.readUTF();
        String originalFilename = in.readUTF();
        long storedSize = in.readLong();
        String uploadedAt = in.readUTF();

        System.out.println("[upload] OK id=" + id + " keyword='" + normalizedKeyword + "' file='" + originalFilename + "' bytes=" + storedSize + " at " + uploadedAt);
    }

    private static void search(DataOutputStream out, DataInputStream in, String keyword) throws IOException {
        out.writeByte(Protocol.OP_SEARCH);
        out.writeUTF(keyword);
        out.flush();

        readStatus(in);
        int count = in.readInt();
        System.out.println("[search] " + count + " result(s)");
        for (int i = 0; i < count; i++) {
            String id = in.readUTF();
            String filename = in.readUTF();
            long size = in.readLong();
            String uploadedAt = in.readUTF();
            System.out.println("  - id=" + id + " file='" + filename + "' bytes=" + size + " at " + uploadedAt);
        }
    }

    private static String searchAndGetFirstId(DataOutputStream out, DataInputStream in, String keyword) throws IOException {
        out.writeByte(Protocol.OP_SEARCH);
        out.writeUTF(keyword);
        out.flush();

        readStatus(in);
        int count = in.readInt();
        System.out.println("[search] " + count + " result(s)");

        String firstId = null;
        for (int i = 0; i < count; i++) {
            String id = in.readUTF();
            String filename = in.readUTF();
            long size = in.readLong();
            String uploadedAt = in.readUTF();
            if (firstId == null) firstId = id;
            System.out.println("  - id=" + id + " file='" + filename + "' bytes=" + size + " at " + uploadedAt);
        }
        return firstId;
    }

    private static void download(DataOutputStream out, DataInputStream in, String imageId, String outputPath) throws IOException {
        out.writeByte(Protocol.OP_DOWNLOAD);
        out.writeUTF(imageId);
        out.flush();

        readStatus(in);
        String filename = in.readUTF();
        int size = in.readInt();
        if (size < 0) {
            throw new IOException("Invalid download size: " + size);
        }
        byte[] bytes = new byte[size];
        in.readFully(bytes);

        Path outPath = Paths.get(outputPath);
        boolean treatAsDirectory;
        if (Files.exists(outPath)) {
            treatAsDirectory = Files.isDirectory(outPath);
        } else {
            // If user passes a trailing slash/backslash, or uses the default "downloads",
            // treat it as a directory even if it doesn't exist yet.
            treatAsDirectory = "downloads".equals(outputPath)
 outputPath.endsWith("/")
 outputPath.endsWith("\\");
        }

        if (treatAsDirectory) {
            Files.createDirectories(outPath);
            outPath = outPath.resolve(filename);
        } else if (outPath.getParent() != null) {
            Files.createDirectories(outPath.getParent());
        }
        Files.write(outPath, bytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        System.out.println("[download] Saved to " + outPath + " (" + bytes.length + " bytes)");
    }

    private static void readStatus(DataInputStream in) throws IOException {
        byte status = in.readByte();
        if (status == Protocol.RES_OK) return;
        if (status == Protocol.RES_ERROR) {
            String msg = in.readUTF();
            throw new IOException("Server error: " + msg);
        }
        throw new IOException("Unknown server status: " + status);
    }

    private static String[] splitArgs(String line) {
        // minimal splitting: supports quoted paths "C:\\path with spaces\\a.jpg"
        java.util.List<String> out = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
                continue;
            }
            if (!inQuotes && Character.isWhitespace(c)) {
                if (cur.length() > 0) {
                    out.@@add(cur.toString());
                    cur.setLength(0);
                }
                continue;
            }
            cur.append(c);
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out.toArray(new String[0]);
    }

    private static Integer tryParseInt(String v) {
        try {
            return Integer.parseInt(v);
        } catch (Exception e) {
            return null;
        }
    }

    private static Path resolveSampleImagePath(int n) {
        String file = SAMPLE_FILES[Math.floorMod(n, SAMPLE_FILES.length)];

        // Try a few common working directories.
        Path[] candidates = new Path[]{
                Paths.get(file),
                Paths.get("Pics", file),
                Paths.get("imagestoreq", "Pics", file),
                Paths.get("image_storage_queue", "imagestoreq", "Pics", file)
        };

        for (Path p : candidates) {
            if (Files.exists(p)) return p;
        }

        // Fallback to a repo-relative path commonly used on this machine.
        return Paths.get(
                "Labs", "Lab_2", "Part I", "lab2part1",
                "image_storage_queue", "imagestoreq", "Pics", file
        );
    }

    public static void main(String[] args) throws Exception {
        boolean interactive = false;
        java.util.List<String> positional = new java.util.ArrayList<>();
        for (String a : args) {
            if ("--interactive".equalsIgnoreCase(a)) {
                interactive = true;
            } else {
                positional.add(a);
            }
        }

        String host = "127.0.0.1";
        int port = Protocol.DEFAULT_PORT;
        if (positional.size() >= 1 && !positional.get(0).isBlank()) host = positional.get(0);
        if (positional.size() >= 2 && !positional.get(1).isBlank()) port = Integer.parseInt(positional.get(1));

        ImageClient client = new ImageClient(host, port);
        if (interactive) {
            client.runInteractive();
        } else {
            client.runScriptedDemo();
        }
    }
}

```


#### Short summary: 

empty definition using pc, found symbol in pc: java/util/List#add().