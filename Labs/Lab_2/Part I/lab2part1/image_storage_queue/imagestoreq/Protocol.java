package imagestoreq;

/**
 * Very small binary protocol over TCP.
 *
 * Frames are:
 *   byte opcode
 *   ... opcode-specific fields
 */
public final class Protocol {
    private Protocol() {}

    public static final int DEFAULT_PORT = 5050;

    public static final byte OP_UPLOAD = 1;   // keyword, filename, size(int), bytes
    public static final byte OP_SEARCH = 2;   // keyword
    public static final byte OP_DOWNLOAD = 3; // imageId
    public static final byte OP_QUIT = 4;

    // Server responses
    public static final byte RES_OK = 10;
    public static final byte RES_ERROR = 11;

    // For search results
    public static final int MAX_RESULTS = 200;
    public static final long MAX_UPLOAD_BYTES = 25L * 1024L * 1024L; // 25MB
}
