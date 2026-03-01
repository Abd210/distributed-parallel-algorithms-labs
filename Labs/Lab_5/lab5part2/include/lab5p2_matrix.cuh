#pragma once

#include <cmath>
#include <cstddef>
#include <cstdio>

// Column-major storage helpers (BLAS/LAPACK friendly)
// element (row i, col j) at index j*ld + i

template <typename T>
static inline T l5p2_get_colmajor(const T* M, int ld, int i, int j) {
    return M[j * ld + i];
}

template <typename T>
static inline void l5p2_set_colmajor(T* M, int ld, int i, int j, T v) {
    M[j * ld + i] = v;
}

static inline void l5p2_fill_gemm_inputs_colmajor(float* A, int ldA, int M, int K,
                                                 float* B, int ldB, int K2, int N) {
    (void)K2;
    // Deterministic pattern (not random)
    for (int j = 0; j < K; j++) {
        for (int i = 0; i < M; i++) {
            float v = (float)(((i + 3 * j) % 23) - 11) / 11.0f;
            l5p2_set_colmajor(A, ldA, i, j, v);
        }
    }

    for (int j = 0; j < N; j++) {
        for (int i = 0; i < K; i++) {
            float v = (float)(((7 * i + j) % 19) - 9) / 9.0f;
            l5p2_set_colmajor(B, ldB, i, j, v);
        }
    }
}

static inline void l5p2_fill_invertible_colmajor(double* A, int ldA, int N) {
    // Make a diagonal-dominant matrix in column-major form.
    for (int j = 0; j < N; j++) {
        for (int i = 0; i < N; i++) {
            double v = (i == j) ? (double)(N) : 0.05;
            v += 0.001 * (double)(i + 2 * j);
            l5p2_set_colmajor(A, ldA, i, j, v);
        }
    }
}

template <typename T>
static inline void l5p2_print_block(const char* tag, const T* M, int ld, int rows, int cols, int rmax, int cmax) {
    int R = (rows < rmax) ? rows : rmax;
    int C = (cols < cmax) ? cols : cmax;

    std::printf("L5P2|MATRIX|%s|top-left=%dx%d\n", tag, R, C);
    for (int i = 0; i < R; i++) {
        std::printf("  ");
        for (int j = 0; j < C; j++) {
            double v = (double)l5p2_get_colmajor(M, ld, i, j);
            std::printf("%11.6f ", v);
        }
        std::printf("\n");
    }
}

static inline void l5p2_cpu_gemm_colmajor(const float* A, int ldA, const float* B, int ldB, float* C, int ldC,
                                         int M, int K, int N) {
    for (int j = 0; j < N; j++) {
        for (int i = 0; i < M; i++) {
            double acc = 0.0;
            for (int k = 0; k < K; k++) {
                acc += (double)l5p2_get_colmajor(A, ldA, i, k) * (double)l5p2_get_colmajor(B, ldB, k, j);
            }
            l5p2_set_colmajor(C, ldC, i, j, (float)acc);
        }
    }
}

static inline double l5p2_max_abs_diff_colmajor(const float* X, int ldX, const float* Y, int ldY, int rows, int cols) {
    double m = 0.0;
    for (int j = 0; j < cols; j++) {
        for (int i = 0; i < rows; i++) {
            double d = std::fabs((double)l5p2_get_colmajor(X, ldX, i, j) - (double)l5p2_get_colmajor(Y, ldY, i, j));
            if (d > m) m = d;
        }
    }
    return m;
}

static inline double l5p2_checksum_colmajor_f32(const float* X, int ldX, int rows, int cols) {
    double s = 0.0;
    for (int j = 0; j < cols; j++) {
        for (int i = 0; i < rows; i++) {
            s += (double)l5p2_get_colmajor(X, ldX, i, j);
        }
    }
    return s;
}

static inline double l5p2_residual_max_abs_A_Ainv_minus_I(const double* A, int ldA, const double* Ainv, int ldInv, int N) {
    double maxErr = 0.0;
    for (int j = 0; j < N; j++) {
        for (int i = 0; i < N; i++) {
            double acc = 0.0;
            for (int k = 0; k < N; k++) {
                acc += l5p2_get_colmajor(A, ldA, i, k) * l5p2_get_colmajor(Ainv, ldInv, k, j);
            }
            double target = (i == j) ? 1.0 : 0.0;
            double err = std::fabs(acc - target);
            if (err > maxErr) maxErr = err;
        }
    }
    return maxErr;
}
