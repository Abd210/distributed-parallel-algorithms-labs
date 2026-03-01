#define _POSIX_C_SOURCE 200809L

#include <errno.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

static void die(const char *msg) {
    fprintf(stderr, "[ex2] %s (errno=%d: %s)\n", msg, errno, strerror(errno));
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
            fprintf(stderr, "[ex2] Unexpected EOF while reading from pipe\n");
            exit(1);
        }
        off += (size_t)r;
    }
}

int main(void) {
    const int n = 10;
    const int a[10] = {3, 7, 2, 9, 4, 5, 1, 8, 6, 10};

    // Parent -> child pipe.
    int pfd[2];
    if (pipe(pfd) != 0) die("pipe() failed");

    pid_t child = fork();
    if (child < 0) die("fork() failed");

    if (child == 0) {
        // Child receives the computed average and prints it.
        close(pfd[1]);
        double avg = 0.0;
        read_exact(pfd[0], &avg, sizeof(avg));
        close(pfd[0]);

        printf("[ex2-child] pid=%ld received average=%.6f\n", (long)getpid(), avg);
        return 0;
    }

    // Parent computes average then sends it to child.
    close(pfd[0]);

    int sum = 0;
    for (int i = 0; i < n; i++) sum += a[i];
    double avg = (double)sum / (double)n;

    write_exact(pfd[1], &avg, sizeof(avg));
    close(pfd[1]);

    printf("[ex2-parent] pid=%ld computed sum=%d, avg=%.6f and sent to child\n",
           (long)getpid(), sum, avg);

    int status = 0;
    (void)waitpid(child, &status, 0);

    return 0;
}
