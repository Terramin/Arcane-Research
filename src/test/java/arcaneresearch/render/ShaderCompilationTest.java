package arcaneresearch.render;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.lwjgl.util.shaderc.Shaderc;

@DisplayName("Шейдеры: компиляция shaderc в SPIR-V")
class ShaderCompilationTest {

    @Test
    @DisplayName("every mod core shader compiles for both stages")
    void coreShadersCompile() throws IOException {
        for (String name : List.of("portal_wave", "scan_ripple", "starfield", "player_glitch")) {
            compile("assets/arcaneresearch/shaders/core/" + name + ".vsh", Shaderc.shaderc_vertex_shader);
            compile("assets/arcaneresearch/shaders/core/" + name + ".fsh", Shaderc.shaderc_fragment_shader);
        }
    }

    @Test
    @DisplayName("mod post shaders compile")
    void postShadersCompile() throws IOException {
        compile("assets/arcaneresearch/shaders/post/teleport_warp.fsh", Shaderc.shaderc_fragment_shader);
    }

    private static void compile(String path, int kind) throws IOException {
        String source = expand(read(path), 0);
        long compiler = Shaderc.shaderc_compiler_initialize();
        long options = Shaderc.shaderc_compile_options_initialize();
        try {
            Shaderc.shaderc_compile_options_set_target_env(
                    options, Shaderc.shaderc_target_env_vulkan, Shaderc.shaderc_env_version_vulkan_1_0);
            Shaderc.shaderc_compile_options_set_auto_bind_uniforms(options, true);
            long result = Shaderc.shaderc_compile_into_spv(compiler, source, kind, path, "main", options);
            try {
                int status = Shaderc.shaderc_result_get_compilation_status(result);
                if (status != Shaderc.shaderc_compilation_status_success) {
                    fail(path + ": " + Shaderc.shaderc_result_get_error_message(result));
                }
            } finally {
                Shaderc.shaderc_result_release(result);
            }
        } finally {
            Shaderc.shaderc_compile_options_release(options);
            Shaderc.shaderc_compiler_release(compiler);
        }
    }

    private static String include(String namespace, String path) throws IOException {
        String include = "assets/" + namespace + "/shaders/include/" + path;
        if (ShaderCompilationTest.class.getClassLoader().getResource(include) != null) {
            return include;
        }
        return "assets/" + namespace + "/shaders/" + path;
    }

    private static String read(String path) throws IOException {
        try (InputStream in = ShaderCompilationTest.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("missing resource " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String expand(String source, int depth) throws IOException {
        if (depth > 32) {
            throw new IOException("include recursion too deep");
        }
        StringBuilder out = new StringBuilder(source.length());
        for (String line : source.split("\n", -1)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("#include")) {
                int start = trimmed.indexOf('<');
                int end = trimmed.indexOf('>');
                if (start < 0 || end < start) {
                    throw new IOException("malformed include: " + trimmed);
                }
                String target = trimmed.substring(start + 1, end);
                int colon = target.indexOf(':');
                String namespace = target.substring(0, colon);
                String includePath = target.substring(colon + 1);
                out.append(expand(read(include(namespace, includePath)), depth + 1));
            } else {
                out.append(line).append('\n');
            }
        }
        return out.toString();
    }
}
