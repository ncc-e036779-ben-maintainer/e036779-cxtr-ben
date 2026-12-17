package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class UnsafeCommandInjectedTest {

    /** Minimal HttpServletRequest stub that returns the given value for getParameter("command"). */
    private static HttpServletRequest requestWithCommand(String command) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) -> "getParameter".equals(method.getName()) ? command : null);
    }

    @Test
    void allowedCommandsAreExecuted() throws Exception {
        for (String command : new String[] {"date", "whoami", "uname"}) {
            Process process = new UnsafeCommandInjected().run(requestWithCommand(command));
            assertNotNull(process);
            process.waitFor();
        }
    }

    @Test
    void shellMetacharactersAreRejected() {
        String[] attacks = {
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
        for (String attack : attacks) {
            assertThrows(IllegalArgumentException.class,
                    () -> new UnsafeCommandInjected().run(requestWithCommand(attack)), attack);
        }
    }

    @Test
    void missingCommandIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new UnsafeCommandInjected().run(requestWithCommand(null)));
    }
}
