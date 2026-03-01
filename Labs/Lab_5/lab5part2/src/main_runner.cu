#include <cstdio>
#include <cstdlib>
#include <cstring>

#include <cuda_runtime.h>

#include "lab5p2_gemm.cuh"
#include "lab5p2_inv.cuh"

static void print_gpu_summary() {
    int dev = 0;
    cudaDeviceProp prop{};

    if (cudaGetDevice(&dev) != cudaSuccess) {
        std::printf("L5P2|GPU|INFO|no-cuda-device\n");
        return;
    }
    cudaGetDeviceProperties(&prop, dev);

    int runtimeV = 0;
    int driverV = 0;
    cudaRuntimeGetVersion(&runtimeV);
    cudaDriverGetVersion(&driverV);

    std::printf("L5P2|GPU|device=%d|name=%s|cc=%d.%d|sms=%d|driver=%d|runtime=%d\n",
                dev, prop.name, prop.major, prop.minor, prop.multiProcessorCount, driverV, runtimeV);
}

static void usage(const char* exe) {
    std::printf("Usage:\n");
    std::printf("  %s                 (runs GEMM + INVERSE with defaults)\n", exe);
    std::printf("  %s --gemm M K N     (runs only matrix multiplication)\n", exe);
    std::printf("  %s --inv N          (runs only matrix inverse)\n", exe);
    std::printf("  %s --help\n", exe);
}

int main(int argc, char** argv) {
    print_gpu_summary();

    // Defaults
    int doGemm = 1;
    int doInv = 1;
    int M = 128, K = 128, N = 128;
    int invN = 8;

    if (argc >= 2) {
        if (std::strcmp(argv[1], "--help") == 0 || std::strcmp(argv[1], "-h") == 0) {
            usage(argv[0]);
            return 0;
        }
        if (std::strcmp(argv[1], "--gemm") == 0) {
            doInv = 0;
            if (argc != 5) {
                usage(argv[0]);
                return 2;
            }
            M = std::atoi(argv[2]);
            K = std::atoi(argv[3]);
            N = std::atoi(argv[4]);
        } else if (std::strcmp(argv[1], "--inv") == 0) {
            doGemm = 0;
            if (argc != 3) {
                usage(argv[0]);
                return 2;
            }
            invN = std::atoi(argv[2]);
        } else {
            usage(argv[0]);
            return 2;
        }
    }

    if (doGemm) {
        std::printf("L5P2|TASK|GEMM|M=%d|K=%d|N=%d\n", M, K, N);
        l5p2_run_gemm(M, K, N);
    }

    if (doInv) {
        std::printf("L5P2|TASK|INVERSE|N=%d\n", invN);
        l5p2_run_inverse(invN);
    }

    std::printf("L5P2|DONE\n");
    return 0;
}
