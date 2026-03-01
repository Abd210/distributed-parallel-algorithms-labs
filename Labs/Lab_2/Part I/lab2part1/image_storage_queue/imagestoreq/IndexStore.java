package imagestoreq;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

/**
 * Simple persistence: tab-separated file with escaping for tabs/newlines.
 *
 * Columns:
 *   id, keyword, originalFilename, storedFilename, sizeBytes, uploadedAtEpochMillis
 */
public final class IndexStore {
    private final Path indexFile;

    public IndexStore(Path storageDir) {
        this.indexFile = storageDir.resolve("index.tsv");
    }

    public List<ImageRecord> load() throws IOException {
        if (!Files.exists(indexFile)) return new ArrayList<>();

        List<ImageRecord> out = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(indexFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] cols = line.split("\t", -1);
                if (cols.length < 6) continue;

                String id = unescape(cols[0]);
                String keyword = unescape(cols[1]);
                String originalFilename = unescape(cols[2]);
                String storedFilename = unescape(cols[3]);
                long sizeBytes;
                long epochMillis;
                try {
                    sizeBytes = Long.parseLong(cols[4]);
                    epochMillis = Long.parseLong(cols[5]);
                } catch (NumberFormatException e) {
                    continue;
                }

                out.add(new ImageRecord(
                        id,
                        keyword,
                        originalFilename,
                        storedFilename,
                        sizeBytes,
                        Instant.ofEpochMilli(epochMillis)
                ));
            }
        }
        return out;
    }

    public synchronized void append(ImageRecord record) throws IOException {
        Files.createDirectories(indexFile.getParent());
        try (BufferedWriter bw = Files.newBufferedWriter(
                indexFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        )) {
            bw.write(escape(record.id));
            bw.write('\t');
            bw.write(escape(record.keyword));
            bw.write('\t');
            bw.write(escape(record.originalFilename));
            bw.write('\t');
            bw.write(escape(record.storedFilename));
            bw.write('\t');
            bw.write(Long.toString(record.sizeBytes));
            bw.write('\t');
            bw.write(Long.toString(record.uploadedAt.toEpochMilli()));
            bw.newLine();
        }
    }

    private static String escape(String v) {
        if (v == null) return "";
        return v
                .replace("\\", "\\\\")
                .replace("\t", "\\t")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static String unescape(String v) {
        if (v == null) return "";
        StringBuilder sb = new StringBuilder(v.length());
        for (int i = 0; i < v.length(); i++) {
            char c = v.charAt(i);
            if (c == '\\' && i + 1 < v.length()) {
                char n = v.charAt(i + 1);
                if (n == 't') {
                    sb.append('\t');
                    i++;
                    continue;
                }
                if (n == 'n') {
                    sb.append('\n');
                    i++;
                    continue;
                }
                if (n == 'r') {
                    sb.append('\r');
                    i++;
                    continue;
                }
                if (n == '\\') {
                    sb.append('\\');
                    i++;
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }
}
