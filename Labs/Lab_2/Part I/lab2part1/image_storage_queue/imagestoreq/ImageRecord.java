package imagestoreq;

import java.time.Instant;

public final class ImageRecord {
    public final String id;
    public final String keyword;
    public final String originalFilename;
    public final String storedFilename;
    public final long sizeBytes;
    public final Instant uploadedAt;

    public ImageRecord(
            String id,
            String keyword,
            String originalFilename,
            String storedFilename,
            long sizeBytes,
            Instant uploadedAt
    ) {
        this.id = id;
        this.keyword = keyword;
        this.originalFilename = originalFilename;
        this.storedFilename = storedFilename;
        this.sizeBytes = sizeBytes;
        this.uploadedAt = uploadedAt;
    }
}
