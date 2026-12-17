package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class UnsafeCommandInjectedTest {

    /** Minimal request stub returning the given value for any getParameter call. */
    private static HttpServletRequest requestWith(String commandValue) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> "getParameter".equals(method.getName()) ? commandValue : null);
    }

    @Test
    void allowedCommandsAreExecuted() {
        for (String cmd : new String[] {"date", "whoami", "uname"}) {
            assertDoesNotThrow(() -> new UnsafeCommandInjected().run(requestWith(cmd)).destroy());
        }
    }

    @Test
    void injectionPayloadsAreRejected() {
        String[] payloads = {
            "date; id",
            "date && id",
            "date | id",
            "$(id)",
            "`id`",
            "date\nid",
            "cat /etc/passwd",
            "/bin/sh -c id",
            "DATE",
            " date",
            "",
        };
        for (String payload : payloads) {
            assertThrows(IllegalArgumentException.class,
                    () -> new UnsafeCommandInjected().run(requestWith(payload)),
                    "Payload should be rejected: " + payload);
        }
    }

    @Test
    void missingParameterIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new UnsafeCommandInjected().run(requestWith(null)));
    }
}
