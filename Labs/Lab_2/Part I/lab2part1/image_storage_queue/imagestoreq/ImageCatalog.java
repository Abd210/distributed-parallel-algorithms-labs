package imagestoreq;

import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

/**
 * In-memory index of keyword -> images, backed by a very small append-only index file.
 */
public final class ImageCatalog {
    private final Path storageDir;
    private final IndexStore indexStore;

    private final Map<String, List<ImageRecord>> byKeyword = new HashMap<>();
    private final Map<String, ImageRecord> byId = new HashMap<>();

    public ImageCatalog(Path storageDir) throws IOException {
        this.storageDir = storageDir;
        this.indexStore = new IndexStore(storageDir);
        Files.createDirectories(storageDir);

        for (ImageRecord record : indexStore.load()) {
            addToMemory(record);
        }
    }

    public synchronized ImageRecord addUpload(String keyword, String originalFilename, byte[] bytes) throws IOException {
        String id = UUID.randomUUID().toString().replace("-", "");
        String safeName = (originalFilename == null || originalFilename.isBlank()) ? "upload.bin" : originalFilename;
        safeName = safeName.replaceAll("[^a-zA-Z0-9._-]", "_");

        String storedFilename = id + "_" + safeName;
        Path outPath = storageDir.resolve(storedFilename);

        Files.write(outPath, bytes, StandardOpenOption.CREATE_NEW);

        ImageRecord record = new ImageRecord(
                id,
                normalizeKeyword(keyword),
                safeName,
                storedFilename,
                bytes.length,
                Instant.now()
        );

        indexStore.append(record);
        addToMemory(record);
        return record;
    }

    public synchronized List<ImageRecord> search(String keyword) {
        String key = normalizeKeyword(keyword);
        List<ImageRecord> list = byKeyword.getOrDefault(key, Collections.emptyList());
        // Return newest first
        List<ImageRecord> copy = new ArrayList<>(list);
        Collections.reverse(copy);
        if (copy.size() > Protocol.MAX_RESULTS) {
            return copy.subList(0, Protocol.MAX_RESULTS);
        }
        return copy;
    }

    public synchronized Optional<ImageRecord> getById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(byId.get(id));
    }

    public Path resolveStoredPath(ImageRecord record) {
        return storageDir.resolve(record.storedFilename);
    }

    private void addToMemory(ImageRecord record) {
        byId.put(record.id, record);
        byKeyword.computeIfAbsent(record.keyword, k -> new ArrayList<>()).add(record);
    }

    private static String normalizeKeyword(String keyword) {
        if (keyword == null) return "";
        return keyword.trim().toLowerCase(Locale.ROOT);
    }
}
