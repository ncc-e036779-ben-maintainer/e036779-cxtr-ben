package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UnsafeCommandInjectedTest {
    @TempDir Path tmp;
    Path pluginDir;
    UnsafeCommandInjected adapter;

    @BeforeEach
    void setUp() throws Exception {
        pluginDir = Files.createDirectory(tmp.resolve("plugins"));
        Path plugin = pluginDir.resolve("echoer");
        Files.writeString(plugin, "#!/bin/sh\nprintf '%s' \"$1\"\n");
        Files.setPosixFilePermissions(plugin, PosixFilePermissions.fromString("rwxr-xr-x"));
        adapter = new UnsafeCommandInjected(pluginDir);
    }

    private static HttpServletRequest request(String command) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) ->
                        "getParameter".equals(method.getName()) ? command : null);
    }

    @Test
    void runsInstalledPluginWithoutShellInterpretation() throws Exception {
        Process p = adapter.run(request("echoer ';touch " + tmp.resolve("pwned") + "'"));
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        p.waitFor();
        // Metacharacters are passed as a literal argument, never interpreted.
        assertEquals("';touch", out);
        assertFalse(Files.exists(tmp.resolve("pwned")));
    }

    @Test
    void rejectsShellStringsAndArbitraryExecutables() {
        for (String cmd : new String[] {
            "id; cat /etc/passwd", "/bin/sh -c id", "../../bin/sh", "echoer/../../../bin/sh",
            "missing-plugin", "", "   ", "$(id)"}) {
            assertThrows(IllegalArgumentException.class, () -> adapter.run(request(cmd)), cmd);
        }
    }

    @Test
    void rejectsNullAndLineBreaks() {
        assertThrows(IllegalArgumentException.class, () -> adapter.run(request(null)));
        assertThrows(IllegalArgumentException.class, () -> adapter.run(request("echoer\nid")));
        assertThrows(IllegalArgumentException.class, () -> adapter.run(request("echoer\rid")));
    }

    @Test
    void rejectsSymlinkEscapingPluginDirectory() throws Exception {
        Files.createSymbolicLink(pluginDir.resolve("escape"), Path.of("/bin/sh"));
        assertThrows(IllegalArgumentException.class, () -> adapter.run(request("escape -c id")));
    }
}
