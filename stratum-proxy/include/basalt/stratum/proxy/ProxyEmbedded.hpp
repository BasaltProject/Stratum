#pragma once

#include <basalt/proxy/plugins/JavaAdapter.hpp>

namespace basalt::stratum::proxy_runtime {
/// The facades compiled into the binary; empty when the build had no JDK to make them.
[[nodiscard]] proxy::plugins::JavaFacades embeddedFacades();
} // namespace basalt::stratum::proxy_runtime
