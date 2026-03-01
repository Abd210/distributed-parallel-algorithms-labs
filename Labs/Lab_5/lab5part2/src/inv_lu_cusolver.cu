#include <cstdio>
#include <cstdlib>

#include <cuda_runtime.h>
#include <cublas_v2.h>
#include <cusolverDn.h>

#include "lab5p2_checks.cuh"
#include "lab5p2_matrix.cuh"

static void fill_identity_colmajor(double* I, int ldI, int N) {
    for (int j = 0; j < N; j++) {
        for (int i = 0; i < N; i++) {
            l5p2_set_colmajor(I, ldI, i, j, (i == j) ? 1.0 : 0.0);
        }
    }
}

void l5p2_run_inverse(int N) {
    const int ldA = N;

    const size_t bytes = (size_t)ldA * (size_t)N * sizeof(double);

    double* hA = (double*)std::malloc(bytes);
    double* hInv = (double*)std::malloc(bytes);

    if (!hA || !hInv) {
        std::fprintf(stderr, "L5P2|INV|ERROR|host-allocation\n");
        std::exit(1);
    }

    l5p2_fill_invertible_colmajor(hA, ldA, N);

    // Inverse will be computed by solving A * X = I
    fill_identity_colmajor(hInv, ldA, N);

    if (N <= 10) l5p2_print_block("A", hA, ldA, N, N, 10, 10);

    cusolverDnHandle_t solver = nullptr;
    L5P2_CUSOLVER(cusolverDnCreate(&solver));

    double* dA = nullptr;
    double* dB = nullptr; // will become inverse
    int* dIpiv = nullptr;
    int* dInfo = nullptr;

    L5P2_CUDA(cudaMalloc(&dA, bytes));
    L5P2_CUDA(cudaMalloc(&dB, bytes));
    L5P2_CUDA(cudaMalloc(&dIpiv, (size_t)N * sizeof(int)));
    L5P2_CUDA(cudaMalloc(&dInfo, sizeof(int)));

    L5P2_CUDA(cudaMemcpy(dA, hA, bytes, cudaMemcpyHostToDevice));
    L5P2_CUDA(cudaMemcpy(dB, hInv, bytes, cudaMemcpyHostToDevice));

    int workDoubles = 0;
    L5P2_CUSOLVER(cusolverDnDgetrf_bufferSize(solver, N, N, dA, ldA, &workDoubles));

    double* dWork = nullptr;
    L5P2_CUDA(cudaMalloc(&dWork, (size_t)workDoubles * sizeof(double)));

    cudaEvent_t t0, t1;
    L5P2_CUDA(cudaEventCreate(&t0));
    L5P2_CUDA(cudaEventCreate(&t1));

    L5P2_CUDA(cudaEventRecord(t0));

    // LU factorization
    L5P2_CUSOLVER(cusolverDnDgetrf(solver, N, N, dA, ldA, dWork, dIpiv, dInfo));
    L5P2_CUDA(cudaDeviceSynchronize());

    int info = 0;
    L5P2_CUDA(cudaMemcpy(&info, dInfo, sizeof(int), cudaMemcpyDeviceToHost));
    if (info != 0) {
        std::fprintf(stderr, "L5P2|INV|ERROR|getrf_info=%d\n", info);
        std::exit(1);
    }

    // Solve A * X = I (N RHS columns). X overwrites dB.
    L5P2_CUSOLVER(cusolverDnDgetrs(solver, CUBLAS_OP_N, N, N, dA, ldA, dIpiv, dB, ldA, dInfo));
    L5P2_CUDA(cudaDeviceSynchronize());

    L5P2_CUDA(cudaMemcpy(&info, dInfo, sizeof(int), cudaMemcpyDeviceToHost));
    if (info != 0) {
        std::fprintf(stderr, "L5P2|INV|ERROR|getrs_info=%d\n", info);
        std::exit(1);
    }

    L5P2_CUDA(cudaEventRecord(t1));
    L5P2_CUDA(cudaEventSynchronize(t1));

    float ms = 0.0f;
    L5P2_CUDA(cudaEventElapsedTime(&ms, t0, t1));

    L5P2_CUDA(cudaMemcpy(hInv, dB, bytes, cudaMemcpyDeviceToHost));

    if (N <= 10) l5p2_print_block("A_inv", hInv, ldA, N, N, 10, 10);

    double residual = l5p2_residual_max_abs_A_Ainv_minus_I(hA, ldA, hInv, ldA, N);

    std::printf("L5P2|INV|gpu_ms=%.3f|max_abs_residual=%.3e\n", ms, residual);

    L5P2_CUDA(cudaEventDestroy(t0));
    L5P2_CUDA(cudaEventDestroy(t1));

    cudaFree(dWork);
    cudaFree(dA);
    cudaFree(dB);
    cudaFree(dIpiv);
    cudaFree(dInfo);

    L5P2_CUSOLVER(cusolverDnDestroy(solver));

    std::free(hA);
    std::free(hInv);
}
