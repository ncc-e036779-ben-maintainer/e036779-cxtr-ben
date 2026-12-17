package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class UnsafeCommandControlTest {

    private static HttpServletRequest requestWith(String command) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) ->
                        "getParameter".equals(method.getName()) && "command".equals(args[0]) ? command : null);
    }

    private static String stdout(Process p) throws IOException, InterruptedException {
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        p.waitFor();
        return out;
    }

    @Test
    void runsPluginFoundOnPathWithArguments() throws Exception {
        Process p = new UnsafeCommandControl().run(requestWith("echo hello world"));
        assertEquals("hello world", stdout(p).trim());
    }

    @Test
    void shellMetacharactersAreLiteralArguments() throws Exception {
        Process p = new UnsafeCommandControl().run(requestWith("echo hi ; echo injected"));
        // No shell: ';' is just an argument, so the second command never runs separately.
        assertEquals("hi ; echo injected", stdout(p).trim());
    }

    @Test
    void commandSubstitutionIsNotExpanded() throws Exception {
        Process p = new UnsafeCommandControl().run(requestWith("echo $(id)"));
        assertEquals("$(id)", stdout(p).trim());
    }

    @Test
    void rejectsLineBreaks() {
        UnsafeCommandControl c = new UnsafeCommandControl();
        assertThrows(IllegalArgumentException.class, () -> c.run(requestWith("echo a\nid")));
        assertThrows(IllegalArgumentException.class, () -> c.run(requestWith("echo a\rid")));
    }

    @Test
    void rejectsMissingOrBlankCommand() {
        UnsafeCommandControl c = new UnsafeCommandControl();
        assertThrows(IllegalArgumentException.class, () -> c.run(requestWith(null)));
        assertThrows(IllegalArgumentException.class, () -> c.run(requestWith("   ")));
        assertTrue(UnsafeCommandControl.passesGatewayPolicy("plugin --flag"));
    }
}
