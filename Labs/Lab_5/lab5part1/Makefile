CC=gcc
CFLAGS=-std=c11 -O2 -Wall -Wextra -pedantic

SRC_DIR=src
BIN_DIR=bin

EXES=$(BIN_DIR)/ex1_sum_array $(BIN_DIR)/ex2_avg_send $(BIN_DIR)/ex3_matrix_add

.PHONY: all clean

all: $(EXES)

$(BIN_DIR):
	mkdir -p $(BIN_DIR)

$(BIN_DIR)/ex1_sum_array: $(SRC_DIR)/ex1_sum_array.c | $(BIN_DIR)
	$(CC) $(CFLAGS) -o $@ $<

$(BIN_DIR)/ex2_avg_send: $(SRC_DIR)/ex2_avg_send.c | $(BIN_DIR)
	$(CC) $(CFLAGS) -o $@ $<

$(BIN_DIR)/ex3_matrix_add: $(SRC_DIR)/ex3_matrix_add.c | $(BIN_DIR)
	$(CC) $(CFLAGS) -o $@ $<

clean:
	rm -rf $(BIN_DIR)
