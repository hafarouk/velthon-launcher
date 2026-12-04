# Velthon Launcher — Google Play Console packet (v3.83)

## App details
- **App name:** Velthon Launcher — Bible Verses Home
- **Category:** Personalization · **Tags:** Launcher, Bible, Christian
- **Contains ads:** No · **In-app purchases:** No (for now)
- **Privacy policy URL:** https://velthon.tech/launcher-privacy  (upload `launcher-privacy.html` there)
- **Target API:** 35 (Android 15) · **Min API:** 23

## Short description (80 characters max)
A calm home screen with a Bible verse, Coptic calendar and gentle reminders.

## Full description
Velthon Launcher turns your home screen into a quiet window: a Bible verse over a living sky, the weather, and your apps in clear glass icons.

FAITH
• A new verse through the day, in English, Arabic, French or Spanish
• Coptic Orthodox or Catholic calendar: feasts, fasts and the saint of the day
• Agpeya prayer-hour reminders and a note the evening before each fast
• Reading plans: the Bible in a year, Psalms in 30 days, the Gospels in 40 days
• Share any verse as a beautiful picture

YOUR HOME SCREEN
• Two home pages, folders with “+ Add apps”, VIP apps and a dock
• Hold and slide to move an app anywhere — a tap never moves anything
• Glass, colour-glass or classic icons, or your favourite icon pack
• Easy view: bigger icons and text, easier on the eyes
• Quiet hours: only your VIP apps during the evening or on Sundays
• Widgets: verse of the hour, Coptic date and saint, next feast

WELLBEING
• Drink-water reminders — fresh water washes over your screen
• Stand-up reminders, only in the hours you choose

PRIVATE BY DESIGN
No account, no ads, no tracking. Your layout and choices stay on your phone.

## Data safety form (answers)
- Does the app collect or share user data? **Yes — collected only** (approximate location).
  - **Approximate location** → collected, **not shared**; purpose: **App functionality** (weather); **processed ephemerally**; **optional** (user can type a city).
  - Everything else (calendar, app list, notifications) is processed on the device only → not "collected".
- Is data encrypted in transit? **Yes** (HTTPS).
- Can users request deletion? **Yes** — all data is on the device; uninstalling removes it.

## Permission declarations
| Permission | Where Play asks | What to answer |
|---|---|---|
| QUERY_ALL_PACKAGES | Sensitive permissions → All files/apps visibility | **Device launcher** — the core purpose is to list and open installed apps. |
| Accessibility API (LockService) | App content → Accessibility | Not an accessibility tool. Used only to lock the screen on double-tap (GLOBAL_ACTION_LOCK_SCREEN). Prominent disclosure shown before the user is sent to settings. Attach a short screen recording of the disclosure → settings → double-tap lock. |
| USE_FULL_SCREEN_INTENT | App content → Full-screen intent | **Not** a calling or alarm app → declare that the core function does not need it. The app checks `canUseFullScreenIntent()` and falls back to the phone's own lock screen. |
| REQUEST_DELETE_PACKAGES | (no form) | Used only from the user's "Uninstall" tap; Android confirms. |
| READ_CALENDAR | (no form) | Optional; shows the user's events on the calendar page. |
| POST_NOTIFICATIONS | (no form) | Requested only when the user turns on a reminder. |

## Content rating
Questionnaire → Reference / utility app with religious content; no violence, no user-generated content, no sharing of location with other users → **Everyone**.

## Store graphics to prepare
- Icon 512×512 (four tiles: one gold, three navy, on cream)
- Feature graphic 1024×500
- 4–8 phone screenshots, plus 7" and 10" tablet screenshots (landscape works on tablets)
- Optional 30-second video (the ad film)


> The full launch kit (listings EN/AR, policy answers, Play and Galaxy Store steps, watch face) is in the Claude Doc "Velthon store launch kit"; images are in release/store-kit.
