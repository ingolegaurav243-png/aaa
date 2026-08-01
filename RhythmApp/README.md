# Rhythm — Android app (source project)

A real Android app: add tasks with a start/end time, and get a spoken
notification when each one starts ("Time to start: Exercise.") and when it
ends ("Exercise is finished."). Alarms use Android's exact-alarm system, so
they fire even if the app is closed or the phone is locked, and they repeat
daily automatically.

I can't compile this into a `.apk` for you directly — that needs Android's
build tools and network access, which aren't available in this chat
environment. Below are two ways to get a real, compiled APK yourself.

---

## Option A — Build in the cloud (no computer needed, works from your phone)

This project includes a GitHub Actions workflow (`.github/workflows/build-apk.yml`)
that compiles the APK on GitHub's free servers. You only need a free GitHub
account and a browser.

1. Go to [github.com](https://github.com) and sign up / log in.
2. Tap the **+** in the top right → **New repository**. Name it anything
   (e.g. `rhythm-app`), keep it Public or Private, don't add a README, create it.
3. On the new repo's page, click **"uploading an existing file"** (or
   `Add file → Upload files`).
4. Drag in **every file and folder** from this `RhythmApp` project, keeping
   the folder structure intact (GitHub lets you drag whole folders in the
   web uploader). Commit the changes.
5. Click the **Actions** tab at the top of the repo. A workflow run called
   "Build Rhythm APK" should already be running (it starts automatically on
   upload). Wait 3–5 minutes for it to finish (green checkmark).
6. Click into that finished run, scroll to **Artifacts**, and download
   **rhythm-debug-apk** — it's a zip containing your `app-debug.apk`.
7. Transfer that `.apk` to your phone (email it to yourself, save it to
   Google Drive and open on your phone, etc.) and tap it to install. Your
   phone will ask you to allow "install unknown apps" for whichever app
   you opened it with — approve that once.

That's it — no Android Studio, no computer required.

---

## Option B — Build locally with Android Studio

## What you need
- A computer (Windows/Mac/Linux) — not your phone — to do the build
- [Android Studio](https://developer.android.com/studio) (free download)
- Your Android phone, with a USB cable, **or** just the emulator

## Steps

1. **Install Android Studio** and open it.
2. **Open this project**: `File → Open`, then select the `RhythmApp` folder
   (the one containing `build.gradle.kts` and `settings.gradle.kts`).
3. Let Android Studio sync Gradle — first time can take a few minutes while
   it downloads dependencies. If prompted to update the Gradle plugin/AGP,
   accepting the suggested version is fine.
4. **Build the APK**: menu bar → `Build → Build App Bundle(s) / APK(s) → Build APK(s)`.
   When it finishes, click the "locate" link in the notification, or find it at:
   `app/build/outputs/apk/debug/app-debug.apk`
5. **Install it on your phone**:
   - Easiest: plug your phone in via USB with "USB debugging" enabled
     (Settings → About phone → tap "Build number" 7 times → Developer options →
     enable USB debugging), then click the green ▶ Run button in Android Studio
     with your phone selected as the target.
   - Or: copy `app-debug.apk` to your phone (email it to yourself, or use
     Google Drive) and tap it on the phone to install. You'll need to allow
     "install unknown apps" for whichever app you used to open it.

## First launch on your phone
The app will ask for three permissions — say yes to all, or alerts won't work
right:
- **Notifications** — so it can show the alert
- **Alarms & reminders** — Android's permission for apps that need to wake
  themselves up at an exact time (you'll be sent to a settings screen; just
  toggle it on and go back)
- **Full-screen alerts** (Android 14+ only) — lets Rhythm pop up over your
  lock screen, the same way a phone call or a Google Calendar "starts in 15
  minutes" alert does. Also sent to a settings screen; toggle it on.

## Using it
- Tap **+** to add a task: name, an optional description, start time, end time
- It repeats every day at those times until you delete it
- When it starts or ends, if your phone is locked, Rhythm takes over the full
  screen with the task name, a naturally-worded message (varied each time,
  not the same line repeated), and the description if you added one
- Two buttons let you mark it right there: **orange "✓ Completed"** or
  **red "✕ Not done"** — the same two buttons also live on each task in the
  main list, so you can mark things without waiting for the alert
- Swipe/tap the trash icon on a task to remove it and cancel its alarms

## How the full-screen alert works (for your own understanding)
- The notification is built with `.setFullScreenIntent(...)` on a
  high-importance, `CATEGORY_ALARM` channel — that combination is what tells
  Android "wake the screen and show this now" instead of just badging the
  status bar
- It launches `AlarmFullScreenActivity`, which sets `setShowWhenLocked(true)`
  and `setTurnScreenOn(true)` so it displays even over a locked screen
- If the phone is already unlocked and in active use, Android downgrades this
  to a normal heads-up notification instead of interrupting you — this is
  standard Android behavior, not something the app controls
- On Android 14+, the person has to explicitly grant "full-screen intents"
  per app in Settings; the app prompts for that on first launch

## How the alarm actually works (for your own understanding)
- `AlarmScheduler` sets two exact alarms per task via Android's `AlarmManager`
  — one for the start time, one for the end time
- When one fires, `AlarmReceiver` wakes up `AlarmService`, a short-lived
  foreground service that posts the notification and speaks the message with
  Android's built-in text-to-speech, then re-arms itself for the same time
  tomorrow
- `BootReceiver` re-schedules everything if the phone restarts, since Android
  clears alarms on reboot

## Extending it
Natural next steps if you want to keep building:
- Per-day scheduling (currently every task repeats daily)
- Editing a task instead of only add/delete
- A calendar/timeline view like the web version I made earlier
- Custom alarm phrasing per task
- Picking a specific voice or language for the TTS

If you run into a build error in Android Studio, paste the error text back to
me and I'll help you fix it.
