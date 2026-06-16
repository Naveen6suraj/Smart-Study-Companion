# GitHub Publication Commands & Deployment Workbook 🚀💻

Use the exact command structures detailed below to safely initialize, commit, audit, and push the Smart Study Companion repositories to public GitHub space.

---

## 📋 1. PRE-PUBLICATION TERMINAL WORKLIST
Run these consecutive terminal checks inside the root workspace folder to clean build folders, verify compilation safety, and ensure all tests pass:

```bash
# 1. Clean previous build caches
gradle clean

# 2. Run local JVM Unit and Integration Suite
gradle :app:testDebugUnitTest

# 3. Assemble development and optimized production release APKs
gradle assembleDebug assembleRelease
```

---

## 🖥️ 2. GIT DEPLOYMENT RUNBOOK
Execute these operations in your command line terminal sequentially of the project root directory (`/`):

```bash
# 1. Initialize local Git repository
git init

# 2. Add all local files to tracking (filters out ignores automatically)
git add .

# 3. Commit features with clear semantic naming conventions
git commit -m "feat: initial production-certified release of Smart Study Companion v1.0.0"

# 4. Set target branch to main
git branch -M main

# 5. Link local workspace to the destination GitHub Repository
git remote add origin https://github.com/Naveen6suraj/Smart-Study-Companion.git

# 6. Perform the final push to GitHub main branch
git push -u origin main
```

---

## 📦 3. TAG RELEASE PREPARATION
To lock down this production state on GitHub permanently, apply git tagging tags:

```bash
# 1. Tag production version state
git tag -a v1.0.0 -m "Production Build v1.0.0"

# 2. Push tags up to repository
git push origin v1.0.0
```
