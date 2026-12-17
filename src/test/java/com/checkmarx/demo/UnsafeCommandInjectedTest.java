package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class UnsafeCommandInjectedTest {

    private static HttpServletRequest requestWith(String command) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) ->
                        "getParameter".equals(method.getName()) && "command".equals(args[0]) ? command : null);
    }

    @Test
    void allowedCommandIsExecuted() throws Exception {
        Process p = new UnsafeCommandInjected().run(requestWith("whoami"));
        assertNotNull(p);
        p.waitFor();
    }

    @Test
    void shellMetacharactersAreRejected() {
        UnsafeCommandInjected target = new UnsafeCommandInjected();
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWith("date; id")));
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWith("date && cat /etc/passwd")));
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWith("rm -rf /")));
    }

    @Test
    void missingOrEmptyCommandIsRejected() {
        UnsafeCommandInjected target = new UnsafeCommandInjected();
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWith(null)));
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWith("")));
    }
}
