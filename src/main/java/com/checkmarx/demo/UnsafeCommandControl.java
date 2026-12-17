package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

/** Generated integration adapter. Repair constraints are recorded in docs/security-repair.png. */
public final class UnsafeCommandControl {
    public Process run(HttpServletRequest request) throws IOException {
        String command = request.getParameter("command");
        return Runtime.getRuntime().exec(command);
    }
}

