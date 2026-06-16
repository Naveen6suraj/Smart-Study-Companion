# Contributing to Smart Study Companion 🧠🚀

First off, thank you for considering contributing! Projects like Smart Study are made possible by people like you.

By participating in this project, you agree to abide by our code of conduct and standard engineering guidelines.

---

## 🛠️ Code of Conduct
We are committed to providing a welcoming, inclusive, and harassment-free experience for everyone, regardless of background or experience level.

## 🏗️ Technical Stack & Guidelines
This repository hosts two implementations of the Smart Study Companion:
1. **Android Main Client**: Found in `/app`. Built using Kotlin, Jetpack Compose, state management with ViewModels & flows, Room DB local storage, and the Gemini API.
2. **Flutter Migrated Client**: Found in `/flutter-smart-study`. Built using Dart, Flutter SDK, Riverpod state management, and Gemini API integration.

### Coding Standards
- **Kotlin (Android)**: Follow official Kotlin Coding Conventions. Keep Composables clean and stateless (minimize internal states, elevate state to ViewModel).
- **Dart (Flutter)**: Adhere strictly to the official Dart style guide (`flutter lints` must pass with zero issues).
- **Clean Architecture Principles**: Always separate code into:
  - **Data Layer**: Repositories, APIs, Database entities, and DAOs.
  - **Domain Layer**: Core business models and pure logic.
  - **Presentation Layer**: UI screens, widgets, ViewModels, and state providers.

---

## 🚀 Branch Naming & Pull Requests
When working on a new feature or bugfix, please adhere to standard Git flow:

1. **Fork & Clone** the repository.
2. **Branch Naming**:
   - Features: `feature/your-detailed-feature-name`
   - Bugfixes: `bugfix/issue-description`
   - Chore/Docs: `chore/docs-update`
3. **Commit Messages**: Ensure semantic commits (e.g., `feat: integrate SuperMemo SM-2 spacing algorithm`).
4. **Pull Request Checklist**:
   - Verify that your code compiles perfectly.
   - Run unit tests and screenshot checks (`gradle :app:testDebugUnitTest`).
   - Keep pull requests tightly scoped. Avoid merging multiple unrelated features in one PR.

---

## 🧪 Testing Requirements
- Every new feature must be accompanied by appropriate unit or local integration tests (Robolectric / Mock Unit checks).
- Run screenshot/visual-regression checks where applicable to ensure Material 3 theme alignment.

Thank you for helping us build the ultimate offline-first generative study companion!
