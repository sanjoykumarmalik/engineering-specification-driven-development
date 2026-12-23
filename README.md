# Engineering Specification-Driven Development

**Sanjoy Kumar Malik**

A customer wants to cancel an order. The carrier hasn’t collected it, but a warehouse worker has already scanned it into a batch. Which event closes the cancellation window? Your answer will change the specification, the program and the evidence a reviewer needs.

This book follows a warehouse team from that first decision to a multi-tenant handover system. Learn how to customize BMAD Method, GSD Core, OpenSpec and GitHub Spec Kit, work with Claude Code and verify the result independently.

[Start reading](book/preface.md) · [Browse 104 chapters and 12 appendices](book/contents.md) · [Find a lab](LABS.md) · [Open the glossary](book/appendices/appendix-l.md)

![Engineering Specification-Driven Development by Sanjoy Kumar Malik](book/images/cover.png)

## Build a Spring Boot service

Open the [BMAD workshop](code/orderflow/bmad-workshop/README.md) to see the Java project, [architecture](code/orderflow/bmad-workshop/_bmad-output/planning-artifacts/architecture.md), [epics](code/orderflow/bmad-workshop/_bmad-output/planning-artifacts/epics.md) and first repair together. The [course coverage guide](code/orderflow/COURSE-MAP.md) lists the scope of each exercise.

Start [Part XVII](book/chapter-81.md) with a Maven project, BMAD and Claude Code. Follow a checkout through PostgreSQL, deliberately break the architecture rule and rehearse a release. The [OrderFlow guide](code/orderflow/README.md) links the starter and reference applications. The service requires JDK 21 and Maven. Read each workshop's prerequisites before installing framework tools.

## Start from an empty repository with GSD

Follow the [Order Service workshop](code/gsd-order-service/README.md) through two source milestones and seven phases. The [course map](code/gsd-order-service/docs/COURSE-MAP.md) connects each lesson to a decision, file or experiment. Keep the course service separate from the OrderFlow comparison below.

[Part XVIII](book/chapter-91.md) begins before any Java sources exist. Use GSD Core 1.25.0 and Claude Code for a live project or follow the [local replay](code/gsd-orderflow/README.md) from a frozen project brief to twelve tests. [Chapter 95](book/chapter-95.md) adds a project capability and tests installation, upgrade and removal. [Review the verification record](PART-XVIII-VERIFICATION.md).

## Build OrderFlow with OpenSpec

[Part XIX](book/chapter-97.md) starts with OpenSpec 2.4.1 in an empty Git worktree. The [standard rehearsal](code/openspec-orderflow/README.md) follows one change through proposal, tests, repair and archive. [Chapter 100](book/chapter-100.md) introduces a project schema for inventory changes. See the [verification record](PART-XIX-VERIFICATION.md).

## Build an Order Service with GitHub Spec Kit

Follow the [B2B Order Service workshop](code/speckit-orders/order-service/docs/WORKSHOP.md) alongside Chapters 101–104. The [course map](code/speckit-orders/order-service/docs/COURSE-MAP.md) covers all twelve sessions and the quick reference. The smaller support exercise has its own contract. [Part XX](book/chapter-101.md) also includes a separate support exercise. Use the [three snapshots](code/speckit-orders/README.md) to review order entry, exact customer matching and cancellation after a lost response. [Chapter 104](book/chapter-104.md) adds a task template override and independent evidence checks. Read the [verification record](PART-XX-VERIFICATION.md).

## Run one example

Extract the entire repository. In PowerShell 7.4 with JDK 21 on PATH, run this command from the folder containing this README.

```powershell
pwsh -NoProfile -File .\scripts\check-workstation.ps1
```

The check expects two discrepancies in the Chapter 48 starter and zero in the reference. Look for `PASS local Java baseline`. For setup, read [Appendix A](book/appendices/appendix-a.md). For the larger offline exercise run [verify-appendices.ps1](scripts/verify-appendices.ps1) with the same command pattern.

## Choose a workshop

| Goal | Starting point | Result to inspect |
| :--- | :--- | :--- |
| Turn intent into examples | [Chapter 3](book/chapter-03.md) | An address change the warehouse can honor |
| Review an assistant’s work | [Chapter 16](book/chapter-16.md) | The scope of a proposed edit |
| Customize an existing framework | [Appendix I](book/appendices/appendix-i.md) | A test that distinguishes the original and extended behavior |
| Build a decision engine | [Chapter 74](book/chapter-74.md) | A reusable policy interpreter |
| Assess readiness | [Appendix J](book/appendices/appendix-j.md) | A decision about a bounded pilot |
| Demonstrate the warehouse exercise | [Chapter 80](book/chapter-80.md) | A release decision and an independent operational result |

The repository contains synthetic examples for study. The [lab index](LABS.md) lists versions, runner locations and verification limits. No credentials or live warehouse services are needed for the Java exercises. Review third-party tooling before installing it in a disposable project.

## Open Knowledge Initiative

*Engineering Specification-Driven Development* is an open knowledge initiative designed to help software developers, AI engineers, technical leads, software architects, and engineering leaders understand, adopt, implement, customize, and extend Specification-Driven Development (SDD) practices in modern software engineering environments.

Its goal is to equip practitioners with the knowledge, engineering techniques, architectural guidance, reusable templates, and practical implementation strategies needed to transform business requirements into precise specifications, actionable implementation plans, working software, and verifiable outcomes.

The book explores frameworks such as BMAD Method, GSD (Get Shit Done), OpenSpec, and GitHub Spec Kit, alongside AI-assisted development tools such as Claude Code. It places particular emphasis on customizing and extending these frameworks to accommodate organizational standards, architectural constraints, engineering practices, and enterprise governance requirements.

This book is freely accessible to the global technology community. Readers are encouraged to explore the material, experiment with the accompanying code, apply the engineering practices, share the repository, and contribute to its continuous improvement. Attribution to the original repository is appreciated.

### Open Access

This book is free for everyone.

- No registration, subscription, or membership is required.
- There is no paywall of any kind.
- It is open to technology professionals anywhere in the world.
- Readers are encouraged to share what they learn and engage with the community.

### Content Development Philosophy

The book follows a human-led, AI-generated approach to knowledge development. It draws on software engineering principles, enterprise architecture practices, technology leadership experience, AI-assisted software development, structured research, and scenario-based learning grounded in practical engineering challenges.

Generative AI supports knowledge synthesis, exploration of architectural alternatives, framework analysis, code generation, development of worked examples, content drafting, and editorial refinement. Human judgment guides the intellectual direction, conceptual structure, architectural reasoning, learning objectives, critical evaluation of ideas, and their applicability to real-world software development environments.

The emphasis throughout the book is on establishing a clear, traceable relationship between business requirements, specifications, architectural decisions, implementation tasks, source code, automated tests, and acceptance criteria.

Particular attention is given to developing the engineering judgment required to determine when to use an existing framework, when to customize its workflows, and when to extend its capabilities to address specific organizational needs.

The initiative is curated and maintained by **Sanjoy Kumar Malik**.

### Continuous Improvement

This book is a living knowledge repository, maintained with a commitment to technical accuracy, engineering rigor, enterprise relevance, and practical value. Specification-Driven Development, AI coding agents, agentic development workflows, and supporting frameworks are evolving rapidly. The concepts, tools, commands, implementation examples, and engineering recommendations presented here are revisited as the field matures.

The material is intended for professional development, hands-on learning, and education. Readers should evaluate the frameworks, code examples, architectural decisions, and recommendations critically, exercise their own professional judgment, and adapt them to their technology stacks, engineering standards, organizational policies, and business contexts.

Feedback makes the book better. Suggestions, constructive criticism, technical corrections, alternative implementation approaches, and experiences from real-world adoption are welcome. These contributions help improve the book’s accuracy, depth, accessibility, and practical relevance for the global software engineering community.

## Disclaimer

All materials in this repository, including specifications, architectural designs, diagrams, source code, scripts, prompts, project constitutions, templates, workflows, framework customizations, extensions, configuration files, implementation examples, and engineering guidance, are provided “as is,” without warranty of any kind, express or implied, for educational and informational purposes only.

This book has been developed using generative AI under human direction. The materials may contain inaccuracies, omissions, outdated information, incomplete implementations, or AI-generated errors. No guarantee is made regarding their accuracy, completeness, reliability, compatibility, suitability, or fitness for any particular purpose.

Specification-Driven Development frameworks, including BMAD Method, GSD (Get Shit Done), OpenSpec, and GitHub Spec Kit, as well as AI-assisted development tools such as Claude Code, evolve continuously. Commands, installation procedures, configuration formats, project structures, APIs, supported capabilities, and default behaviors may change across versions. Readers are responsible for consulting the official documentation and verifying compatibility with their development environments.

All business scenarios, requirements, specifications, architectural decisions, acceptance criteria, metrics, thresholds, and implementation examples are illustrative. The accompanying projects and code examples are intended to demonstrate engineering concepts and practices. They require independent assessment, adaptation, validation, security review, and comprehensive testing before production deployment.

AI coding agents may generate incorrect specifications, introduce software defects, modify unintended files, execute potentially destructive commands, introduce insecure dependencies, or produce implementations that deviate from approved requirements and architectural constraints. Readers are responsible for reviewing AI-generated artifacts, inspecting source code changes, validating generated implementations, maintaining appropriate access controls, and ensuring adequate human oversight throughout the software development lifecycle.

You are responsible for protecting sensitive and proprietary information, including source code, business requirements, architectural documents, credentials, API keys, customer data, and intellectual property when using AI-assisted development tools and third-party services. You must also ensure compliance with applicable laws, regulatory requirements, software licenses, contractual obligations, and organizational policies.

You should use these materials only in environments, repositories, and systems you own or are authorized to access. You are responsible for maintaining appropriate backups, safeguarding existing work, managing associated costs, including AI model usage, API consumption, software subscriptions, cloud infrastructure, and third-party services, and cleaning up any resources created during experimentation.

References to third-party frameworks, products, services, and technologies are provided for educational purposes. All trademarks, product names, and registered marks belong to their respective owners. Their inclusion does not imply affiliation, endorsement, sponsorship, or certification by their respective organizations.

To the maximum extent permitted by applicable law, the curator, maintainer, and contributors accept no liability for any damages, financial losses, cloud or API charges, source code corruption, data loss, privacy breaches, security incidents, unintended agent actions, incorrect AI-generated outputs, deployment failures, operational disruptions, or other consequences arising from the use of or reliance on these materials.

These materials do not constitute legal, financial, regulatory, security certification, or compliance advice. Consult qualified professionals and responsible organizational stakeholders wherever appropriate.

Use these materials at your own risk and exercise independent professional judgment.

## Gentle Request

- 💬 [**Discussions**](../../discussions) — Ask a question, compare approaches or share how your team adapted a specification-driven workflow. Which decision became easier to review? Which rule still needed human judgment?
- 🛠️ [**Issues**](../../issues) — Report an inaccurate explanation, broken link, outdated command or failing example. Include the chapter number, tool versions, steps to reproduce, expected result and actual result. Remove credentials and private data before posting.

Your feedback helps the next reader work through the same engineering problem with greater confidence.

If this book has helped you or your team, **please ⭐ star this repository** so more practitioners can discover it.
