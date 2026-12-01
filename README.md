# Mindscroll

![The home screen, the camera patch with Mo and a live timer over a reel, and the panel](docs/images/screens.jpg)

<p align="center">
  <img src="docs/images/mo-counts.gif" alt="The camera patch counting reels while Mo reacts" width="360">
</p>

The pictures are drawn from the app's Compose and drawing code (colours, layout, Mo's shapes and
lines), not taken on a phone; the numbers in them are made up. For the full product overview
(who it's for, every feature, architecture, permissions and privacy, known limits, roadmap) see
**[PRODUCT.md](PRODUCT.md)**.

A personal digital wellbeing tracker for Android. It counts the reels and shorts you watch and
the time you spend in the apps you choose to track (Instagram, YouTube and Facebook to start),
and keeps today's numbers in front of you, with **Mo** keeping you company:

- **Apps to track:** pick any app on the phone from a searchable list (home screen → *Choose
  apps*). Tracked apps get reel counting, screen time, the live timer and Mo's remarks; changes
  apply right away.

- **Status bar / notification:** the count itself is the status bar icon. The notification
  shows Mo, what Mo thinks of today so far, and a per-app breakdown.
- **Camera patch:** a black island around the front camera, with Mo on one side and the count on
  the other. Tap it to open a panel with Mo's take, per-app counts and the last 7 days. It's
  drawn by the accessibility service, which can draw above the status bar. A notification can't
  do that.
  Android has no shared space around the camera that apps can take turns in (like iOS's
  Dynamic Island), so the patch steps aside instead: by default it only shows while a tracked
  app is in use, it always hides during phone and VoIP calls (from the audio mode, no extra
  permission), and a long-press hides it for an hour. Android's own call and timer chips stay
  visible.
  It can also make room for the phone's own island (Settings → *Make room for the phone's
  island*). With notification access, it hides while another app's notification is marked for
  the island and comes back the moment that notification goes: Xiaomi's Super Island (extras
  named `miui.focus.…`) or an Android 16 Live Update (`FLAG_PROMOTED_ONGOING`). Mindscroll's
  own notification never counts. Plain ongoing notifications (music, VPNs, downloads) only count
  if you switch on *Also for any ongoing notification*. It reads a notification's app, flags and
  the names of its extras, never its text. The detection log's `island:` and
  `overlay: phone's island` lines say which notification made Mo step aside. Without
  notification access, nothing changes.
- **Live timer:** while a tracked app is open, the camera patch widens to show
  a ticking timer in the app's color, next to Mo. It shows today's total time in that app, so
  reopening the app resumes the timer instead of restarting it, and it starts over at midnight.
  It stops a few seconds after you leave the app or the screen turns off. That time is also
  saved as **screen time per app**: the home screen, panel and notification show it next to
  each app's reel count.
- **Floating bubble:** Mo with a count badge, which you can drag anywhere. Tap it for the same
  panel. Off by default.
- **Home screen widget** with Mo, the count and Mo's line.

## Meet Mo

![Mo's five moods: chill, curious, wobbly, dizzy and running on fumes](docs/images/moods.png)

Mo is a small, soft blob who lives in the hole your front camera sits in ("a studio
apartment, great view of your face"). Mo sees every reel you see, through the same glass, so a
binge makes Mo dizzy and a break lets Mo recover. Mo can't stop you scrolling and doesn't try:
Mo keeps count and keeps you company. Warm, a bit dramatic, gently cheeky, never preachy.
The character bible and every line Mo says live in
[`Mo.kt`](app/src/main/java/io/github/amandhakar/mindscroll/mascot/Mo.kt).

- **Moods.** Mo's mood (and color) follows how worn out Mo is: **chill**, **curious**,
  **wobbly**, **dizzy** and **running on fumes**. Every reel adds to it, and it halves every
  20 minutes you aren't watching reels ([`Fatigue.kt`](app/src/main/java/io/github/amandhakar/mindscroll/mascot/Fatigue.kt)).
  After a good break Mo thanks you for it.
- **Speaks up.** A speech bubble pops out under the camera patch at real moments: a fast run
  of swipes, milestones, getting more frazzled, every fifth trip to an app, coming back after a
  break, waking up, and a memory of yesterday at the day's first open. At most one remark every
  3 minutes (45 s for big moments) and 10 an hour, even across restarts; tap a bubble to
  dismiss it ([`MoMoments.kt`](app/src/main/java/io/github/amandhakar/mindscroll/mascot/MoMoments.kt)).
- **Knows when to hush.** On the home screen, *Quiet at night* keeps Mo's bubbles away from
  10 pm to 8 am, and *Quiet for an hour* hushes Mo right now. Every limit on Mo speaking lives
  in one place, [`MoPolicy.kt`](app/src/main/java/io/github/amandhakar/mindscroll/mascot/MoPolicy.kt),
  and is saved on the phone so a restart doesn't reset it.
- **Brings things up, now and then.** With a reason, never on a timer: a check-in you asked
  for (*Check in with me in 30 min / 1 h* on the home screen), the hour we usually scroll
  when it comes round, or, once a day after a while in an app, a bit of Mo's own life (the
  cloud theory, the breakfast-filming mystery). At most 3 a day, an hour apart; tap three
  bubbles away in a row and Mo stops bringing things up for the day. Turn it off with *Mo
  brings things up* ([`MoInitiative.kt`](app/src/main/java/io/github/amandhakar/mindscroll/mascot/MoInitiative.kt)).
- **What Mo remembers.** Patterns Mo notices in your counts are memories with a source ("I
  noticed" or "you told me") and how sure Mo is; Mo says so when it's a hunch. Noticed
  patterns fade after a week unless you *Keep* them, and anything can be forgotten, one by
  one or all at once. Forgotten patterns aren't noticed again for a month. All on the phone
  ([`MoMemories.kt`](app/src/main/java/io/github/amandhakar/mindscroll/mascot/MoMemories.kt)).
- **Sleeps and wakes.** Mo dozes off 15 minutes after the last reel and whenever the screen is
  off: eyes shut, slow breaths, a floating "z" (in the patch, bubble, widget and notification).
  Mo wakes with a stretch and a big yawn when you're back, and after a long sleep says so
  ([`MoSleep.kt`](app/src/main/java/io/github/amandhakar/mindscroll/mascot/MoSleep.kt)).
- **Remembers you.** On the home screen Mo greets you by time of day and remembers: today vs
  yesterday at the same time, calm-day streaks, the hour you scroll most, and the app you
  scroll in most this week ([`MoMemory.kt`](app/src/main/java/io/github/amandhakar/mindscroll/mascot/MoMemory.kt)).
- **Animated.** Mo blinks, plays an idle loop per mood (chill breathes, curious glances
  around, wobbly sways, dizzy's eyes spin, sleepy nods off) and looks surprised when a reel
  counts. The always-on patch and bubble only animate blinks, reactions and waking, so they
  barely redraw; the panel and the app play the full loop
  ([`MoMotion.kt`](app/src/main/java/io/github/amandhakar/mindscroll/mascot/MoMotion.kt)).

## Install

Install it from the [private app store](https://github.com/aman-dhakar-191/private-app-store),
or download the APK from the [latest release](https://github.com/aman-dhakar-191/Mindscroll/releases/latest).
On first launch, onboarding walks through:

1. **Accessibility** (required). This is how reels are counted. If Android says *Restricted
   setting*, open App info, tap ⋮, choose *Allow restricted settings*, and try again.
2. **Notifications**, for the status bar count.
3. **Battery optimization**, so the phone doesn't kill the counter. Phones with their own
   "auto-start" or "sleeping apps" lists need Mindscroll kept off those as well.

The overlays don't need the *display over other apps* permission, because the accessibility
service draws them.

### Bank apps (experiment)

Some bank apps refuse to open while the reel counter's accessibility service is on. The Contacts
app's helper, which can't read screen content, doesn't trigger that. To test whether that is the
difference, the GitHub build's accessibility list has a second entry, **Mindscroll bank test
(experimental)**: it declares only scroll and screen-change events, can't read window content,
counts nothing and draws nothing ([`BankTestService`](app/src/github/java/io/github/amandhakar/mindscroll/service/BankTestService.kt)).
Turn the reel counter off and the bank test on, then open the bank app. The detection log shows
`bank test:` lines with what a scroll still carries without screen access.

Result so far: iMobile refuses either entry and opens with both off, so the declaration alone
isn't it. **Bank Lab** (`banklab/`, its own package, released by the *Bank Lab* workflow as a
`banklab-v…` pre-release) is a separate test app with three do-nothing accessibility services:
A declares nothing, B copies the Contacts helper's settings, C copies the reel counter's. Its
screen lists the services a bank app can see as running, and where each app was installed from.

## How reels are counted

The accessibility service only listens to the tracked apps. Within those, it looks for a *reel
feed*: either a known (or learned) feed view id, or a list that fills most of the screen while
one item fills the list, so it works in any app with a TikTok-style feed. That rule filters out normal feeds, and sideways pagers like
stories are skipped.

- **Opening a feed counts its first reel.** This covers the Reels tab, tapping a reel in the
  feed, on a profile or in Explore, and coming back to the app after more than 10 minutes.
  Window changes trigger a check of the screen, at most every 0.8 s, because video apps change
  their content constantly.
- **Each feed view counts on its own.** A reel opened from a profile or the home feed gets a
  viewer of its own, numbered from wherever it starts, while the Reels tab can stay open
  underneath. A viewer that appears on top counts its first reel, and its reels are compared
  only with each other.
- **Swiping counts each new reel** once the list settles on an item further down than any
  already counted in that view, so swiping back and forth doesn't count again, including back
  to the very first reel. Jumping straight to the top (a refresh, tapping the tab again) counts
  its new first reel.
- **A sheet or dialog over a reel** (comments, share) doesn't count again when it closes. Nor
  does coming back to a feed view still in place (another app, the screen off, another tab)
  within 10 minutes: it shows the reel you left.
- **Reels in the home feed** (and a profile's posts) count once each when you stop on one for
  1.2 s, so scrolling straight past doesn't count and scrolling back up to one doesn't count it
  again. Opening that reel full screen right after doesn't count it twice. For now this is
  Instagram only: a post counts as a reel when a view inside it has `clips` in its id (Instagram's
  own name for reels) or a label that says "reel". The detection log lists the first posts it
  looks at with their view ids, to tune this if Instagram changes.
- **Lists that show several posts at once** (like Instagram's home feed and a profile's posts,
  both id `list`) are never taken for a reel feed, even when one big post fills the screen, and
  an unknown id is only learned as a reel feed after three settled scrolls that look like one.
- **A visit ends** when you leave the feed, or after 45 s with no activity at all from the app.

If an app doesn't report item positions but says how far the list moved, a swipe counts only when
it goes past the furthest reel reached, so swiping back doesn't count. If it says neither, each
separate swipe gesture counts once. These
rules live in [`ReelDetector`](app/src/main/java/io/github/amandhakar/mindscroll/tracker/reels/ReelDetector.kt).
They're unit tested, and the feed-id hints for known apps are in
[`ReelApps`](app/src/main/java/io/github/amandhakar/mindscroll/tracker/reels/ReelApps.kt);
which apps are tracked is the user's choice (`TrackedApps`, saved in `Settings`).
Apps rename their internal views now and then, so if counts look off after an app update,
start there.

## Architecture

```
tracker/   Tracker interface, TrackerRegistry, reels/ (the V1 tracker)
data/      Room: one metric_event table, MetricsRepository, Days, Settings
service/   TrackerAccessibilityService (routes events to trackers), BootReceiver
display/   CounterNotification, CounterOverlay, CounterWidget
ui/        Compose: onboarding, home
```

**Trackers** implement [`Tracker`](app/src/main/java/io/github/amandhakar/mindscroll/tracker/Tracker.kt)
and are listed in `TrackerRegistry`. The accessibility service subscribes to the union of the
packages and event types the trackers need, and hands each event to the trackers that want it.
A tracker records measurements through a `Recorder`. It never touches the database itself.

**Data:** every tracker writes rows into the same `metric_event` table:
`(tracker_id, item_key, value, day, timestamp)`. For reels, that's `("reels", <package>, 1, …)`.
Daily totals, per-app breakdowns and multi-day series are all `SUM` queries in
`MetricsRepository`, so a new tracker needs no schema change.

### Adding the planned features

| Feature | Where it plugs in |
| --- | --- |
| Screen time for every app | Done for every tracked app: `ScreenTimeTracker` (`id = "screen_time"`, `item_key` = package, `value` = ms), recorded by the service's app session watcher. Covering every app means reading `UsageStatsManager` from a periodic worker under the same tracker id, which needs the usage-access permission in onboarding. |
| Daily limits + gentle nudges | A `limit` table (`tracker_id`, `item_key`, `daily_limit`), added with a Room migration, plus a nudge component that collects `observeTodayTotal` / `observeTodayByItem` and posts a notification or briefly changes the camera patch color when a limit is crossed. The service already collects these flows for the displays. |
| Weekly stats | `MetricsRepository.observeDailyTotals(trackerId, days)` already returns zero-filled day series. The home screen's 7-day chart uses it. `timestamp` is stored for hour-of-day breakdowns later. |

Room exports schemas to `app/schemas/` on build. Commit that folder after the first local build,
so future migrations can be checked against it.

## Releasing

Releases work like the store's own: GitHub Releases is the backend, and the store picks up
new versions from here.

### One-time setup

Create the signing key with
[android-keystore-generator](https://github.com/aman-dhakar-191/android-keystore-generator)
(private). Go to *Actions → Generate signing key → Run workflow* and set `target_repo` to
`aman-dhakar-191/Mindscroll`. This writes the four secrets the Release workflow reads straight
into this repo:

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | the keystore, base64 |
| `KEYSTORE_PASSWORD` | the keystore password |
| `KEY_ALIAS` | the key alias |
| `KEY_PASSWORD` | the key password |

`target_repo` needs that repo's `TARGET_REPO_TOKEN` to have *Secrets: read and write* on
Mindscroll. Without it, add the values from `secrets.txt` here by hand. Download the encrypted
archive from the run within a day and back it up. Mindscroll gets its own key, separate from the
store's: every update must be signed with the same key, so losing it means everyone has to
uninstall and reinstall.

### Each release

**Actions → Release → Run workflow** on `main`, then pick **patch**, **minor** or **major**.
The workflow finds the latest `vX.Y.Z` tag, builds a signed APK, and publishes the release.
The first release starts from `0.0.0`, so pick **minor** to get `0.1.0`. `versionCode` is
`major × 1000000 + minor × 1000 + patch`.

The [Android workflow](.github/workflows/android.yml) runs the unit tests and an unsigned test
build on every pull request and on `main`.

### Store build (Indus Appstore, Google Play)

There are two builds of the same code, like Passkey Vault's:

| Channel | Gradle flavor | How it's released |
| --- | --- | --- |
| GitHub releases, private app store | `github` | *Actions → Release* (above) |
| Indus Appstore / Google Play | `store` | release on GitHub first, then *Actions → Store release* |

*Store release* builds an already released version as a signed `.apk` (Indus) and `.aab` (Play),
same key and `versionCode` as the GitHub release, and keeps them as a 30-day download on the run.
The store build has none of `app/src/github/` (today: the bank test accessibility entry), checked
by [`scripts/check-store-build.sh`](scripts/check-store-build.sh) in CI and in that workflow.

Both builds share the package and key, so either can update the other. Android records the store
that installed the copy last, and some bank apps only accept accessibility services from known
stores, so a phone that should pass them must only take updates from Indus or Play.

**Uploading to Indus from GitHub:** publish the app once by hand in the Indus developer console.
Then tick *Upload to Indus Appstore* when running *Store release*. One-time setup: create an API
token in the Indus developer console (*Tools & Resources*) and add it as the
`INDUS_APP_STORE_API_TOKEN` secret of an `indus-appstore` environment (*Settings → Environments*,
where you can require your own approval). Indus still reviews each update.

## Building locally

Needs JDK 17 and the Android SDK.

```sh
./gradlew :app:testGithubDebugUnitTest assembleGithubDebug
```
