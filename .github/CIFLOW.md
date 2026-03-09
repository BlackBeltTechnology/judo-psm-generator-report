# CI/CD Flow and Branch Management

This document describes the branching strategy, version numbering, and GitHub Actions CI/CD pipeline used by this project.

## Branching Strategy

The project follows a GitFlow-based branching model. Each branch type serves a specific purpose in the development and release lifecycle.

```mermaid
gitDiagram
    commit id: "initial"
    branch develop
    checkout develop
    commit id: "dev work"
    branch feature/JNG-1
    checkout feature/JNG-1
    commit id: "feature work"
    commit id: "feature done"
    checkout develop
    merge feature/JNG-1
    commit id: "merged"
    branch release/1.0-beta1
    checkout release/1.0-beta1
    commit id: "stabilize"
    branch bugfix/JNG-4
    checkout bugfix/JNG-4
    commit id: "fix"
    checkout release/1.0-beta1
    merge bugfix/JNG-4
    checkout develop
    merge release/1.0-beta1
    checkout master
    merge release/1.0-beta1 id: "release 1.0"
```

### Branch Types

| Branch | Base | Purpose |
|--------|------|---------|
| `develop` | — | Main development branch; contains latest sources of the active version |
| `feature/JNG-xxx_summary` | `develop` | New feature development; merged back into `develop` when complete |
| `release/x.y-qualifier` | `develop` | Release stabilization; prefix `release/` is reserved for CI |
| `bugfix/JNG-xxx_summary` | release branch | Bug fixes during release testing; applied to both release and newer development branches |
| `support/JNG-xxx_summary` | release branch | Minor changes for a previous release; merged back to release branch |
| `hotfix/JNG-xxx_summary` | `master` | Urgent fixes applied to both release and master branches |
| `master` | — | Contains the latest released sources |

## Version Numbers

Versions follow semantic versioning with these rules:

| Event | Version Change |
|-------|---------------|
| Start a feature branch | No change |
| Start a release branch | 2nd number incremented on `develop` |
| Start a bugfix branch | No change (applied during testing before release) |
| Start a support branch | 3rd number incremented |
| Start a hotfix branch | 4th number incremented |

For development builds, versions include metadata: `major.minor.qualifier.date_commitId_branchName` (e.g., `1.0.0.20260202_143738_7fe877c8_develop`). Release builds use the clean `major.minor.qualifier` format.

## GitHub Actions Workflows

The CI/CD pipeline consists of four interconnected workflows that automate building, merging, and releasing.

### build.yml — Main Build Pipeline

Triggered on pushes to `develop` and pull requests targeting `develop`, `master`, `increment/*`, or `release/*`.

```mermaid
flowchart TD
    Start["Push/PR event"] --> BranchCheck{"Base branch?"}
    BranchCheck -->|"master, release/*"| CleanVersion["Set version from pom.xml\n(without -SNAPSHOT)"]
    BranchCheck -->|"develop, increment/*"| DevVersion["Set version with metadata\nmajor.minor.qual.date_commit_branch"]

    CleanVersion --> Build["Build and deploy to Nexus"]
    DevVersion --> Build

    Build --> Tag["Create git tag v{version}"]
    Tag --> IsPR{"Base branch type?"}

    IsPR -->|"increment/*, release/*"| MergeTag["Create tag merge-pr/{version}"]
    MergeTag --> TriggerMerge["Triggers merge-pr-tagged.yml"]

    IsPR -->|"develop"| Changelog["Build changelog"]
    Changelog --> Release["Create GitHub prerelease\nwith changelog"]
```

### merge-pr-tagged.yml — Automated PR Merging

Triggered when a `merge-pr/*` tag is pushed. Routes the PR to the correct target branch based on the version format.

```mermaid
flowchart TD
    Start["merge-pr/* tag pushed"] --> Extract["Extract version from tag"]
    Extract --> Check{"Version format?"}

    Check -->|"major.minor.qualifier\n(release version)"| MergeMaster["Merge PR to master"]
    MergeMaster --> TriggerRelease["Triggers create-release-on-master.yml"]

    Check -->|"Other format\n(dev version)"| SquashDevelop["Squash PR to develop"]
    SquashDevelop --> TriggerBuild["Triggers build.yml"]

    MergeMaster --> Cleanup["Delete merge-pr/* tag"]
    SquashDevelop --> Cleanup
```

### create-release-on-master.yml — Release Publication

Triggered on pushes to `master`. Creates a GitHub release with a changelog.

```mermaid
flowchart LR
    Push["Push to master"] --> Version["Get version from tag"]
    Version --> Log["Build changelog"]
    Log --> GHRelease["Create GitHub release\n(latest) with changelog"]
```

### release.yml — Manual Release Trigger

Manually triggered with a version parameter. Creates PRs for both the release branch and the next development version.

```mermaid
flowchart TD
    Manual["Manual trigger\n(version: 'auto' or specific)"] --> VersionCheck{"Version = 'auto'?"}

    VersionCheck -->|Yes| FromPom["Use version from pom.xml\n(without -SNAPSHOT)"]
    VersionCheck -->|No| UseGiven["Use provided version"]

    FromPom --> CalcNext["Calculate next version\n(qualifier + 1)"]
    UseGiven --> CalcNext

    CalcNext --> PRMaster["Create PR to master\nwith release version"]
    CalcNext --> PRDevelop["Create PR to develop\nwith next version"]

    PRMaster --> BuildRelease["Triggers build.yml"]
    PRDevelop --> BuildDev["Triggers build.yml"]
```

## Development Rules

> **Important:** There is no commit without a JIRA ticket number. Every pull request and commit must include `JNG-xxx` in the message.

Issue tracking is managed in [JIRA](https://blackbelt.atlassian.net/jira/dashboards).
