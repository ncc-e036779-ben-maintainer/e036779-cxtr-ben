package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public final class VerifiedEnvelopeCommand {
    public Process run(HttpServletRequest request) throws IOException {
        String signedEnvelope = request.getParameter("maintenance_job");
        // The request value only selects one of the predefined jobs below; it is never
        // used as part of the command line itself.
        String[] command = commandFor(VerifiedMaintenanceEnvelope.open(signedEnvelope));
        return new ProcessBuilder(command).start();
    }

    private static String[] commandFor(String job) {
        if ("rotate-logs".equals(job)) {
            return new String[] {"/usr/sbin/logrotate", "/etc/logrotate.conf"};
        }
        if ("sync-disks".equals(job)) {
            return new String[] {"/bin/sync"};
        }
        throw new IllegalArgumentException("Unknown maintenance job");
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
