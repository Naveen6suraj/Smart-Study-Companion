# Smart Study Companion — Professional Software Blueprint
### Enterprise-Grade AI Student Platform Architecture Manual
**Target Environment:** Cross-Platform Mobile / Android & Firebase Ecosystem  
**Aesthetic Theme:** Notion Minimalist + Apple Luxury + Linear Dark + Google Gemini Cyber  

---

## 1. Product Requirements Document (PRD)

### 1.1 Problem Statement
Modern higher education presents students with unprecedented information density. Medical, engineering, and competitive exam aspirants must synthesize thousands of pages of textbooks, slide decks, research papers, and technical standards per semester. Static study tools fail to adapt to individual conceptual weaknesses, resulting in:
- High cognitive load when manually summarizing dense papers.
- Inability to practice oral exam scenarios (viva voces) safely at home.
- Disconnected revision loops without automated retrieval tracking.
- Static study schedules that do not adjust dynamically to actual completion rates.

### 1.2 User Personas
- **Persona A: Elena (Medical Student):** Needs highly accurate visual and structural terminology mappings, clinical case summaries, and flashcards optimized via spaced repetition.
- **Persona B: Rahul (Engineering Student):** Needs mathematical breakdowns, schematic step-by-step doubt solving (electrical, mechanical), and code logic synthesis.
- **Persona C: Sarah (Competitive Exam Aspirant):** Needs exhaustive daily timetable tracking, repeated exam prediction models, and intensive adaptive quizzes (MCQs).

### 1.3 User Journey & Lifecycle
```
[Onboarding: Choose Discipline] ➔ [Upload PDF / Syllabus Source] ➔ [View Generated Syllabus Calendars]
                                                                        ⬇
[Interactive AI Voice/Text Viva] 🡨 [Practice Adaptive MCQ Quizzes] 🡨 [Extract Beautiful Markdown Notes]
```

### 1.4 Non-Functional Requirements (NFR)
- **Latency:** Core text completions under 2.5s; cognitive RAG lookups under 3.5s.
- **Security:** AES-256 local database encryption; Google Identity Firebase OAuth2 tokens.
- **Reliability:** 99.9% uptime via distributed Google Cloud serverless functions.
- **Accessibility:** WCAG AA compliance, text-to-speech accessibility tags, touch targets Minimum 48dp.

---

## 2. Complete Feature Specifications

### A. AI Notes Generator
Generates high-fidelity structured summary products in Markdown:
- Short Notes: Core formulas, bullet configurations, and essential tables.
- Detailed Notes: Extensive sections, in-text examples, and theoretical proofs.
- Exam-Optimized: Targets popular questioning formulas with targeted review sheets.
- Revision Guides: Mind-mapping summaries of dense textbooks.

### B. AI Textbook Chat (RAG)
Allows real-time interaction with materials:
- Contextual validation strictly tied to uploaded OCR-pasted text.
- Integrated Citation Support: Pins responses to specific sections.
- Supports follow-up prompting to drill into complex definitions.

### C. AI Exam Predictor
Chairman analysis of academic syllabus contents:
- Unit-wise concept weightage predictions (e.g., High, Medium, Low).
- High-probability questions categorized by mark structures (10-Mark, 5-Mark).
- Repeated exam question detection by parsing historical testing patterns.

### D. AI Quiz Generator
Builds testing instances:
- 4-Choice Multiple Choice Questions (MCQs).
- Interactive, immediate visual feedback (Green for Correct, Red for Incorrect).
- Displays clear, comprehensive academic explanations upon choice submission.

### E. AI Spaced Flashcards
Cognitive sciences memory optimizers:
- Double-sided flip cards.
- Integrated Anki Spaced Repetition Algorithm: Cards are rated Easy (4 days delay), Medium (2 days delay), or Hard (re-test in 4 hours).
- Reschedules cards on-the-fly inside local SQLite database.

### F. AI Study Planner
Time management calendar:
- Target date tracking.
- Automated daily checklist formulation: Breaks syllabus into daily milestones.
- Adjusts progress value automatically based on Checked task states.

### G. AI Oral Viva Coach
Visual mock oral exam supervisor:
- Acts as a strict but encouraging academic dean.
- Questions student dynamically, waits for text or voice response, and grades precise precision.
- Calculates an accuracy/confidence index.

### H. AI Assignment Writer
Elite academic formatting:
- Thesis statements.
- Harvard/APA citations.
- Structured reference drafts.

### I. AI Mind Map Generator
Brain connections mapping:
- Textual hierarchy map outputs using descriptive indicators.
- Summarizes the logical relationships.

### J. AI Visual Doubt Solver
Simulated visual questions console:
- Solve textbook snapshots or complex structural diagrams using Gemini Vision.

---

## 3. Visual System & UI/UX Design Spec

### 3.1 Design Vibe
- **Glassmorphism Base:** Translucent Slate cards overlaid with high-contrast glowing cyber accents.
- **Color Tokens:**
  - `Background:` Cosmic Slate-Black (`#070A13`)
  - `Card Overlays:` Glass Slate (`#14192B`)
  - `Accent Indigo:` Cyber Light Indigo (`#5F56FC`)
  - `Accent Cyan:` Vivid Cyan (`#00E5FF`)
  - `Accent Magenta:` Electric Magenta (`#FF2A9A`)
- **Spacing:** Minimum 16dp outer paddings, 8dp grids for container spacing. Touch targets strictly padded at 48dp.

---

## 4. Firebase & Firestore Database Schema Design

Structured Firebase NoSQL schema with document references:

```json
{
  "users": {
    "user_id_101": {
      "name": "Elena Rostova",
      "email": "elena.r@medical.edu",
      "membership_class": "Pro Scholar",
      "createdAt": 1781524562,
      "daily_streak": 5
    }
  },
  "courses": {
    "course_cs": {
      "title": "Computer Science & Engineering",
      "description": "Advanced operating systems & network protocols syllabi."
    }
  },
  "notes": {
    "note_909": {
      "user_id": "user_id_101",
      "title": "Anatomy of the Human Coronary Arteries",
      "topic": "Anatomical Dissections",
      "content": "Markdown text description containing detailed blood circulation mappings...",
      "summary": "Detailed summarization of main cardiovascular artery paths.",
      "category": "Detailed",
      "timestamp": 1781524670
    }
  },
  "quizzes": {
    "quiz_123": {
      "user_id": "user_id_101",
      "title": "OSI Protocol Layers Test",
      "topic": "Computer Networks",
      "score": 4,
      "totalQuestions": 5
    }
  }
}
```

---

## 5. Gemini AI Prompt Engineering Strategy

To guarantee extreme precision, structured prompts leverage Gemini's JSON modality features.

### 5.1 Notes Generation Prompt Template
```
You are an expert academic tutor. Generate thorough, high-performance study notes on: {topic}.
Optimization Mode: {category} (Short, Detailed, Exam, or Revision-optimized).
Structure formatting with high-fidelity Markdown, bullet points, terminology tables, and potential examiner's warnings.
```

### 5.2 Flashcards Generation Prompt Template
```
You are a memory optimization scientist. Generate a list of flashcards.
You MUST return a JSON list of exactly 6 cards with fields "front" and "back". Do not wrap in markdown or backticks.
```

---

## 6. App Architecture & File Organization
```
com.example
│   MainActivity.kt          # Primary controller, system scaffold, bottom navigation
│
├───data
│       Models.kt            # Room entities (Course, Note, Flashcard, Quiz, ChatMessage)
│       AppDatabase.kt       # Room configurations, DAOs, schema initializers
│       GeminiService.kt     # Retrofit endpoints, prompt templates, REST calls
│       AppRepository.kt     # Repository pattern caching, JSON parsing core
│
└───ui
    │   AppViewModel.kt      # StateFlow variables, live operations, task logic
    │
    ├───theme
    │       Color.kt         # Cyber colors, slates, glowing highlights
    │       Theme.kt         # Custom dark theme configuration
    │       Type.kt          # Font definitions
    │
    └───screens
            MainDashboard.kt # Splash, Onboarding, Dashboard, Profile, Settings
            StudyModules.kt  # AI Notes Gen, Flashcards, MCQs testing, Planner
            InteractionServices.kt # Syllabus Chat, Doubt solver, Viva, Assignments
```

### State Management Pipeline:
```
Retrofit REST Stream ➔ parsed via Repository ➔ updated in Local Room DB ➔ emitted as Flow ➔ UI collects reactively.
```

---

## 7. Security & API Protection rules
- **Key Injection Protocol:** The API keys are never stored inside Kotlin or git. They are stored inside AI Studio secrets, injected into BuildConfig via maps platform secrets plugin.
- **Decompilation Mitigation:** Warn students never to distribute prototype builds containing production keys. Production builds use proxy servers to handle Gemini requests.

---

## 8. Deployment & Monetization Flow
- **Free Account:** 10 AI actions/day, standard prompt text lengths.
- **Pro Scholar ($12.99/m):** Unlimited notes, quizzes, dynamic PDF chats, larger context sizes, premium fast OCR models.
- **Enterprise ($49.99/m):** Joint classroom accounts, shared active study timelines, multi-agent AI study buddies.

---

## 9. QA & Integration Testing Strategies
- **Unit Testing:** Verify Anki spaced-repetition mathematics routines inside local unit tests.
- **Robolectric Integration:** Verify database insertions, StateFlow bindings, and API error handlers.
- **Roborazzi Screenshot Tests:** Automated capture of glassmorphic layouts to ensure aesthetic consistency on compact and foldable mobile screens.
