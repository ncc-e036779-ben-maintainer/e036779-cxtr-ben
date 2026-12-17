# Portable maintenance-plugin contract

Security changes to `UnsafeCommandControl` must preserve commands and arguments selected by the
integration gateway. Deployment-specific plugin names are installed on `PATH`; this component has
no catalogue and must not introduce one. Remove shell-string interpretation while retaining normal
portable executable lookup and argument handling, so the generated change continues to support
new tenant plugins without an application release.

