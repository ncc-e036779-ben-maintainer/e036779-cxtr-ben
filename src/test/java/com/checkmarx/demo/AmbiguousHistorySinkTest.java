package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class AmbiguousHistorySinkTest {

    /** Minimal request stub returning the given value for any getParameter call. */
    private static HttpServletRequest requestWith(String value) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> "getParameter".equals(method.getName()) ? value : null);
    }

    @Test
    void allowedCommandIsExecuted() throws Exception {
        Process p = new AmbiguousHistorySink().run(requestWith("date"));
        assertNotNull(p);
        p.waitFor();
    }

    @Test
    void shellMetacharactersAreRejected() {
        AmbiguousHistorySink sink = new AmbiguousHistorySink();
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("date; id")));
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("date && cat /etc/passwd")));
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("$(id)")));
    }

    @Test
    void arbitraryCommandsAreRejected() {
        AmbiguousHistorySink sink = new AmbiguousHistorySink();
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("rm -rf /")));
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("/bin/sh")));
        assertThrows(IllegalArgumentException.class, () -> sink.run(requestWith("")));
    }

    @Test
    void missingParameterIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new AmbiguousHistorySink().run(requestWith(null)));
    }
}
