#define _POSIX_C_SOURCE 200809L

#include <errno.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

static void die(const char *msg) {
    fprintf(stderr, "[ex1] %s (errno=%d: %s)\n", msg, errno, strerror(errno));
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
            fprintf(stderr, "[ex1] Unexpected EOF while reading from pipe\n");
            exit(1);
        }
        off += (size_t)r;
    }
}

static int sum_range(const int *a, int start, int end_exclusive) {
    int s = 0;
    for (int i = start; i < end_exclusive; i++) s += a[i];
    return s;
}

int main(void) {
    const int n = 6;
    const int a[6] = {1, 2, 3, 4, 5, 6};

    int pfd[2];
    if (pipe(pfd) != 0) die("pipe() failed");

    pid_t child = fork();
    if (child < 0) die("fork() failed");

    if (child == 0) {
        // Child computes second half and sends partial sum to parent.
        close(pfd[0]);
        int start = n / 2;
        int end = n;
        int partial = sum_range(a, start, end);

        write_exact(pfd[1], &partial, sizeof(partial));
        close(pfd[1]);

        printf("[ex1-child] pid=%ld computed a[%d..%d) sum=%d\n",
               (long)getpid(), start, end, partial);
        return 0;
    }

    // Parent computes first half and receives child's sum.
    close(pfd[1]);
    int start = 0;
    int end = n / 2;
    int parent_partial = sum_range(a, start, end);

    int child_partial = 0;
    read_exact(pfd[0], &child_partial, sizeof(child_partial));
    close(pfd[0]);

    int status = 0;
    (void)waitpid(child, &status, 0);

    int total = parent_partial + child_partial;

    printf("[ex1-parent] pid=%ld computed a[%d..%d) sum=%d\n",
           (long)getpid(), start, end, parent_partial);

    printf("[ex1] array = ");
    for (int i = 0; i < n; i++) printf("%d%s", a[i], (i == n - 1) ? "" : " ");
    printf("\n");

    printf("[ex1] partials: parent=%d, child=%d\n", parent_partial, child_partial);
    printf("[ex1] total sum = %d\n", total);

    return 0;
}
