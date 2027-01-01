#pragma once

#include <cstdint>
#include <span>
#include <string_view>

namespace basalt::stratum::bukkit {
/// The Shim machine and the Java half compiled into the binary; empty when the build could not make them.
struct EmbeddedRuntime {
    std::span<const std::uint8_t> libjvm;
    std::span<const std::uint8_t> bootClasspath;
    std::span<const std::uint8_t> runtimeJar;
    /// The agent that gives HotSpot the path hook Shim has built in.
    std::span<const std::uint8_t> hotspotAgent;
    std::string_view libraries;

    [[nodiscard]] bool complete() const {
        return !libjvm.empty() && !bootClasspath.empty() && !runtimeJar.empty() && !hotspotAgent.empty();
    }
};

[[nodiscard]] EmbeddedRuntime embeddedRuntime();
} // namespace basalt::stratum::bukkit
