#define _POSIX_C_SOURCE 200809L

#include <errno.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

static void die(const char *msg) {
    fprintf(stderr, "[ex3] %s (errno=%d: %s)\n", msg, errno, strerror(errno));
    exit(1);
}

static void write_exact(int fd, const void *buf, size_t n) {
    const unsigned char *p = (const unsigned char *)buf;
    size_t off = 0;
    while (off < n) {
        ssize_t w = write(fd, p + off, n - off);
        if (w < 0) {
            if (errno == EINTR) continue;
            die("write() failed");
        }
        off += (size_t)w;
    }
}

static void read_exact(int fd, void *buf, size_t n) {
    unsigned char *p = (unsigned char *)buf;
    size_t off = 0;
    while (off < n) {
        ssize_t r = read(fd, p + off, n - off);
        if (r < 0) {
            if (errno == EINTR) continue;
            die("read() failed");
        }
        if (r == 0) {
            fprintf(stderr, "[ex3] Unexpected EOF while reading from pipe\n");
            exit(1);
        }
        off += (size_t)r;
    }
}

static void print_matrix(const char *title, const int *M, int rows, int cols) {
    printf("%s\n", title);
    for (int i = 0; i < rows; i++) {
        printf("  ");
        for (int j = 0; j < cols; j++) {
            printf("%4d", M[i * cols + j]);
        }
        printf("\n");
    }
}

static void add_rows(const int *A, const int *B, int *C, int cols, int start_row, int end_row) {
    for (int i = start_row; i < end_row; i++) {
        for (int j = 0; j < cols; j++) {
            C[i * cols + j] = A[i * cols + j] + B[i * cols + j];
        }
    }
}

int main(void) {
    // 4x4 matrices, split by rows: parent computes rows 0-1, child computes rows 2-3.
    const int R = 4;
    const int C = 4;

    const int A[16] = {
        1, 2, 3, 4,
        5, 6, 7, 8,
        9, 10, 11, 12,
        13, 14, 15, 16
    };

    const int B[16] = {
        16, 15, 14, 13,
        12, 11, 10, 9,
        8, 7, 6, 5,
        4, 3, 2, 1
    };

    int Csum[16];
    memset(Csum, 0, sizeof(Csum));

    // Child -> parent pipe to send computed last 2 rows (8 ints).
    int pfd[2];
    if (pipe(pfd) != 0) die("pipe() failed");

    pid_t child = fork();
    if (child < 0) die("fork() failed");

    const int rows_per_proc = R / 2; // 2

    if (child == 0) {
        close(pfd[0]);

        int local[8];
        memset(local, 0, sizeof(local));

        int start_row = rows_per_proc;
        int end_row = R;

        // Compute rows 2..3 into local buffer (packed).
        for (int i = start_row; i < end_row; i++) {
            for (int j = 0; j < C; j++) {
                local[(i - start_row) * C + j] = A[i * C + j] + B[i * C + j];
            }
        }

        write_exact(pfd[1], local, sizeof(local));
        close(pfd[1]);

        printf("[ex3-child] pid=%ld computed rows %d..%d\n", (long)getpid(), start_row, end_row - 1);
        return 0;
    }

    // Parent
    close(pfd[1]);

    int start_row = 0;
    int end_row = rows_per_proc;

    add_rows(A, B, Csum, C, start_row, end_row);
    printf("[ex3-parent] pid=%ld computed rows %d..%d\n", (long)getpid(), start_row, end_row - 1);

    int tail[8];
    read_exact(pfd[0], tail, sizeof(tail));
    close(pfd[0]);

    // Place child's rows into the final Csum.
    for (int i = rows_per_proc; i < R; i++) {
        for (int j = 0; j < C; j++) {
            Csum[i * C + j] = tail[(i - rows_per_proc) * C + j];
        }
    }

    int status = 0;
    (void)waitpid(child, &status, 0);

    print_matrix("[ex3] Matrix A:", A, R, C);
    print_matrix("[ex3] Matrix B:", B, R, C);
    print_matrix("[ex3] A + B (two processes, pipe transfer):", Csum, R, C);

    return 0;
}
