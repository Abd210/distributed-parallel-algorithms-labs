final class CalcProtocol {
    private CalcProtocol() {}

    static final int DEFAULT_PORT = 9104;

    // Request types
    static final byte REQ_COMPUTE = 1;
    static final byte REQ_QUIT = 2;

    // Response status
    static final byte RES_OK = 1;
    static final byte RES_ERR = 2;
}
