NVCC ?= nvcc

# Example: make ARCH=sm_86
ARCH ?= sm_86

INC = -Iinclude
NVCCFLAGS = -O2 -std=c++14 $(INC) -arch=$(ARCH)

BIN_DIR = bin
OUT = $(BIN_DIR)/lab5p2_cuda

SRCS = \
	src/main_runner.cu \
	src/gemm_cublas.cu \
	src/inv_lu_cusolver.cu

.PHONY: all clean run

all: $(OUT)

$(BIN_DIR):
	mkdir -p $(BIN_DIR)

$(OUT): $(SRCS) | $(BIN_DIR)
	$(NVCC) $(NVCCFLAGS) $(SRCS) -o $@ -lcublas -lcusolver

run: all
	$(OUT)

clean:
	rm -rf $(BIN_DIR)
