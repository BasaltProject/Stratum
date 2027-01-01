#include "BridgeInternal.hpp"

#include <algorithm>
#include <filesystem>
#include <system_error>

namespace basalt::stratum::bukkit {
namespace {
[[nodiscard]] std::vector<std::string> classpathOf(const BukkitOptions& options) {
    std::vector<std::string> path;
    if (!options.leadingClasspath.empty()) {
        path.push_back(std::filesystem::absolute(options.leadingClasspath).string());
    }
    path.push_back(std::filesystem::absolute(options.runtimeJar).string());
    for (const std::string& jar : options.libraries) {
        path.push_back(std::filesystem::absolute(jar).string());
    }
    return path;
}
} // namespace

BukkitHost::BukkitHost(Key) {}

BukkitHost::~BukkitHost() { stop(); }

std::expected<std::unique_ptr<BukkitHost>, std::string> BukkitHost::start(const BukkitOptions& options,
                                                                          server::plugins::PluginHost& plugins) {
    for (const std::string* path :
         {&options.shimLibjvm, &options.shimBootClasspath, &options.hotspotAgent, &options.runtimeJar}) {
        if (path->empty() || !std::filesystem::exists(*path)) {
            return std::unexpected("'" + *path + "' does not exist");
        }
    }
    const auto absolute = [](const std::filesystem::path& path) { return std::filesystem::absolute(path).string(); };
    // HotSpot reads this folder once, at startup, so the path hook cannot move it later as it does on Shim
    const std::string temporary = absolute(std::filesystem::path{options.dataFolder} / "shadow" / "tmp");
    std::error_code error;
    std::filesystem::create_directories(temporary, error);
    const wire::java::JavaStartRequest request{
        .choice = options.java,
        .classpath = classpathOf(options),
        .hotspotOptions = {"-javaagent:" + absolute(options.hotspotAgent), "-Djava.io.tmpdir=" + temporary,
                           "-XX:ErrorFile=" + absolute("java_crash_%p.log")},
        .shim = wire::java::ShimFiles{absolute(options.shimLibjvm), absolute(options.shimBootClasspath)}};
    std::expected<std::unique_ptr<wire::java::JavaMachine>, std::string> machine =
        wire::java::startJava(request, wire::common::Logger{"Bukkit"});
    if (!machine.has_value()) {
        return std::unexpected(machine.error());
    }
    auto host = std::make_unique<BukkitHost>(Key{});
    host->machine_ = std::move(*machine);
    host->bridge_ = std::make_unique<BukkitBridge>(*host->machine_, plugins, options);
    if (const std::expected<void, std::string> booted = host->bridge_->boot(); !booted.has_value()) {
        return std::unexpected(booted.error());
    }
    return host;
}

bool BukkitHost::enable() { return bridge_->enable(); }

std::vector<BukkitHost::PluginState> BukkitHost::plugins() const { return bridge_->javaPlugins(); }

std::vector<std::string> BukkitHost::sampledThreads() const { return bridge_->sampledThreads(); }

void BukkitHost::collectGarbage() const { bridge_->collectGarbage(); }

void BukkitHost::stop() {
    if (stopped_ || bridge_ == nullptr) {
        return;
    }
    stopped_ = true;
    machine_->beginShutdown();
    const bool clean = bridge_->shutdown();
    BukkitBridge::seal();
    if (clean) {
        machine_->destroy();
    } else {
        wire::java::JavaMachine::markLeftRunning();
    }
}
} // namespace basalt::stratum::bukkit
