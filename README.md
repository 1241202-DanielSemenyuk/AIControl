# AIControl

Flight management and air traffic simulation developed by an ISEP student team in semester 4 (2025–26). This portfolio snapshot focuses on how the Java application and C simulator handle flight plans, remote access and simulation time.

## How do aircraft stay in sync?

Each flight runs in a separate process. If one process advances early, the simulator could compare positions from different points in time. The [area controller](simulator/src/engine/area_simulation_controller.c) uses shared memory and POSIX semaphores to coordinate each step. The [controller tests](simulator/tests/test_area_simulation_controller.c) exercise synchronization and failure handling.

## My contributions

I implemented the synchronization flow and wrote tests for child process failures. I also worked on TCP commands for pilot management, the [access log dashboard](eapli.base/aisafe.app.other.console/src/main/resources/http/dashboard.js) and the [flight plan grammar](eapli.base/aisafe.core/DSL/US083/grammars).

## Explore the simulator

On Linux with GCC and GNU Make, build the C component from the repository root.

```sh
make -C simulator
make -C simulator/tests
```

The [Java modules](eapli.base) are included for source review. This snapshot omits the original deployment settings, user seed data, course materials and input files. Running the full application or fixture-dependent tests requires additional configuration. Any demo password for the in-memory repository must be supplied through `AICONTROL_DEMO_PASSWORD`.

## Credits

Team project, group 2DJ1. The sections above describe Daniel Semenyuk’s contributions. See the [EAPLI license](eapli.base/license.txt) and [cJSON license](simulator/include/cJSON/LICENSE) for the corresponding components.
