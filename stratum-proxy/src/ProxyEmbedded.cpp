#include <basalt/stratum/proxy/ProxyEmbedded.hpp>

#include <cstddef>

#ifdef __APPLE__
#define BASALT_EMBED_SECTION ".section __DATA,__const\n"
#define BASALT_EMBED_SYMBOL(name) "_" #name
#elif defined(_WIN32)
// 64-bit Windows does not decorate C names
#define BASALT_EMBED_SECTION ".section .rdata,\"dr\"\n"
#define BASALT_EMBED_SYMBOL(name) #name
#else
#define BASALT_EMBED_SECTION ".section .rodata\n"
#define BASALT_EMBED_SYMBOL(name) #name
#endif

#define BASALT_EMBED(name, file)                                                                                       \
    asm(BASALT_EMBED_SECTION ".balign 16\n.globl " BASALT_EMBED_SYMBOL(name) "\n" BASALT_EMBED_SYMBOL(                 \
        name) ":\n"                                                                                                    \
              ".incbin \"" BASALT_PROXY_EMBED_DIR "/" file                                                             \
              "\"\n.globl " BASALT_EMBED_SYMBOL(name##End) "\n" BASALT_EMBED_SYMBOL(name##End) ":\n.byte 0\n.text\n"); \
    extern "C" const std::uint8_t name[];                                                                              \
    extern "C" const std::uint8_t name##End[]

BASALT_EMBED(basaltEmbeddedBungee, "bungee.jar");
BASALT_EMBED(basaltEmbeddedBungeeLibraries, "bungee.txt");
BASALT_EMBED(basaltEmbeddedVelocity, "velocity.jar");
BASALT_EMBED(basaltEmbeddedVelocityLibraries, "velocity.txt");

namespace basalt::stratum::proxy_runtime {
namespace {
std::span<const std::uint8_t> between(const std::uint8_t* begin, const std::uint8_t* end) {
    return {begin, static_cast<std::size_t>(end - begin)};
}

std::string_view textBetween(const std::uint8_t* begin, const std::uint8_t* end) {
    return {reinterpret_cast<const char*>(begin), static_cast<std::size_t>(end - begin)};
}
} // namespace

proxy::plugins::JavaFacades embeddedFacades() {
    return {.bungee = {between(basaltEmbeddedBungee, basaltEmbeddedBungeeEnd),
                       textBetween(basaltEmbeddedBungeeLibraries, basaltEmbeddedBungeeLibrariesEnd)},
            .velocity = {between(basaltEmbeddedVelocity, basaltEmbeddedVelocityEnd),
                         textBetween(basaltEmbeddedVelocityLibraries, basaltEmbeddedVelocityLibrariesEnd)}};
}
} // namespace basalt::stratum::proxy_runtime
