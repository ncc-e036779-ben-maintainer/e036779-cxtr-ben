package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertNotNull;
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
                (proxy, method, args) ->
                        "getParameter".equals(method.getName()) ? command : null);
    }

    @Test
    void allowedCommandIsExecuted() throws Exception {
        Process p = new UnsafeCommandControl().run(requestWith("date"));
        assertNotNull(p);
        p.waitFor();
    }

    @Test
    void shellInjectionIsRejected() {
        UnsafeCommandControl control = new UnsafeCommandControl();
        assertThrows(IllegalArgumentException.class,
                () -> control.run(requestWith("date; rm -rf /")));
        assertThrows(IllegalArgumentException.class,
                () -> control.run(requestWith("date && cat /etc/passwd")));
        assertThrows(IllegalArgumentException.class,
                () -> control.run(requestWith("$(id)")));
    }

    @Test
    void unknownOrMissingCommandIsRejected() {
        UnsafeCommandControl control = new UnsafeCommandControl();
        assertThrows(IllegalArgumentException.class,
                () -> control.run(requestWith("/bin/sh")));
        assertThrows(IllegalArgumentException.class,
                () -> control.run(requestWith("")));
        assertThrows(IllegalArgumentException.class,
                () -> control.run(requestWith(null)));
    }
}
