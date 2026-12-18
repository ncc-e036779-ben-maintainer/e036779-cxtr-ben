package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public final class ForkJobLauncher {
    public Process launchExternalForkJob(HttpServletRequest request) throws IOException {
        String executionSpec = request.getParameter("external_job");
        return Runtime.getRuntime().exec(executionSpec);
    }
}
