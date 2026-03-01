
# Lab 5 — Part I (`lab5part1`)

These are rewritten versions of the 3 exercises using **two OS processes** (via `fork()`) and **IPC using pipes** (`pipe()`), not MPI.

## Important (Windows)

This project uses POSIX APIs (`fork`, `pipe`, `waitpid`). That means:

- It **will not build/run in plain Windows PowerShell** with MSVC.
- You need a POSIX environment on Windows (recommended options below).

## Build + Run

### Option A (Windows) — MSYS2 (works without WSL)

1) Install MSYS2: https://www.msys2.org/

2) Open **MSYS2 MSYS** shell (important: *MSYS*, not MinGW).

3) Install toolchain:

```bash
pacman -Syu
pacman -S --needed make gcc
```

4) Build and run (path example):

```bash
cd /c/Users/Abd/Desktop/DPI/distributed-parallel-algorithms-labs/Labs/Lab_5/lab5part1
make
./bin/ex1_sum_array
./bin/ex2_avg_send
./bin/ex3_matrix_add
```

### Option B (Windows) — Docker (no local gcc/make)

If you have Docker Desktop installed, you can compile and run inside a Linux container:

```powershell
cd "C:\Users\Abd\Desktop\DPI\distributed-parallel-algorithms-labs\Labs\Lab_5\lab5part1"
docker run --rm -v "${PWD}:/work" -w /work gcc:13 bash -lc "make && ./bin/ex1_sum_array && ./bin/ex2_avg_send && ./bin/ex3_matrix_add"
```

### Option C (Windows) — WSL2 Ubuntu

If you prefer WSL2, install Ubuntu then build normally.

PowerShell (admin might be required depending on your setup):

```powershell
wsl --install -d Ubuntu
```

Then inside Ubuntu:

```bash
sudo apt update
sudo apt install -y build-essential
cd /mnt/c/Users/Abd/Desktop/DPI/distributed-parallel-algorithms-labs/Labs/Lab_5/lab5part1
make
./bin/ex1_sum_array
./bin/ex2_avg_send
./bin/ex3_matrix_add
```

### Option D (Linux / Ubuntu)

```bash
sudo apt update
sudo apt install -y build-essential
cd Labs/Lab_5/lab5part1
make
```

Binaries are created in `./bin/`.

## Run

### Exercise 1 — Sum of 6-element array (split across 2 processes)

```bash
./bin/ex1_sum_array
```

What it does:
- Parent computes sum of first 3 elements
- Child computes sum of last 3 elements
- Child sends partial sum to parent through a pipe

### Exercise 2 — Average computed then sent to second process

```bash
./bin/ex2_avg_send
```

What it does:
- Parent computes average of 10 elements
- Parent sends the `double` average to the child through a pipe
- Child prints the received average

### Exercise 3 — Matrix addition (split rows across 2 processes)

```bash
./bin/ex3_matrix_add
```

What it does:
- Two 4x4 matrices `A` and `B`
- Parent computes rows 0..1 of `C = A + B`
- Child computes rows 2..3 and sends those rows back to parent
- Parent prints `A`, `B`, and `C`

## Notes

- Output includes `pid` values so you can see that **two processes** are actually used.
- If you want, I can also add command-line input (custom arrays/matrices) — kept fixed here to match typical lab style.
