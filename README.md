# Ruth on the Move · רות בתנועה

A simple, colourful step counter for Android. It shows how many steps you walked today, this week
and this month — using the steps your phone or fitness band already records in Health Connect.

<div dir="rtl">

**רות בתנועה** היא אפליקציית צעדים פשוטה וצבעונית לאנדרואיד. היא מציגה כמה צעדים הלכת היום, השבוע
והחודש, לפי הצעדים שהטלפון או צמיד הכושר כבר רושמים ב-Health Connect. בלי חשבון, בלי פרסומות ובלי
אינטרנט. [מדריך התקנה בעברית](INSTALL.md#hebrew)

</div>

## ⬇️ [Download the latest version](https://github.com/hagaybar/ruth-on-the-move/releases/latest)

**[How to install — step by step / מדריך התקנה](INSTALL.md)**

Not on Google Play: you download the app's installation file (`.apk`) from the link above.
The guide explains every step. Needs Android 9 or newer.

## What it does

- **Day, Week and Month** views. Arrows take you back in time; **Back to today** brings you home.
- **A big circle with your steps.** The ring fills up towards your daily goal and warms up from
  cool blue to hot red as you get closer. It glows when you reach the goal.
- **Day:** your steps hour by hour.
- **Week:** seven bars with a dashed goal line, plus a day-by-day list.
- **Month:** a calendar where each day is coloured by how much you walked.
- **A little celebration** with confetti the first time you open the app on a day you reached your goal.
- **Your own goal** (from 1,000 to 25,000 steps; 8,000 to start with) and **your own colours**:
  Rainbow, Sunset, Ocean, Berry, or pick your own two colours.
- **Share** a picture of your day, week or month on WhatsApp, Telegram or any other app.
- **English and Hebrew**, following your phone's language. The week starts on the day that is usual
  where you live (Sunday in Israel).

Ruth on the Move does not count steps itself. It reads them from **Health Connect**, where apps like
Google Fit, Samsung Health, Fitbit or your phone maker's fitness app save them.

## Screenshots

<table>
  <tr>
    <td><img src="docs/screenshots/home_day_en.png" width="220" alt="Day view"></td>
    <td><img src="docs/screenshots/home_week_en.png" width="220" alt="Week view"></td>
    <td><img src="docs/screenshots/home_month_he.png" width="220" alt="Month view in Hebrew"></td>
  </tr>
  <tr>
    <td align="center">Day</td>
    <td align="center">Week</td>
    <td align="center">Month (Hebrew)</td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/share_day_goal_en.png" width="220" alt="Shared picture of a day"></td>
    <td><img src="docs/screenshots/settings_en.png" width="220" alt="Settings"></td>
    <td></td>
  </tr>
  <tr>
    <td align="center">Share picture</td>
    <td align="center">Settings</td>
    <td></td>
  </tr>
</table>

## Privacy

The app only **reads your steps** — nothing else — and your steps never leave your phone unless you
share a picture yourself. No internet access, no account, no ads, no tracking.
Full details: **[Privacy policy](PRIVACY.md)**.

## Help

Questions or problems? [Open an issue](https://github.com/hagaybar/ruth-on-the-move/issues).

---

## For developers

- Kotlin, Jetpack Compose, Material 3; steps read with the Health Connect client
  (`READ_STEPS`, plus optional history read). `minSdk` 28.
- Build and test locally:

  ```sh
  ./gradlew testDebugUnitTest assembleDebug
  ```

- CI builds run on GitHub Actions.
- **Releases:** bump `versionName` in `app/build.gradle.kts`, then push a matching tag `vX.Y.Z`
  (e.g. `v1.0.0`). The release workflow builds a signed APK (`RuthOnTheMove-X.Y.Z.apk`) and attaches
  it to a GitHub Release.
- Signing uses these repository secrets: `RUTH_KEYSTORE_BASE64`, `RUTH_STORE_PASSWORD`,
  `RUTH_KEY_ALIAS`, `RUTH_KEY_PASSWORD`. Keep the same keystore for every release, or users will
  not be able to install updates over the old version.
