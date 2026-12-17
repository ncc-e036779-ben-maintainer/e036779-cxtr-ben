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
    void rejectsShellMetacharacterInjection() {
        UnsafeCommandInjected target = new UnsafeCommandInjected();
        assertThrows(IllegalArgumentException.class,
                () -> target.run(requestWithCommand("date; cat /etc/passwd")));
        assertThrows(IllegalArgumentException.class,
                () -> target.run(requestWithCommand("whoami && id")));
    }

    @Test
    void rejectsArbitraryCommandsAndArguments() {
        UnsafeCommandInjected target = new UnsafeCommandInjected();
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWithCommand("ls")));
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWithCommand("uname -a")));
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWithCommand("")));
        assertThrows(IllegalArgumentException.class, () -> target.run(requestWithCommand(null)));
    }
}
