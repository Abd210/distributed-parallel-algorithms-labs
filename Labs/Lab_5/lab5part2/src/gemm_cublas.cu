#include <cstdio>
#include <cstdlib>

#include <cuda_runtime.h>
#include <cublas_v2.h>

#include "lab5p2_checks.cuh"
#include "lab5p2_matrix.cuh"

void l5p2_run_gemm(int M, int K, int N) {
    // Column-major leading dimensions
    const int ldA = M;
    const int ldB = K;
    const int ldC = M;

    const size_t bytesA = (size_t)ldA * (size_t)K * sizeof(float);
    const size_t bytesB = (size_t)ldB * (size_t)N * sizeof(float);
    const size_t bytesC = (size_t)ldC * (size_t)N * sizeof(float);

    float* hA = (float*)std::malloc(bytesA);
    float* hB = (float*)std::malloc(bytesB);
    float* hC = (float*)std::malloc(bytesC);
    float* hCref = (float*)std::malloc(bytesC);

    if (!hA || !hB || !hC || !hCref) {
        std::fprintf(stderr, "L5P2|GEMM|ERROR|host-allocation\n");
        std::exit(1);
    }

    l5p2_fill_gemm_inputs_colmajor(hA, ldA, M, K, hB, ldB, K, N);

    // Print small matrices only
    if (M <= 8 && K <= 8) l5p2_print_block("A", hA, ldA, M, K, 8, 8);
    if (K <= 8 && N <= 8) l5p2_print_block("B", hB, ldB, K, N, 8, 8);

    float* dA = nullptr;
    float* dB = nullptr;
    float* dC = nullptr;

    L5P2_CUDA(cudaMalloc(&dA, bytesA));
    L5P2_CUDA(cudaMalloc(&dB, bytesB));
    L5P2_CUDA(cudaMalloc(&dC, bytesC));

    L5P2_CUDA(cudaMemcpy(dA, hA, bytesA, cudaMemcpyHostToDevice));
    L5P2_CUDA(cudaMemcpy(dB, hB, bytesB, cudaMemcpyHostToDevice));
    L5P2_CUDA(cudaMemset(dC, 0, bytesC));

    cublasHandle_t blas = nullptr;
    L5P2_CUBLAS(cublasCreate(&blas));

    const float alpha = 1.0f;
    const float beta = 0.0f;

    // C = alpha*A*B + beta*C
    // A is (M x K), B is (K x N), C is (M x N)
    cudaEvent_t t0, t1;
    L5P2_CUDA(cudaEventCreate(&t0));
    L5P2_CUDA(cudaEventCreate(&t1));

    L5P2_CUDA(cudaEventRecord(t0));
    L5P2_CUBLAS(cublasSgemm(blas,
                            CUBLAS_OP_N, CUBLAS_OP_N,
                            M, N, K,
                            &alpha,
                            dA, ldA,
                            dB, ldB,
                            &beta,
                            dC, ldC));
    L5P2_CUDA(cudaEventRecord(t1));
    L5P2_CUDA(cudaEventSynchronize(t1));

    float ms = 0.0f;
    L5P2_CUDA(cudaEventElapsedTime(&ms, t0, t1));

    L5P2_CUDA(cudaMemcpy(hC, dC, bytesC, cudaMemcpyDeviceToHost));

    // CPU reference for correctness check
    l5p2_cpu_gemm_colmajor(hA, ldA, hB, ldB, hCref, ldC, M, K, N);
    double maxDiff = l5p2_max_abs_diff_colmajor(hC, ldC, hCref, ldC, M, N);
    double chk = l5p2_checksum_colmajor_f32(hC, ldC, M, N);

    if (M <= 8 && N <= 8) l5p2_print_block("C_gpu", hC, ldC, M, N, 8, 8);

    std::printf("L5P2|GEMM|gpu_ms=%.3f|max_abs_diff=%.3e|checksum=%.6e\n", ms, maxDiff, chk);

    L5P2_CUDA(cudaEventDestroy(t0));
    L5P2_CUDA(cudaEventDestroy(t1));

    L5P2_CUBLAS(cublasDestroy(blas));

    cudaFree(dA);
    cudaFree(dB);
    cudaFree(dC);

    std::free(hA);
    std::free(hB);
    std::free(hC);
    std::free(hCref);
}
