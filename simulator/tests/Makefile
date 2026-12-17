CC = gcc
CFLAGS = -I../include -I./unity -Wall -Wextra -D_POSIX_C_SOURCE=200809L -DUNITY_INCLUDE_DOUBLE
LDFLAGS = -lm -lpthread

UNAME_S := $(shell uname -s)
ifeq ($(UNAME_S),Linux)
    LDFLAGS += -lrt
endif

UNITY_SRC = unity/unity.c
SRC_CORE = ../src/core/flight_validator.c ../src/core/area.c
SRC_IO = ../src/io/flight_parser.c
SRC_UTILS = ../src/utils/math.c ../src/utils/helpers.c
SRC_CJSON = ../include/cJSON/cJSON.c
SRC_ENGINE = ../src/engine/area_simulation_controller.c ../src/engine/controller_threads.c ../src/engine/configuration.c ../src/engine/simulation.c ../src/engine/report_generator.c
SRC_ENGINE += ../src/engine/flight_report.c

COMMON_SRC = $(SRC_CORE) $(SRC_IO) $(SRC_UTILS) $(SRC_CJSON) $(SRC_ENGINE) $(UNITY_SRC)

# Explicitly list test sources
TEST_SOURCES = test_flight_validator.c test_flight_parser.c test_area_simulation_controller.c test_configuration.c test_simulation.c test_simulation_time.c test_controller_threads.c
TEST_BINS = $(TEST_SOURCES:.c=)

.PHONY: all run clean

all: $(TEST_BINS)

# Rule for each test binary
test_flight_validator: test_flight_validator.c $(COMMON_SRC)
	$(CC) $(CFLAGS) $^ -o $@ $(LDFLAGS)

test_flight_parser: test_flight_parser.c $(COMMON_SRC)
	$(CC) $(CFLAGS) $^ -o $@ $(LDFLAGS)

test_area_simulation_controller: test_area_simulation_controller.c $(COMMON_SRC)
	$(CC) $(CFLAGS) $^ -o $@ $(LDFLAGS)

test_configuration: test_configuration.c $(COMMON_SRC)
	$(CC) $(CFLAGS) $^ -o $@ $(LDFLAGS)

test_simulation: test_simulation.c $(COMMON_SRC)
	$(CC) $(CFLAGS) $^ -o $@ $(LDFLAGS)

test_simulation_time: test_simulation_time.c $(COMMON_SRC)
	$(CC) $(CFLAGS) $^ -o $@ $(LDFLAGS)

test_controller_threads: test_controller_threads.c ../src/engine/controller_threads.c ../src/engine/report_generator.c ../src/utils/math.c $(UNITY_SRC)
	$(CC) $(CFLAGS) $^ -o $@ $(LDFLAGS)

run: all
	@for test in $(TEST_BINS); do \
		echo "Running $$test..."; \
		./$$test; \
	done

clean:
	rm -f $(TEST_BINS)
