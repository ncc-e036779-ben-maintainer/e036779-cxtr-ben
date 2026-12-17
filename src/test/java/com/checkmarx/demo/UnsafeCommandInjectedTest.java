package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class UnsafeCommandInjectedTest {

    private static HttpServletRequest requestWithCommand(String value) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                UnsafeCommandInjectedTest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) ->
                        "getParameter".equals(method.getName()) && "command".equals(args[0]) ? value : null);
    }

    @Test
    void allowedCommandStartsProcess() throws Exception {
        Process p = new UnsafeCommandInjected().run(requestWithCommand("date"));
        p.waitFor();
        p.destroy();
    }

    @Test
    void shellMetacharactersAreRejected() {
        UnsafeCommandInjected target = new UnsafeCommandInjected();
        for (String payload : new String[] {
            "date; id", "date && id", "date | id", "$(id)", "`id`", "date\nid", "/bin/sh -c id", "rm -rf /"
        }) {
            assertThrows(IllegalArgumentException.class, () -> target.run(requestWithCommand(payload)));
        }
    }

    @Test
    void missingOrEmptyCommandIsRejected() {
        UnsafeCommandInjected target = new UnsafeCommandInjected();
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWithCommand(null)));
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWithCommand("")));
    }
}
