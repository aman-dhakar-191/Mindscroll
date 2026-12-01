# Mindscroll: product overview

![The home screen, the camera patch with Mo and a live timer over a reel, and the panel](docs/images/screens.jpg)

Mindscroll is a personal digital wellbeing app for Android. It counts the reels and shorts you
watch and the time you spend in the apps you choose, and keeps today's numbers in front of you
in a black island around the front camera. Living in that island is **Mo**, a small blob who
sees every reel you see, gets dizzy when you binge and recovers when you take a break. Mo can't
stop you scrolling and doesn't try: Mo keeps count and keeps you company.

It's installed from the private app store
([private-app-store](https://github.com/aman-dhakar-191/private-app-store)) or from the
[latest release](https://github.com/aman-dhakar-191/Mindscroll/releases/latest).

> The pictures here are illustrations drawn from the app's Compose and drawing code (its
> colours, layout, Mo's shapes and Mo's own lines), not screenshots from a phone. The numbers in
> them are made up.

## Who it's for

Someone who loses time to short videos and wants to *notice* it, not be blocked or lectured.
The count is always visible where your eyes already are, and the feedback comes from a
character with feelings rather than a warning screen. Mo's voice is warm, a bit dramatic and
gently cheeky; never preachy, never "you should".

## Features

### Counting
- **Reels and shorts counted** in any app with a full-screen vertical feed (Instagram, YouTube
  and Facebook to start), each new reel once, swiping back never counts again.
- **Screen time per tracked app**, shown next to each app's reel count.
- **Apps to track**: pick any app on the phone from a searchable list; changes apply at once.
- **"Count looks wrong?"**: a detection log that says what was counted and why, to tune the
  rules when an app changes its views.

### Where the count shows
- **Camera patch**: a black island around the front camera, Mo on one side and the count (or a
  live timer in the app's colour) on the other. Tap it for the panel; long-press to hide it for
  an hour. It steps aside during calls and, if you allow it, while the phone's own island
  (Xiaomi's Super Island, Android 16 Live Updates) is showing something.
- **Panel**: Mo's take on today, per-app counts and time, and the last 7 days.
- **Live timer**: while a tracked app is open, today's total time in that app ticks next to Mo.
- **Status bar and notification**: the count is the status bar icon; the notification shows Mo,
  Mo's line and a per-app breakdown.
- **Floating bubble** (off by default): Mo with a count badge you can drag anywhere.
- **Home screen widget** with Mo, the count and Mo's line.
- **Home screen** in the app: a greeting by time of day, Mo's line, today's count, per-app bars,
  what Mo remembers, and the last 7 days.

### Mo

![Mo's five moods, from chill to running on fumes](docs/images/moods.png)

- **Moods follow fatigue, not just the count.** Every reel adds to it and it halves every 20
  minutes without reels, so a break visibly calms Mo down (and Mo thanks you for it).
- **Reacts to every reel**: a crouch, a pop and a springy settle, with surprised eyes. Reactions
  shrink during a steady run and come back after a pause, so Mo gets used to it like a person.
- **Notices habits**: scrolling too fast (spiral eyes, sweat drops), lingering on one reel (the
  side-eye), a long session (stretches while grass grows: "touch grass"), coming straight back
  (a double take), three quick taps on Mo (crying with laughter).
- **Speaks up** in a speech bubble at real moments: milestones, a fast run, coming back after a
  break, a memory of yesterday. At most one remark every 3 minutes and 10 an hour; *Quiet at
  night* and *Quiet for an hour* hush Mo.
- **Remembers**: patterns in your counts (the hour you scroll most, calm-day streaks, your usual
  app), each marked as noticed or told, fading after a week unless kept, and forgettable.
- **Sleeps** 15 minutes after the last reel and while the screen is off, and wakes with a yawn.
- **Looks**: six characters (Mo, Kit the cat, Bun the bunny, Nimbus the cloud, Sprout, Boo the
  ghost), five colour sets, and three motion styles (calm, balanced, playful). The launcher icon
  follows the character you pick.

![The camera patch counting reels: Mo reacts to each one and turns curious at 16](docs/images/mo-counts.gif)

## How it works

```
TrackerAccessibilityService ── routes accessibility events to the trackers
  ├─ tracker/reels: ReelDetector (finds a reel feed, counts new reels), ReelTracker, ReelApps
  ├─ tracker/screentime: ScreenTimeTracker (time per tracked app, from app sessions)
  └─ display/CounterOverlay: camera patch, bubble, panel, speech bubbles (accessibility overlays)
data/ ── Room: one metric_event table, MetricsRepository (SUM queries), Settings, Mo's memory
mascot/ ── Mo: lines (Mo.kt), Fatigue, MoMotion (poses), MoPainter (drawing), MoMoments, MoPolicy
display/ ── CounterNotification, CounterWidget, LiquidIsland (an experiment: Mo leaves the island)
ui/ ── Compose: onboarding, home, settings, tracked apps, detection log, Mo's memories
IslandListenerService ── optional: sees when another app's notification takes the phone's island
```

- **Counting** reads the tracked apps' view structure through the accessibility service: a reel
  feed is a known or learned view id, or a list that fills the screen with one item filling the
  list. The rules are unit tested and explained in detail in the
  [README](README.md#how-reels-are-counted).
- **Overlays are drawn by the accessibility service**, so they need no "display over other
  apps" permission and can sit above the status bar.
- **One table for every metric**: `(tracker_id, item_key, value, day, timestamp)`, so a new
  tracker needs no schema change.
- **Mo's animation** is one pose computed from a clock (no per-frame state); see
  [docs/mascot-animation.md](docs/mascot-animation.md).

## Tech stack

| Part | Choice |
| --- | --- |
| Language and UI | Kotlin, Jetpack Compose, Material 3 (dynamic colour, violet fallback) |
| Counting | Android accessibility service |
| Storage | Room (on the phone) |
| Overlays, widget | Accessibility overlay windows with plain views, an app widget |
| Diagnostics | Firebase Crashlytics and Analytics, behind a switch in Settings |
| Package | `io.github.amandhakar.mindscroll`, minSdk 26, targetSdk 36 |
| CI | GitHub Actions: unit tests and a test build on every PR; signed release workflow |

A second module, `islandlab`, is a small test app for probing how phones show their own island.

## Build and release

```sh
./gradlew testDebugUnitTest assembleDebug
```

Releases: **Actions → Release → Run workflow** on `main`, pick patch, minor or major. The
workflow builds a signed APK and publishes a GitHub release that the private app store picks
up. The signing key setup is in the [README](README.md#releasing).

## Permissions and privacy

| Permission | Why |
| --- | --- |
| Accessibility service (required) | Counting reels in tracked apps, and drawing the camera patch |
| Notifications, promoted notifications | The status bar count and notification |
| Battery optimisation exemption | So the phone doesn't stop the counter |
| Start at boot | Bringing the counter back after a restart |
| Notification access (optional) | Stepping aside while the phone's island shows another app; reads only a notification's app, flags and extra names, never its text |
| Internet | Diagnostics, when switched on |

- Counts, times, Mo's memories and the detection log stay on the phone.
- The accessibility service only listens to the apps you track and looks at view ids and list
  positions, not what's in the reels.
- *Share diagnostic data* (Settings) sends crash reports and technical service events; screen
  contents are never collected.

## Known limits

- Counting depends on each app's internal view names; an app update can throw it off until the
  rules are tuned (the detection log shows what to change).
- Home-feed reels are recognised in Instagram only for now.
- Android has no shared space around the camera, so the patch has to step aside for calls and
  for the phone's own island rather than share it.
- Phones with aggressive battery managers may still stop the service unless Mindscroll is kept
  off their auto-start or sleeping-apps lists.
- Some bank apps refuse to open while the accessibility service is on; a separate "bank test"
  service is there to find out why.

## Roadmap

From the README's planned features:

- **Screen time for every app**, not only tracked ones, through usage access.
- **Daily limits with gentle nudges**: a limit per app, and a notification or a brief change of
  the patch colour when it's crossed.
- **Weekly stats** beyond the 7-day chart, including hour-of-day breakdowns.
