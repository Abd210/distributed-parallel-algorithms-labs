package imagestoreq;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public final class ImageServer {

    private final int port;
    private final Path storageDir;
    private final ImageCatalog catalog;

    public ImageServer(int port, Path storageDir) throws IOException {
        this.port = port;
        this.storageDir = storageDir;
        this.catalog = new ImageCatalog(storageDir);
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("[ImageServer] Listening on 0.0.0.0:" + port);
            System.out.println("[ImageServer] Storage: " + storageDir.toAbsolutePath());

            while (true) {
                Socket socket = serverSocket.accept();
                Thread t = new Thread(() -> handleClient(socket));
                t.setDaemon(true);
                t.start();
            }
        }
    }

    private void handleClient(Socket socket) {
        String remote = socket.getRemoteSocketAddress().toString();
        System.out.println("[ImageServer] Client connected: " + remote);

        try (Socket s = socket;
             DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()))) {

            while (true) {
                byte opcode;
                try {
                    opcode = in.readByte();
                } catch (EOFException eof) {
                    break;
                }

                if (opcode == Protocol.OP_QUIT) {
                    writeOk(out);
                    out.flush();
                    break;
                }

                if (opcode == Protocol.OP_UPLOAD) {
                    handleUpload(in, out);
                    out.flush();
                    continue;
                }

                if (opcode == Protocol.OP_SEARCH) {
                    handleSearch(in, out);
                    out.flush();
                    continue;
                }

                if (opcode == Protocol.OP_DOWNLOAD) {
                    handleDownload(in, out);
                    out.flush();
                    continue;
                }

                writeError(out, "Unknown opcode: " + opcode);
                out.flush();
            }

        } catch (Exception e) {
            System.out.println("[ImageServer] Client error: " + remote + " -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        } finally {
            System.out.println("[ImageServer] Client disconnected: " + remote);
        }
    }

    private void handleUpload(DataInputStream in, DataOutputStream out) throws IOException {
        String keyword = in.readUTF();
        String filename = in.readUTF();
        int size = in.readInt();

        if (size < 0 || (long) size > Protocol.MAX_UPLOAD_BYTES) {
            writeError(out, "Invalid upload size: " + size);
            drain(in, Math.max(0, size));
            return;
        }

        byte[] bytes = new byte[size];
        in.readFully(bytes);

        ImageRecord record = catalog.addUpload(keyword, filename, bytes);

        writeOk(out);
        out.writeUTF(record.id);
        out.writeUTF(record.keyword);
        out.writeUTF(record.originalFilename);
        out.writeLong(record.sizeBytes);
        out.writeUTF(DateTimeFormatter.ISO_INSTANT.format(record.uploadedAt));

        System.out.println("[ImageServer] UPLOAD keyword='" + record.keyword + "' id=" + record.id + " name='" + record.originalFilename + "' bytes=" + record.sizeBytes);
    }

    private void handleSearch(DataInputStream in, DataOutputStream out) throws IOException {
        String keyword = in.readUTF();
        List<ImageRecord> results = catalog.search(keyword);

        writeOk(out);
        out.writeInt(results.size());
        for (ImageRecord r : results) {
            out.writeUTF(r.id);
            out.writeUTF(r.originalFilename);
            out.writeLong(r.sizeBytes);
            out.writeUTF(DateTimeFormatter.ISO_INSTANT.format(r.uploadedAt));
        }

        System.out.println("[ImageServer] SEARCH keyword='" + (keyword == null ? "" : keyword) + "' -> " + results.size() + " result(s)");
    }

    private void handleDownload(DataInputStream in, DataOutputStream out) throws IOException {
        String id = in.readUTF();
        Optional<ImageRecord> recordOpt = catalog.getById(id);
        if (recordOpt.isEmpty()) {
            writeError(out, "Not found: " + id);
            return;
        }

        ImageRecord record = recordOpt.get();
        Path path = catalog.resolveStoredPath(record);
        if (!Files.exists(path)) {
            writeError(out, "File missing on server: " + record.storedFilename);
            return;
        }

        long size = Files.size(path);
        if (size > Integer.MAX_VALUE) {
            writeError(out, "File too large to download: " + size);
            return;
        }

        byte[] bytes = Files.readAllBytes(path);

        writeOk(out);
        out.writeUTF(record.originalFilename);
        out.writeInt(bytes.length);
        out.write(bytes);

        System.out.println("[ImageServer] DOWNLOAD id=" + id + " -> bytes=" + bytes.length);
    }

    private static void writeOk(DataOutputStream out) throws IOException {
        out.writeByte(Protocol.RES_OK);
    }

    private static void writeError(DataOutputStream out, String message) throws IOException {
        out.writeByte(Protocol.RES_ERROR);
        out.writeUTF(message == null ? "" : message);
    }

    private static void drain(DataInputStream in, int size) throws IOException {
        int remaining = size;
        byte[] buf = new byte[8192];
        while (remaining > 0) {
            int read = in.read(buf, 0, Math.min(buf.length, remaining));
            if (read < 0) break;
            remaining -= read;
        }
    }

    public static void main(String[] args) throws Exception {
        int port = Protocol.DEFAULT_PORT;
        if (args.length >= 1 && !args[0].isBlank()) {
            port = Integer.parseInt(args[0]);
        }

        Path storage = Paths.get("server_storage");
        new ImageServer(port, storage).start();
    }
}
