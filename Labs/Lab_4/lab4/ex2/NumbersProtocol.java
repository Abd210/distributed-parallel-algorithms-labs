final class NumbersProtocol {
    private NumbersProtocol() {}

    static final int DEFAULT_PORT = 9105;

    static final byte REQ_COMPUTE = 1;
    static final byte REQ_QUIT = 2;

    static final byte RES_OK = 1;
    static final byte RES_ERR = 2;
}
