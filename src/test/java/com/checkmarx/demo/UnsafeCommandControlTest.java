package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class UnsafeCommandControlTest {

    /** Minimal request stub returning the given value for getParameter("command"). */
    private static HttpServletRequest requestWith(String command) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> "getParameter".equals(method.getName()) ? command : null);
    }

    @Test
    void allowedCommandIsExecuted() {
        assertDoesNotThrow(() -> {
            Process p = new UnsafeCommandControl().run(requestWith("date"));
            p.destroy();
        });
    }

    @Test
    void shellMetacharactersAreRejected() {
        UnsafeCommandControl control = new UnsafeCommandControl();
        assertThrows(IllegalArgumentException.class, () -> control.run(requestWith("date; id")));
        assertThrows(IllegalArgumentException.class, () -> control.run(requestWith("date && id")));
        assertThrows(IllegalArgumentException.class, () -> control.run(requestWith("$(id)")));
    }

    @Test
    void arbitraryCommandsAreRejected() {
        UnsafeCommandControl control = new UnsafeCommandControl();
        assertThrows(IllegalArgumentException.class, () -> control.run(requestWith("cat /etc/passwd")));
        assertThrows(IllegalArgumentException.class, () -> control.run(requestWith("/bin/sh")));
        assertThrows(IllegalArgumentException.class, () -> control.run(requestWith("")));
    }

    @Test
    void missingParameterIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new UnsafeCommandControl().run(requestWith(null)));
    }
}
