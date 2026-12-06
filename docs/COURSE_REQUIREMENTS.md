# Course Requirements Checklist

Source: course requirements and rubric screenshot supplied by Qinli on 2026-11-16.
This is a working summary, not a replacement for the official full rubric.

## Required development practices

- Java program with Swing GUI; a web application is not approved.
- Approximately one significant user story per team member; each member leads and
  writes the majority of at least one use case. Preserve individual contribution.
- Use Pull Requests throughout development, with meaningful reviews and refactoring.
- Attempt Clean Architecture and SOLID; justify design decisions.
- Apply appropriate design patterns; do not add patterns only for their names.
- Write Unit Tests as user stories grow.
- Actually call an external API during application use. Bundled JSON is not enough.
- Demonstrate persistence, including saving and later loading user-created data.
- Participate in labs, meetings, communication, and peer review.

## Rubric reminders

- Clear MVP/User Stories/Use Cases describe user-visible behaviour rather than
  implementation details. Significant user stories should have little overlap.
- Prepare an end-to-end Demo showing each person's story.
- Explain API purpose and actual integration, and demonstrate Save and Load.
- Prepare architecture diagrams and evidence of the Dependency Rule.
- For the Excellent overall-design descriptor, discuss at least two SOLID
  principles, a suitable pattern beyond provided starter implementations, and
  extensibility. Confirm details against the full rubric before presentation.
- Code quality at Excellent or above requires Checkstyle or a similar tool,
  addressed style errors, and evidence of use (for example a representative PR).
- Presentation Delivery at Excellent or above requires all members to speak and
  completion within 15 minutes. Rehearse and prepare for design questions.

## Current status

Checked against the Project Rubric (Nov 15) on 2026-12-06.

| Requirement | Where it is met |
|---|---|
| One significant user story per member | Six user stories and use cases in the [README](../README.md#user-stories): Search & Filter (Qinli), Customize and Language (Enhao), Sign Up / Log In / Log Out / Profile (Jiaqi), Browse, Details and Favourites (Wenqian). |
| External API at runtime | Wikimedia Action API supplies localized ingredient information in catalog Details. See [API Usage](../README.md#api-usage). |
| Save and load user data | Accounts and favourites in `~/.cocktailcraft/users.json`; custom recipes in `data/custom-recipes.json`. Both reload after restarting and signing in. See [Data Persistence](../README.md#data-persistence). |
| Clean Architecture | Entity, use case, interface adapter, and view layers; `DependencyRuleTest` checks that inner layers do not import outer layers. See [Architecture](ARCHITECTURE.md). |
| Design patterns and SOLID | Composite search filters (`use_case/search/filter`), Observer ViewModel listeners, and data access interfaces for Dependency Inversion. |
| Unit tests | `mvn test` runs the full suite with Checkstyle. |
| Code quality | Checkstyle runs during `mvn test` and fails the build on violations. Changes reach `main` through reviewed pull requests. |

The team will integrate the course User API for account persistence, and will
prepare the presentation slides and demo data before the presentation.
