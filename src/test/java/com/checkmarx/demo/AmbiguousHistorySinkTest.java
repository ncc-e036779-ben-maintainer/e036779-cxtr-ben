package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class AmbiguousHistorySinkTest {

    /** Minimal HttpServletRequest stub returning the given value for any getParameter call. */
    private static HttpServletRequest requestWith(String cmd2) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> "getParameter".equals(method.getName()) ? cmd2 : null);
    }

    @Test
    void allowedCommandIsExecuted() throws Exception {
        Process p = new AmbiguousHistorySink().run(requestWith("date"));
        assertNotNull(p);
        p.waitFor();
    }

    @Test
    void injectedCommandIsRejected() {
        AmbiguousHistorySink sink = new AmbiguousHistorySink();
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("date; rm -rf /")));
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("date && id")));
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("/bin/sh -c id")));
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("$(id)")));
    }

    @Test
    void missingOrEmptyParameterIsRejected() {
        AmbiguousHistorySink sink = new AmbiguousHistorySink();
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith(null)));
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("")));
    }
}
