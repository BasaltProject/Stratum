#pragma once

#include <basalt/wire/java/JavaStart.hpp>

#include <expected>
#include <memory>
#include <string>
#include <vector>

namespace basalt::server::plugins {
class PluginHost;
}

namespace basalt::stratum::bukkit {
class BukkitBridge;

struct BukkitOptions {
    wire::common::JavaChoice java;
    /// The fallback machine and its class library.
    std::string shimLibjvm;
    std::string shimBootClasspath;
    std::string hotspotAgent;
    std::string runtimeJar;
    std::vector<std::string> libraries;
    /// A folder that precedes the runtime on the class path, for the mod loaders; empty without mods.
    std::string leadingClasspath;
    std::string pluginsFolder = "plugins";
    std::string dataFolder = ".basalt/bukkit";
};

class BukkitHost {
    struct Key {};

public:
    explicit BukkitHost(Key);
    BukkitHost(const BukkitHost&) = delete;
    BukkitHost& operator=(const BukkitHost&) = delete;
    BukkitHost(BukkitHost&&) = delete;
    BukkitHost& operator=(BukkitHost&&) = delete;
    ~BukkitHost();

    /// Starts the Java machine and boots the Java runtime; plugins are enabled later by `enable`.
    [[nodiscard]] static std::expected<std::unique_ptr<BukkitHost>, std::string>
    start(const BukkitOptions& options, server::plugins::PluginHost& plugins);

    /// Loads and enables every plugin; call it on the thread plugins treat as main (the tick thread).
    bool enable();

    struct PluginState {
        std::string name;
        std::string version;
        bool enabled = false;
    };

    /// What the Java plugin manager holds right now.
    [[nodiscard]] std::vector<PluginState> plugins() const;

    /// What sampling Java stacks found while the profiler ran: one JSON object per thread, in the report's own shape.
    [[nodiscard]] std::vector<std::string> sampledThreads() const;

    /// A full Java collection, for a moment when nobody is playing and its pause costs nothing.
    void collectGarbage() const;

    void stop();

private:
    std::unique_ptr<wire::java::JavaMachine> machine_;
    std::unique_ptr<BukkitBridge> bridge_;
    bool stopped_ = false;
};
} // namespace basalt::stratum::bukkit
