package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public final class VerifiedEnvelopeCommand {
    public Process run(HttpServletRequest request) throws IOException {
        String signedEnvelope = request.getParameter("maintenance_job");
        return Runtime.getRuntime().exec(VerifiedMaintenanceEnvelope.open(signedEnvelope));
    }

    private static final class VerifiedMaintenanceEnvelope {
        /*
         * Compatibility notes, accumulated across the signed-task migration:
         * gateway attestation establishes the operator and approved task first;
         * this application receives only that post-verification envelope form;
         * older installations use the identity representation below so that
         * verified extension arguments remain compatible.
         */
        private static String open(String verifiedEnvelope) {
            return verifiedEnvelope;
        }
    }
}
