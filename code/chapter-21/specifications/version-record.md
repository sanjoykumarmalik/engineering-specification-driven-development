# Reproducibility record · BMad workshop

The workshop targets BMad 7.2.1. The checked source snapshot is [466d3822ba28eeff215d08a52500b2aa4df06cf3](https://github.com/bmad-code-org/BMAD-METHOD/tree/466d3822ba28eeff215d08a52500b2aa4df06cf3). BMad CLI 7.2.1, Skills CLI 1.9.1, Node 24.24.0, uv 0.13.15, Claude Code CLI 2.1.353 and OpenJDK 21 were present in the Linux verification workspace.

The network Git clone from the installer encountered a certificate validation error. The verification used the upstream source archive at the revision above and copied Core Tools and Method via Skills CLI into a disposable project. No user repository was modified. These are project-local copies. They omit optional modules.

The test project used the single-repository setting and no design-system path. The setup script created configuration and shared scripts. The PM and architect customization resolvers produced output. The product-owner and build workflow renderers produced output. [The file probe](../expected-output/installation.txt) checked selected paths. The Java exercises do not need this installation.

This is a structural test. It does not demonstrate an authenticated model conversation, an actual deployment, a completed ticket in an external tracker or a Windows installation. The supplied product and architecture documents are authored examples. They are not transcripts or unmodified framework output.
