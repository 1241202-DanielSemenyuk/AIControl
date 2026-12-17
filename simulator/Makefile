# ──────────────────────────────────────────────────────────────
# Makefile for the Flight Simulator
# Compiles all project sources + cJSON using gcc
# ──────────────────────────────────────────────────────────────

CC        = gcc
CFLAGS    = -Wall -Wextra -Werror -pedantic -std=c11 -D_POSIX_C_SOURCE=200809L -g -Iinclude
LDFLAGS   = -lm -lpthread

UNAME_S := $(shell uname -s)
ifeq ($(UNAME_S),Linux)
    LDFLAGS += -lrt
endif

# ── Directories ───────────────────────────────────────────────
SRC_DIR   = src
BUILD_DIR = build
CJSON_DIR = include/cJSON

# ── Source discovery ──────────────────────────────────────────
# All .c files under src/ (recursive)
SRCS      = $(shell find $(SRC_DIR) -name '*.c')
# cJSON library source
CJSON_SRC = $(CJSON_DIR)/cJSON.c

# ── Object files ──────────────────────────────────────────────
# Map src/foo/bar.c → build/foo/bar.o
OBJS      = $(patsubst $(SRC_DIR)/%.c, $(BUILD_DIR)/%.o, $(SRCS))
# cJSON object
CJSON_OBJ = $(BUILD_DIR)/cJSON.o

ALL_OBJS  = $(OBJS) $(CJSON_OBJ)

# ── Target ────────────────────────────────────────────────────
TARGET    = $(BUILD_DIR)/simulator

# ── Phony targets ─────────────────────────────────────────────
.PHONY: all clean run

all: $(TARGET)

# Link
$(TARGET): $(ALL_OBJS)
	@echo "  LINK  $@"
	@$(CC) $(CFLAGS) -o $@ $^ $(LDFLAGS)

# Compile project sources (src/**/*.c → build/**/*.o)
$(BUILD_DIR)/%.o: $(SRC_DIR)/%.c
	@mkdir -p $(dir $@)
	@echo "  CC    $<"
	@$(CC) $(CFLAGS) -c -o $@ $<

# Compile cJSON
$(CJSON_OBJ): $(CJSON_SRC)
	@mkdir -p $(dir $@)
	@echo "  CC    $< (cJSON)"
	@$(CC) -Wall -g -Iinclude -c -o $@ $<

clean:
	@echo "  CLEAN $(BUILD_DIR)"
	@rm -rf $(BUILD_DIR)

run: all
	@echo ""
	@./$(TARGET) 38.0 -10.0 43.0 -3.0 resources/valid_set/Flight_Plan_v0c.json
