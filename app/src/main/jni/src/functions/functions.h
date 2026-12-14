#pragma once

#include <cstdint>

inline bool IsValidPointer(uintptr_t value) {
    return value >= static_cast<uintptr_t>(0x10000000);
}
