# AADHARSHILA — IIT-JEE & NEET Coaching Institute Management Platform

A native Kotlin Android application built with **Jetpack Compose**, **Material 3**, and **Firebase Realtime Database**, adhering to the **AADHARSHILA Product Requirements Document (PRD V1.0)**.

---

## 🏛️ Institute Overview
* **Institute:** AADHARSHILA
* **Tagline:** IIT-JEE / NEET / FOUNDATION
* **Target Classes:** 5th, 6th, 7th, 8th, 9th, 10th, 11th, and 12th
* **Brand Foundation:** Navy (`#102D42`), Dark Navy (`#091D2B`), Aadharshila Orange (`#F28C00`), Light Orange (`#FFB347`)

---

## 🚀 Key Features by Role

### 1. 🎓 Student Experience
* **Home Dashboard:** Personalized greeting, next lecture countdown, attendance gauge, latest test scorecard, pending homework, institute circulars, and quick shortcuts.
* **Attendance:** Attendance calendar, total lectures attended, missed lectures, and overall percentage gauge.
* **Test Results:** Individual test history with subject-wise marks breakdown (Physics, Chemistry, Maths/Biology) and total percentages. *(Strict privacy boundaries: students cannot view other students' marks).*
* **Homework & Assignments:** View homework title, description, attachments, and deadlines. *(Submission in-person per V1 scope).*
* **Timetable:** Live daily schedule with periods, assigned faculty, and room numbers.
* **Notifications & Alerts:** In-app notification center for results, attendance updates, homework deadlines, and circulars.

### 2. 👨‍🏫 Teacher Experience
* **Home Dashboard:** Today's assigned batches (Classes 11th & 12th), quick roll call action, upcoming tests, homework shortcuts.
* **Attendance Workflow (Present by Default):**
  * Select target class (5th–12th) and batch.
  * Every student is **initially marked PRESENT** by default per PRD Section 4.2.
  * Quick 1-tap toggling to **Absent (A)** or **Late (L)**.
  * Clear distinction between **DRAFT** and **SUBMITTED** status, preventing duplicate submissions.
  * Submissions record Teacher ID and timestamp to the institute audit trail.
* **Test & Assessment Management:** Create mock tests (Name, Date, Class/Batch, Subject, Max Marks) and publish results.
* **Homework Manager:** Publish problem sheets (DPPs) with attachments, target classes, and deadlines.
* **Announcements:** Broadcast circulars to everyone or selected classes.

### 3. 🏢 Reception & Operations Experience
* **Operations Dashboard:** Active student counters, faculty roster, and daily campus status.
* **Directory Management:** Student admissions, enrolled classes, batches, guardian contacts, and teacher assignments.
* **Timetables & Daily Adjustments:** Standard regular schedules and temporary timetable notices.
* **Circular Publisher:** Broadcast notices and alerts to institute audiences.

### 4. 🛡️ Administrator Experience
* **Dedicated Admin Dashboard & Suite:** Full separation from standard staff interfaces per PRD Section 3.5.
* **User Account Management:** Create, edit, activate/deactivate student and staff accounts.
* **Role Permissions:** Granular security policy enforcement.
* **Immutable Audit Trail:** Live logging of all critical actions (Attendance submission, Test creation, Result publication, Notice broadcasts, Session revocation).
* **Security Controls:** 1-tap revocation of all active sessions across devices.

---

## 🔐 Environment Secrets & Configuration

Secrets and cloud backend credentials are externalized using GitHub Actions Secrets / Variables or a local `.env` file (copied from `.env.example`).
No secret keys are committed to version control or included in frontend assets.

```properties
# .env (Template from .env.example)
FIREBASE_API_KEY=your_firebase_api_key
FIREBASE_AUTH_DOMAIN=your_project.firebaseapp.com
FIREBASE_DATABASE_URL=https://your_rtdb.firebaseio.com
FIREBASE_PROJECT_ID=your_project_id
FIREBASE_STORAGE_BUCKET=your_project.firebasestorage.app
FIREBASE_MESSAGING_SENDER_ID=your_sender_id
FIREBASE_APP_ID=your_app_id
FIREBASE_MEASUREMENT_ID=your_measurement_id

INSTITUTE_NAME=AADHARSHILA
INSTITUTE_TAGLINE=IIT-JEE / NEET / FOUNDATION
APP_VERSION=1.0.0
SESSION_MAX_DAYS=15
```

### How Configuration is Loaded:
1. **At Build-Time:** `app/build.gradle.kts` injects environment variables / GitHub Secrets directly into `BuildConfig` (e.g. `BuildConfig.FIREBASE_DATABASE_URL`).
2. **At Runtime:** `EnvConfig.kt` accesses these strongly-typed build fields safely.
3. `.env` is ignored by `.gitignore` and never committed to version control.

---

## 🔑 Quick Demo Credentials (Pre-seeded in Cloud DB)

The application login screen contains **1-tap quick buttons** to populate test credentials:

| Role | User ID | Password | Name / Details |
| :--- | :--- | :--- | :--- |
| **Student** | `STU202601` | `password123` | Aarav Sharma (Class 12th, JEE-Target) |
| **Student (NEET)** | `STU202602` | `password123` | Ishita Gupta (Class 12th, NEET-Target) |
| **Teacher** | `TCH101` | `password123` | Prof. Alok Gupta (Physics - Ex IIT Roorkee) |
| **Reception** | `REC001` | `password123` | Pooja Verma (Front Desk & Operations) |
| **Admin** | `ADM001` | `password123` | Dr. R. K. Sharma (Director) |

---

## 🛠️ Project Structure

```
e:\asdwadswa
├── .env                                  # Real environment secrets
├── .env.example                          # Template environment file
├── .gitignore                            # Ignores .env and build files
├── build.gradle.kts                      # Root Gradle configuration
├── settings.gradle.kts                   # Project settings & repositories
├── gradle.properties                     # JVM memory & AndroidX settings
├── gradlew / gradlew.bat                 # Gradle execution wrappers
├── app/
│   ├── build.gradle.kts                  # Jetpack Compose, Material 3, OkHttp, Gson
│   ├── google-services.json              # Firebase cloud configuration
│   └── src/main/
│       ├── AndroidManifest.xml           # Permissions & Launcher Activity
│       ├── assets/
│       │   └── logo_aadharshila.png      # Official Institute Logo
│       ├── res/
│       │   ├── drawable/logo_aadharshila.png
│       │   └── values/colors.xml, strings.xml, themes.xml
│       └── java/com/aadharshila/institute/
│           ├── AadharshilaApp.kt         # Application class
│           ├── MainActivity.kt           # NavHost & Scaffold coordinator
│           ├── data/
│           │   ├── config/EnvConfig.kt   # .env parser & configuration loader
│           │   ├── local/SessionManager.kt # 15-day persistent login & role state
│           │   ├── model/Models.kt       # Complete data entities per PRD
│           │   └── remote/FirebaseService.kt # REST client for Firebase RTDB
│           └── ui/
│               ├── theme/                # Aadharshila Colors, Typography, Light/Dark Theme
│               ├── components/           # TopBar, BottomBar, AttendanceGauge, Badges
│               ├── auth/LoginScreen.kt   # Sign In with demo badges
│               ├── student/              # Student dashboard & modules
│               ├── teacher/              # Teacher dashboard & actions
│               ├── reception/            # Reception operational suite
│               ├── admin/                # Dedicated Admin controls & audit trail
│               ├── attendance/           # Roll call & Student history log
│               ├── tests/                # Test manager & scorecards
│               ├── announcements/        # Circulars feed & broadcast dialog
│               ├── homework/             # DPPs and problem sets
│               ├── timetable/            # Schedule with periods, faculty & rooms
│               └── profile/              # Read-only institute record & theme toggle
```

---

## 📱 How to Build and Run

1. **In Android Studio:**
   * Open Android Studio.
   * Select **Open an Existing Project** and choose `e:\asdwadswa`.
   * Wait for Gradle sync to complete.
   * Click **Run 'app'** (`Shift + F10`) to launch on your connected Android device or emulator.

2. **Via Command Line:**
   ```bash
   # Build Universal FOSS Release APK (all architectures, signed)
   ./gradlew assembleRelease
   ```
   The universal release APK will be generated at `app/build/outputs/apk/release/app-release.apk`.

3. **Via GitHub Actions CI/CD:**
   * Go to the **Actions** tab on your GitHub repository.
   * Run the **Build Universal FOSS Release APK** workflow (or push a tag like `v1.0.0`).
   * Download the signed, installable `aadharshila-universal-foss-release.apk` artifact directly from the workflow run or GitHub Releases!
