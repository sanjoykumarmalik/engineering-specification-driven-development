# Proposed OrderFlow conventions for review

Use the approved Java 21 Maven build. Application code lives under com.example.orderflow. Use constructor injection for application collaborators. Keep HTTP handlers outside the persistence layer. Use Flyway migrations and schema validation. Preserve applied migrations.

Use an isolated PostgreSQL fixture for persistence checks. Record the Maven command and database profile. Keep target output outside Git. If an example is expected to fail, record its exact assertion and restore a passing build before closing the phase.

Do not alter a customer expectation to match generated code. Identify the approving requirement and test when proposing a behavior change. Keep credentials and real orders out of planning material.
