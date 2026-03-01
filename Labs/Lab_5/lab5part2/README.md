# Lab 5 — Part II (`lab5part2`) — CUDA

This folder is a **rewritten** CUDA solution that still provides the required functionalities:

- (a) Matrix multiplication (GPU)
- (b) Inverse of a matrix (GPU)

Differences vs the original `Part II` folder:
- New folder structure (`include/`, `src/`, `scripts/`, `bin/`)
- Different filenames
- Different implementation choices:
  - GEMM uses **cuBLAS `cublasSgemm`**
  - Inverse uses **cuSOLVER LU factorization + solve** (`getrf` + `getrs`) on **column-major** matrices
- Different output format (tagged lines like `L5P2|...`)

## Files

- `src/main_runner.cu` — main program + CLI
- `src/gemm_cublas.cu` — matrix multiplication using cuBLAS
- `src/inv_lu_cusolver.cu` — matrix inverse using cuSOLVER
- `include/*.cuh` — helpers + checks
- `scripts/build_win.cmd` — Windows build helper

## Run modes

By default it runs both tasks.

- Run both:
  - `lab5p2_cuda.exe`
- Run only matrix multiplication:
  - `lab5p2_cuda.exe --gemm M K N`
- Run only inverse:
  - `lab5p2_cuda.exe --inv N`

Example:

```text
L5P2|GPU|device=0|name=...|cc=8.6|sms=...
L5P2|TASK|GEMM|M=128|K=128|N=128
L5P2|GEMM|gpu_ms=...|max_abs_diff=...|checksum=...
L5P2|TASK|INVERSE|N=8
L5P2|INV|gpu_ms=...|max_abs_residual=...
L5P2|DONE
```

## Build on Windows (recommended)

### 1) Requirements

- NVIDIA GPU + driver (verify with `nvidia-smi`)
- CUDA Toolkit installed (provides `nvcc`, `cublas`, `cusolver`)
- Visual Studio **2019/2022** Build Tools (host compiler for `nvcc`)

### 2) Open the correct terminal

Open one of these:
- `x64 Native Tools Command Prompt for VS 2022`
- `Visual Studio 2019 Developer Command Prompt`

If you compile from a newer Visual Studio prompt (newer than 2022), `nvcc` may fail with:

```text
unsupported Microsoft Visual Studio version! Only the versions between 2019 and 2022 (inclusive) are supported!
```

Fix: install VS 2019/2022 Build Tools and use the matching **x64** Developer Command Prompt.

### 3) Build

From that prompt:

```bat
cd "C:\Users\Abd\Desktop\DPI\distributed-parallel-algorithms-labs\Labs\Lab_5\lab5part2"
scripts\build_win.cmd
```

Optional:
- Pass a different GPU arch (example: RTX 40xx is typically `sm_89`): `scripts\build_win.cmd sm_89`
- Temporary workaround if you *must* compile with a newer MSVC (not recommended):

```bat
set ALLOW_UNSUPPORTED=1
scripts\build_win.cmd
```

### 4) Run

```bat
bin\lab5p2_cuda.exe
```

## Build on Linux

If you have CUDA installed on Linux:

```bash
cd Labs/Lab_5/lab5part2
make ARCH=sm_86
./bin/lab5p2_cuda
```

## Notes

- Matrices are stored **column-major** internally to match cuBLAS/cuSOLVER conventions.
- For small sizes (like inverse `N<=10`) the program prints the full matrix blocks.
- Correctness checks:
  - GEMM: compares GPU output vs CPU reference (`max_abs_diff`)
  - Inverse: reports `max_abs_residual = max |A*A^{-1} - I|`
