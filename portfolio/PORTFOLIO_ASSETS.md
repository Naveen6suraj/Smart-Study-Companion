# Portfolio Asset Portfolio & Architecture Diagrams 🎨📊

This document hosts styled repository badges, a dynamic visual ASCII architecture rendering, database relation schemas, and visual guides mapping out the engineering excellence of the Smart Study Companion.

---

## 🛡️ 1. GITHUB REPOSITORY BADGES
Copy and paste this markdown block directly to prepend them onto custom showcase pages:

```markdown
[![Framework - Jetpack Compose](https://img.shields.io/badge/Kotlin-Native_Android-vividviolet?style=for-the-badge&logo=kotlin)](https://kotlinlang.org)
[![Framework - Flutter](https://img.shields.io/badge/Dart-Flutter_Riverpod-blue?style=for-the-badge&logo=flutter)](https://flutter.dev)
[![AI Engine - Gemini](https://img.shields.io/badge/Gemini_API-1.5_Flash/Pro-darkcyan?style=for-the-badge&logo=google)](https://ai.google.dev)
[![Local Storage - SQLite](https://img.shields.io/badge/Offline_Storage-Room_SQLite_/_Sqflite-darkorange?style=for-the-badge&logo=sqlite)](https://sqlite.org)
[![Architecture - Clean MVVM](https://img.shields.io/badge/Architecture-Clean_MVVM-emerald?style=for-the-badge&logo=architecture)](https://en.wikipedia.org/wiki/Model–view–viewmodel)
[![Performance - Cold Start](https://img.shields.io/badge/Cold_Start-%3C285ms-brightgreen?style=for-the-badge&logo=gauge)](https://ai.studio/build)
[![Security - Audited](https://img.shields.io/badge/Security-Safe_&_Audited-blueviolet?style=for-the-badge&logo=shield)](/portfolio/SECURITY_AUDIT.md)
```

---

## 🏗️ 2. VISUAL ASCII SYSTEM ARCHITECTURE
A complete conceptual mapping outlining data boundaries, presentation layers, and the underlying SQLite engine:

```text
========================================================================================
                          SMART STUDY COMPANION - SYSTEM TOPOLOGY
========================================================================================

    [ USER CONTACT POINT ]
              │
              ├──► [ Native Jetpack Compose UI ] -----> (Observes StateFlows)
              │
              └──► [ Flutter Riverpod Screens ] ------> (Observes Providers)
                            │
                            ▼
               [ PASSIVE PRESENTATION CONTROLLERS ]
               ┌─────────────────────────────────┐
               │    AppViewModel / Controllers   │
               └────────────────┬────────────────┘
                                │ Calls Use Cases
                                ▼
                 [ CORE BUSINESS DOMAIN LAYER ]
         ┌──────────────────────────────────────────────┐
         │ - Spaced Repetition (SuperMemo SM-2 Engine)  │
         │ - Local Document Text Splitting & RAG Logic │
         │ - Oral Viva Script Parsing & Grading Metrics │
         └──────────────────────┬───────────────────────┘
                                │ Dependency Inversion
                                ▼
                  [ CENTRALIZED REPOSITORY LAYER ]
         ┌──────────────────────────────────────────────┐
         │         Unified AppRepository / Cache        │
         └──────────────────────┬───────────────────────┘
                                │
               ┌────────────────┴────────────────┐
               ▼ (Single Source of Truth)        ▼ (Dynamic External Fallbacks)
     ┌──────────────────┐               ┌──────────────────┐
     │  SQLite Storage  │               │   Gemini API     │
     │  - Room Database │               │ - Rest Service   │
     │  - Sqflite DB    │               │ - SDK Connectors │
     └──────────────────┘               └──────────────────┘
              │                                  │
              └──► [ Local RAG Lexical BM25 ] ───┘
                    (Injects context to prompts)
```

---

## 🗄️ 3. DATABASE REALTIONAL SCHEMA (ENTITY DIAGRAM)
Smart Study's persistent SQLite database structural layout:

```text
  ┌─────────────────────────────────┐
  │         courses_entities        │
  ├─────────────────────────────────┤
  │ (PK) id        : TEXT           │
  │      title     : TEXT           │
  │      field     : TEXT           │
  └────────────────┬────────────────┘
                   │ 1
                   │
                   │ *
  ┌────────────────▼────────────────┐
  │         quizzes_entities        │
  ├─────────────────────────────────┤
  │ (PK) id        : TEXT           │
  │ (FK) course_id : TEXT           │
  │      title     : TEXT           │
  │      topic     : TEXT           │
  │      score     : INTEGER        │
  │      total_q   : INTEGER        │
  └────────────────┬────────────────┘
                   │ 1
                   │
                   │ *
  ┌────────────────▼────────────────┐
  │      quiz_questions_entities    │
  ├─────────────────────────────────┤
  │ (PK) id        : TEXT           │
  │ (FK) quiz_id   : TEXT           │
  │      text      : TEXT           │
  │      optionA   : TEXT           │
  │      optionB   : TEXT           │
  │      optionC   : TEXT           │
  │      optionD   : TEXT           │
  │      correct_a : TEXT           │
  │      selected  : TEXT (Nullable)│
  └─────────────────────────────────┘

  ┌─────────────────────────────────┐
  │      flashcard_deck_entities    │
  ├─────────────────────────────────┤
  │ (PK) id        : TEXT           │
  │      title     : TEXT           │
  │      subject   : TEXT           │
  └────────────────┬────────────────┘
                   │ 1
                   │
                   │ *
  ┌────────────────▼────────────────┐
  │       flashcard_entities        │
  ├─────────────────────────────────┤
  │ (PK) id        : TEXT           │
  │ (FK) deck_id   : TEXT           │
  │      front     : TEXT           │
  │      back      : TEXT           │
  │      ease      : REAL           │
  │      interval  : INTEGER        │
  │      reps      : INTEGER        │
  └─────────────────────────────────┘
```

---

## 🎨 4. BRANDING IDENTITY VISUAL ASSET DESCRIPTION
- **Core Visual Theme**: **Cosmic Slate Theme** (Dark Mode with generous negative space, matching dark greys (`#121212`, `#1E1E1E`), cool gray typography, accented by vivid cyan (`#00E5FF`) and electrical neon magenta (`#FF007F`) borders).
- **GitHub Social Preview Dimension**: 1280 x 640 pixels. Recommended visual: A flat minimalist graphic centering a glowing cybernetic neural brain network with glowing cyber lines on a deep black-blue texture, demonstrating modern AI interfaces.
