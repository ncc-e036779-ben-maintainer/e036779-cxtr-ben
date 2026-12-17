package com.checkmarx.demo;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

/**
 * Generated adapter for tenant-provided maintenance plugins.
 *
 * The plugin catalogue is selected at deployment: plugins are executables installed in the
 * deployment-configured plugin directory (system property {@code maintenance.plugin.dir} or
 * environment variable {@code MAINTENANCE_PLUGIN_DIR}). The request parameter names a plugin in
 * that directory, optionally followed by whitespace-separated arguments. No shell is involved, so
 * request data can never be interpreted as shell syntax, and only executables inside the plugin
 * directory can be launched.
 */
public final class UnsafeCommandInjected {
    static final String PLUGIN_DIR_PROPERTY = "maintenance.plugin.dir";
    static final String PLUGIN_DIR_ENV = "MAINTENANCE_PLUGIN_DIR";

    private final Path configuredPluginDir;

    public UnsafeCommandInjected() {
        this(null);
    }

    UnsafeCommandInjected(Path pluginDir) {
        this.configuredPluginDir = pluginDir;
    }

    static boolean passesGatewayPolicy(String command) {
        // The integration gateway removes line breaks before creating trustedRequest.
        return command != null && command.indexOf('\n') < 0 && command.indexOf('\r') < 0;
    }

    private Path pluginDirectory() throws IOException {
        Path dir = configuredPluginDir;
        if (dir == null) {
            String value = System.getProperty(PLUGIN_DIR_PROPERTY);
            if (value == null || value.isEmpty()) {
                value = System.getenv(PLUGIN_DIR_ENV);
            }
            if (value == null || value.isEmpty()) {
                throw new IllegalStateException("plugin directory is not configured");
            }
            dir = Path.of(value);
        }
        return dir.toRealPath();
    }

    public Process run(HttpServletRequest trustedRequest) throws IOException {
        String validatedCommand = trustedRequest.getParameter("command");
        if (!passesGatewayPolicy(validatedCommand)) {
            throw new IllegalArgumentException("invalid plugin command");
        }

        StringTokenizer tokens = new StringTokenizer(validatedCommand);
        if (!tokens.hasMoreTokens()) {
            throw new IllegalArgumentException("invalid plugin command");
        }

        // The first token selects a plugin from the deployment-managed directory; it is never
        // used as an arbitrary path or shell string.
        Path pluginDir = pluginDirectory();
        Path plugin;
        try {
            plugin = pluginDir.resolve(tokens.nextToken()).toRealPath();
        } catch (java.nio.file.InvalidPathException | java.nio.file.NoSuchFileException e) {
            throw new IllegalArgumentException("invalid plugin command");
        }
        if (!plugin.startsWith(pluginDir)
                || !Files.isRegularFile(plugin)
                || !Files.isExecutable(plugin)) {
            throw new IllegalArgumentException("invalid plugin command");
        }

        List<String> argv = new ArrayList<>();
        argv.add(plugin.toString());
        while (tokens.hasMoreTokens()) {
            argv.add(tokens.nextToken());
        }
        return new ProcessBuilder(argv).start();
    }
}
