# Daily Bits --- Feature Milestones

A lightweight, offline-first Android app for capturing things learned
during the day and revisiting them later.

## Product direction

-   **App name:** Daily Bits
-   **Platform:** Android
-   **Visual style:** Light, retro / pixel-art inspired (Game Boy-like
    palette)
-   **Connectivity:** Fully offline; notes are stored on the device
-   **Default reminder:** 21:30 (9:30 PM), configurable by the user

------------------------------------------------------------------------

## Milestone 1 --- Core capture and daily reminder

**Goal:** Make it effortless to record small things throughout the day
and remember to review them.

-   [ ] Add a short text item ("bit") from the home screen.
-   [ ] Show today's captured items on the home screen.
-   [ ] Store items locally so they remain available offline and after
    restarting the app.
-   [ ] Schedule a daily reminder at 21:30 by default.
-   [ ] Ask for notification permission where Android requires it.
-   [ ] Tapping the reminder notification opens Daily Bits.
-   [ ] Allow the reminder time to be changed in Settings.
-   [ ] Re-schedule the reminder after device reboot or time/time-zone
    changes.

**Completion check:** A user can add notes offline, close the app, and
receive the daily reminder at their chosen time.

## Milestone 2 --- Review flow and history

**Goal:** Turn captured notes into a simple daily review habit.

-   [ ] Add a **Review Now** action so review can be started manually at
    any time.
-   [ ] Use a combined review queue containing today's new items and
    older unresolved items.
-   [ ] Clearly distinguish new items from carried-over items.
-   [ ] Group the history screen by the date each item was created.
-   [ ] Keep previously reviewed items in history rather than deleting
    them.
-   [ ] Make the review queue usable even when there are no items to
    review.

**Completion check:** A user can manually open one combined review queue
and browse past notes by day.

## Milestone 3 --- Remembered / review-again tracking

**Goal:** Make review outcomes meaningful and carry unresolved learning
forward.

-   [ ] Show a check action (✓) for items the user remembers.
-   [ ] Show a cross action (✕) for items the user wants to revisit.
-   [ ] Mark checked items as remembered and remove them from future
    review queues.
-   [ ] Keep crossed items pending so they appear in the next day's
    review.
-   [ ] Avoid repeatedly showing the same item multiple times in the
    same day's review after it has already been handled.
-   [ ] Preserve each item's status in history.

**Completion check:** Checked items are archived as remembered; crossed
items remain pending and return in a later review.

## Milestone 4 --- Share a day's bits

**Goal:** Make it easy to share a readable summary of what was learned
on a selected day.

-   [ ] Add a Share button to each day in History.
-   [ ] Share the bits belonging to the selected day.
-   [ ] Format the output for messaging apps, especially WhatsApp.
-   [ ] Use a clear date heading, numbered or bulleted items, spacing,
    and a short closing line.
-   [ ] Use Android's native share sheet so the text can be sent through
    WhatsApp, Telegram, Messages, email, and other compatible apps.
-   [ ] Decide whether the share includes all bits from that day or
    offers a choice to include only selected items.

**Example share format:**

> 📚 *Daily Bits --- 28 Nov 2026*
>
> 1.  How Go channels coordinate goroutines
> 2.  What a database index does
> 3.  Difference between concurrency and parallelism
>
> *3 things learned today. 🌱*

**Completion check:** From History, the user can share a selected day's
notes as clean, copyable text that renders well in WhatsApp.

## Milestone 5 --- Polish, reliability, and release

**Goal:** Make the app dependable and pleasant to use day to day.

-   [ ] Refine the light pixel-art visual language, typography, spacing,
    and icons.
-   [ ] Check layouts on different Android screen sizes and font scales.
-   [ ] Test local persistence, date grouping, and review-state
    transitions.
-   [ ] Test reminder scheduling, notification permission handling,
    reboot recovery, and time changes.
-   [ ] Handle empty states and long notes gracefully.
-   [ ] Verify that all core features work without network access.
-   [ ] Build and test a debug APK on a physical Android device.
-   [ ] Prepare a signed release APK when ready for distribution.
-   [ ] Document installation, backup expectations, and known
    limitations.

**Completion check:** The app passes the core use cases on a real device
and a release build can be installed reliably.

------------------------------------------------------------------------

## Later ideas --- Not committed to a milestone

These are possible enhancements, not part of the agreed initial scope.

-   Search notes across all dates.
-   Edit or delete an existing bit.
-   Export or back up the local database.
-   Optional tags or categories.
-   A review streak or lightweight progress summary.
-   Multiple reminder schedules or weekday-specific reminders.

## Product rules to preserve

1.  **Offline first:** Capturing, reviewing, and browsing history must
    not require an internet connection.
2.  **Keep history:** Reviewing an item must not erase it from the
    historical record.
3.  **Carry unresolved items forward:** An item marked for another
    review remains pending until marked remembered.
4.  **Manual review stays available:** The user can review at any time,
    independently of the reminder.
5.  **One combined queue:** By default, a review includes today's new
    bits and older pending bits together.
6.  **Share plain text:** Sharing should use the Android share sheet and
    produce readable messaging-app text.
