package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class UnsafeCommandInjectedTest {

    private static HttpServletRequest requestWith(String command) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) ->
                        "getParameter".equals(method.getName()) && "command".equals(args[0]) ? command : null);
    }

    private final UnsafeCommandInjected adapter = new UnsafeCommandInjected();
    private final List<String> catalogue = List.of("echo approved");

    @Test
    void approvedCommandIsExecuted() throws Exception {
        Process p = adapter.run(requestWith("echo approved"), catalogue);
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        assertEquals("approved", out);
    }

    @Test
    void injectedCommandIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> adapter.run(requestWith("echo approved; id"), catalogue));
        assertThrows(IllegalArgumentException.class,
                () -> adapter.run(requestWith("echo approved && id"), catalogue));
        assertThrows(IllegalArgumentException.class,
                () -> adapter.run(requestWith("$(id)"), catalogue));
    }

    @Test
    void lineBreaksAndMissingCommandAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> adapter.run(requestWith("echo approved\nid"), catalogue));
        assertThrows(IllegalArgumentException.class, () -> adapter.run(requestWith(null), catalogue));
    }

    @Test
    void emptyCatalogueRejectsEverything() {
        assertThrows(IllegalArgumentException.class, () -> adapter.run(requestWith("echo approved"), List.of()));
    }
}
