# How to install Ruth on the Move

[English](#english) | [עברית](#hebrew)

<a id="english"></a>

## English

This guide walks you through installing **Ruth on the Move** on an Android phone, one step at a
time. It takes about 10 minutes. You do not need any technical knowledge.

> **A note on menu names:** every phone maker names its menus a little differently. If a button in
> this guide is not exactly where it says, look for something with a similar name, or use the
> search box at the top of your phone's **Settings**.

---

### 1. Before you start

You need two things:

1. **A phone with Android 9 or newer.**
   To check: open **Settings → About phone** (on some phones: **Settings → System → About phone**)
   and look for **Android version**.

2. **An app that already counts your steps and shares them with Health Connect.**
   Ruth on the Move does not count steps by itself. It shows the steps that another app records,
   for example Google Fit, Samsung Health, Fitbit, your phone maker's fitness app, or the app of
   your fitness band. These apps pass the steps on through **Health Connect**, Android's shared
   "health hub" on your phone.

   **How to check that your step app shares with Health Connect:**

   - Open **Health Connect** (see [step 4](#4-health-connect) for where to find it).
   - Tap **App permissions** (on newer phones: **Data and access**).
   - Tap **Steps**. You should see your step app listed under **Allowed to write** (or similar).

   **If it is not listed, turn sharing on inside your step app:**

   - **Google Fit:** Profile → Settings (the gear icon) → **Sync with Health Connect** → turn it on.
   - **Samsung Health:** ☰ menu or ⋮ → **Settings** → **Health Connect** → allow it to share steps.
   - **Other apps:** look in the app's settings for "Health Connect".

---

### 2. Download the app

The app is not on Google Play. You download its installation file (called an **APK**) straight
from the project's page.

1. On your phone, open **Chrome** and go to:
   **<https://github.com/hagaybar/ruth-on-the-move/releases/latest>**
2. Scroll down to the section called **Assets**. If you only see a few lines, tap **Assets** to open it.
3. Tap the file whose name ends in **.apk** — for example `RuthOnTheMove-1.0.0.apk`.
4. Chrome may warn: **"File might be harmful"**. Tap **Download anyway**.

   *Why this warning?* Chrome shows it for **every** app that does not come from Google Play.
   It does not mean something is wrong with this app.

5. Wait for the download to finish. A message appears at the bottom of the screen.

---

### 3. Install the app

1. Tap **Open** in the download message. (If you missed it: open the **Files** app, or **My Files**
   on Samsung, go to **Downloads**, and tap the `.apk` file.)
2. The first time, Android will say something like **"For your security, your phone is not allowed
   to install unknown apps from this source."** This is normal.
3. Tap **Settings**.
4. Turn on **Allow from this source**.
   This permission is given **only to the app you used to download** (Chrome or Files) — not to
   your whole phone.
5. Tap the **back arrow**. You return to the install screen.
6. Tap **Install**.
7. **Google Play Protect** may show a message such as **"Unsafe app blocked"** or offer to
   **Scan app**. It shows this because Google does not know the app — only because it is not on
   Google Play.
   - If you see **Scan app**, tap it. When the scan is done, tap **Install**.
   - If you see **Unsafe app blocked**, tap **More details → Install anyway**.
8. When it says **App installed**, tap **Open** — or tap **Done** and find **Ruth on the Move** among
   your apps.

**For your safety, turn the permission back off now:**
open **Settings → Apps → Chrome** (or Files) → **Install unknown apps** → turn off
**Allow from this source**. (On some phones this is under **Settings → Apps → Special access →
Install unknown apps**.) You can turn it on again when you install an update.

---

### 4. Health Connect

- **Android 14 or newer:** Health Connect is already built into your phone. You will find it in
  **Settings → Security & privacy → Privacy → Health Connect** on most phones, or by typing
  **Health Connect** in the search box at the top of Settings.
- **Android 9 to 13:** Health Connect is a separate free app. If it is missing, Ruth on the Move
  shows a **Get Health Connect** button. Tap it, install Health Connect from the Play Store, and
  then come back to Ruth on the Move.

---

### 5. First time you open the app

1. Open **Ruth on the Move**. You will see **Allow access to your steps**.
2. Tap **Allow**. The Health Connect permission screen opens.
3. Turn on **Steps**.
4. If you also see **Access past data** (or "read history"), turn it on too. Without it, the app
   can only show about the last 30 days.
5. Tap **Allow**.
6. Your steps appear. That's it!

**If you tapped "Don't allow" by mistake:** after two refusals, Health Connect stops asking. To fix
it:

1. In Ruth on the Move, tap **Open Health Connect settings**.
2. Find **Ruth on the Move** in the list of apps.
3. Turn on **Steps** (and **Access past data**, if shown).
4. Go back to Ruth on the Move.

---

### 6. "No steps found yet"

This message means Health Connect has no steps for that day. Usually the app that counts your
steps is not sharing them with Health Connect yet.

What to do:

1. Check that your step app is counting steps (open it and look).
2. Check that it is allowed to share with Health Connect — see [step 1](#1-before-you-start).
3. Walk a little, open your step app so it saves the new steps, then come back to Ruth on the Move
   and tap **Refresh** at the top.

---

### 7. Updating to a new version

1. Download the newer `.apk` from the same page:
   <https://github.com/hagaybar/ruth-on-the-move/releases/latest>
2. Install it in the same way, **over** the app you already have. You do not need to uninstall
   first. Your goal and colours are kept.
3. If needed, briefly turn **Install unknown apps** back on for Chrome or Files, and off again
   afterwards.

### 8. Uninstalling

Press and hold the **Ruth on the Move** icon → **Uninstall** (or **App info → Uninstall**).
This removes the app and its settings. Your steps stay in Health Connect and in your step app.

---

### 9. If something goes wrong

**"App not installed" or "conflicts with an existing package"**
A different copy of the app is already on the phone (for example, a test version). Uninstall the
existing Ruth on the Move first, then install again.

**The numbers are slightly different from my other app**
If more than one app records steps (for example your phone *and* a fitness band), Health Connect
combines them, using the app you put first. To choose: open **Health Connect → Data and access →
Steps → App sources** (sometimes called **App priority**) and move your favourite app to the top.

**Steps are not updating**
Open your step app for a moment so it saves its latest steps to Health Connect. Then return to
Ruth on the Move and tap **Refresh** at the top of the screen.

**Still stuck?**
Ask for help at <https://github.com/hagaybar/ruth-on-the-move/issues>.

---

<a id="hebrew"></a>

## עברית

<div dir="rtl">

# מדריך התקנה – רות בתנועה

המדריך הזה מסביר, צעד אחר צעד, איך להתקין את **רות בתנועה** בטלפון אנדרואיד. זה לוקח בערך 10 דקות,
ולא צריך שום ידע טכני.

> **הערה על שמות התפריטים:** כל יצרן טלפונים קורא לתפריטים קצת אחרת. אם כפתור מסוים לא נמצא בדיוק במקום
> שכתוב כאן, כדאי לחפש משהו עם שם דומה, או להשתמש בתיבת החיפוש שבראש **הגדרות** הטלפון.

---

### 1. לפני שמתחילים

צריך שני דברים:

1. **טלפון עם אנדרואיד 9 ומעלה.**
   כדי לבדוק: לפתוח **הגדרות ← אודות הטלפון** (בחלק מהטלפונים: **הגדרות ← מערכת ← אודות הטלפון**)
   ולחפש את **גרסת Android**.

2. **אפליקציה שכבר סופרת צעדים ומשתפת אותם עם Health Connect.**
   רות בתנועה לא סופרת צעדים בעצמה. היא מציגה את הצעדים שאפליקציה אחרת רושמת – למשל Google Fit,
   Samsung Health, Fitbit, אפליקציית הכושר של יצרן הטלפון או האפליקציה של צמיד הכושר.
   האפליקציות האלה מעבירות את הצעדים דרך **Health Connect** – "מרכז הבריאות" המשותף של אנדרואיד בטלפון.

   **איך לבדוק שאפליקציית הצעדים משתפת עם Health Connect:**

   - לפתוח את **Health Connect** (בשלב 4 כתוב איפה למצוא אותו).
   - להקיש על **הרשאות לאפליקציות** (בטלפונים חדשים: **נתונים וגישה**).
   - להקיש על **צעדים**. אפליקציית הצעדים אמורה להופיע ברשימה תחת **מורשות לכתוב** (או משהו דומה).

   **אם היא לא מופיעה, יש להפעיל את השיתוף מתוך אפליקציית הצעדים:**

   - **Google Fit:** פרופיל ← הגדרות (סמל גלגל השיניים) ← **סנכרון עם Health Connect** ← להפעיל.
   - **Samsung Health:** תפריט ☰ או ⋮ ← **הגדרות** ← **Health Connect** ← לאשר שיתוף צעדים.
   - **אפליקציות אחרות:** לחפש בהגדרות האפליקציה את "Health Connect".

---

### 2. הורדת האפליקציה

האפליקציה לא נמצאת ב-Google Play. מורידים את קובץ ההתקנה שלה (שנקרא **APK**) ישירות מדף הפרויקט.

1. בטלפון, לפתוח את **Chrome** ולהיכנס לכתובת:
   **<https://github.com/hagaybar/ruth-on-the-move/releases/latest>**
2. לגלול למטה עד לחלק שנקרא **Assets**. אם רואים רק כמה שורות, יש להקיש על **Assets** כדי לפתוח אותו.
3. להקיש על הקובץ ששמו נגמר ב-**apk.** – למשל `RuthOnTheMove-1.0.0.apk`.
4. ייתכן ש-Chrome יזהיר: **"הקובץ עלול להזיק"**. יש להקיש על **להוריד בכל זאת**.

   *למה מופיעה האזהרה?* Chrome מציג אותה לגבי **כל** אפליקציה שלא מגיעה מ-Google Play.
   זה לא אומר שמשהו לא בסדר באפליקציה הזו.

5. לחכות שההורדה תסתיים. תופיע הודעה בתחתית המסך.

---

### 3. התקנת האפליקציה

1. להקיש על **פתיחה** בהודעת ההורדה. (אם ההודעה נעלמה: לפתוח את אפליקציית **Files** או **הקבצים שלי**
   בסמסונג, להיכנס ל**הורדות**, ולהקיש על קובץ ה-apk.)
2. בפעם הראשונה אנדרואיד יכתוב משהו כמו **"מטעמי אבטחה, הטלפון לא מורשה להתקין אפליקציות לא מוכרות
   מהמקור הזה"**. זה רגיל.
3. להקיש על **הגדרות**.
4. להפעיל את **התרת התקנה מהמקור הזה**.
   ההרשאה ניתנת **רק לאפליקציה שבה השתמשת להורדה** (Chrome או Files) – לא לטלפון כולו.
5. להקיש על **חץ החזרה**. חוזרים למסך ההתקנה.
6. להקיש על **התקנה**.
7. ייתכן ש-**Google Play Protect** יציג הודעה כמו **"אפליקציה לא בטוחה נחסמה"** או יציע **לסרוק את
   האפליקציה**. זה קורה רק מפני ש-Google לא מכירה את האפליקציה – כי היא לא נמצאת ב-Google Play.
   - אם מופיע **סריקת האפליקציה** – להקיש עליו, ובסיום הסריקה להקיש על **התקנה**.
   - אם מופיע **אפליקציה לא בטוחה נחסמה** – להקיש על **פרטים נוספים ← להתקין בכל זאת**.
8. כשמופיע **האפליקציה הותקנה**, אפשר להקיש על **פתיחה** – או על **סיום**, ולמצוא את **רות בתנועה**
   ברשימת האפליקציות.

**ליתר ביטחון, כדאי לכבות עכשיו את ההרשאה:**
לפתוח **הגדרות ← אפליקציות ← Chrome** (או Files) ← **התקנת אפליקציות לא מוכרות** ← לכבות את
**התרת התקנה מהמקור הזה**. (בחלק מהטלפונים זה נמצא תחת **הגדרות ← אפליקציות ← גישה מיוחדת ←
התקנת אפליקציות לא מוכרות**.) אפשר להפעיל אותה שוב כשמתקינים עדכון.

---

### 4. Health Connect

- **אנדרואיד 14 ומעלה:** Health Connect כבר מובנה בטלפון. ברוב הטלפונים הוא נמצא ב**הגדרות ← אבטחה
  ופרטיות ← פרטיות ← Health Connect**, או שאפשר להקליד **Health Connect** בתיבת החיפוש שבראש ההגדרות.
- **אנדרואיד 9 עד 13:** Health Connect היא אפליקציה נפרדת וחינמית. אם היא חסרה, רות בתנועה תציג כפתור
  **להורדת Health Connect**. יש להקיש עליו, להתקין את Health Connect מחנות Play, ואז לחזור לרות בתנועה.

---

### 5. הפעם הראשונה שפותחים את האפליקציה

1. לפתוח את **רות בתנועה**. יופיע המסך **אישור גישה לצעדים**.
2. להקיש על **אישור**. נפתח מסך ההרשאות של Health Connect.
3. להפעיל את **צעדים**.
4. אם מופיע גם **גישה לנתוני עבר** (או "קריאת היסטוריה"), כדאי להפעיל גם אותו. בלעדיו האפליקציה יכולה
   להציג רק את כ-30 הימים האחרונים.
5. להקיש על **אישור** (או **התרה**).
6. הצעדים מופיעים. זהו!

**אם בטעות הקשת "לא לאשר":** אחרי שני סירובים, Health Connect מפסיק לשאול. כדי לתקן:

1. ברות בתנועה, להקיש על **פתיחת ההגדרות של Health Connect**.
2. למצוא את **רות בתנועה** ברשימת האפליקציות.
3. להפעיל את **צעדים** (וגם **גישה לנתוני עבר**, אם מופיע).
4. לחזור לרות בתנועה.

---

### 6. "עדיין לא נמצאו צעדים"

ההודעה הזו אומרת שב-Health Connect אין צעדים ליום הזה. בדרך כלל זה כי האפליקציה שסופרת את הצעדים עוד
לא משתפת אותם עם Health Connect.

מה עושים:

1. לוודא שאפליקציית הצעדים אכן סופרת צעדים (לפתוח אותה ולבדוק).
2. לוודא שמותר לה לשתף עם Health Connect – ראו שלב 1.
3. ללכת קצת, לפתוח את אפליקציית הצעדים כדי שתשמור את הצעדים החדשים, ואז לחזור לרות בתנועה ולהקיש על
   **רענון** בראש המסך.

---

### 7. עדכון לגרסה חדשה

1. להוריד את קובץ ה-apk החדש מאותו דף:
   <https://github.com/hagaybar/ruth-on-the-move/releases/latest>
2. להתקין אותו באותה דרך, **מעל** האפליקציה הקיימת. אין צורך להסיר אותה קודם. היעד והצבעים נשמרים.
3. אם צריך, להפעיל לרגע שוב את **התקנת אפליקציות לא מוכרות** עבור Chrome או Files – ולכבות אחר כך.

### 8. הסרת האפליקציה

ללחוץ לחיצה ארוכה על הסמל של **רות בתנועה** ← **הסרת התקנה** (או **פרטי האפליקציה ← הסרת התקנה**).
פעולה זו מוחקת את האפליקציה ואת ההגדרות שלה. הצעדים עצמם נשארים ב-Health Connect ובאפליקציית הצעדים.

---

### 9. אם משהו לא עובד

**"האפליקציה לא הותקנה" או "מתנגשת עם חבילה קיימת"**
בטלפון כבר יש עותק אחר של האפליקציה (למשל גרסת ניסיון). יש להסיר קודם את רות בתנועה הקיימת, ואז להתקין שוב.

**המספרים קצת שונים מהאפליקציה האחרת**
אם יותר מאפליקציה אחת רושמת צעדים (למשל הטלפון *וגם* צמיד כושר), Health Connect משלב ביניהן לפי
האפליקציה שהוגדרה ראשונה. כדי לבחור: לפתוח **Health Connect ← נתונים וגישה ← צעדים ← מקורות
האפליקציות** (לפעמים נקרא **עדיפות אפליקציות**) ולהעביר את האפליקציה המועדפת לראש הרשימה.

**הצעדים לא מתעדכנים**
לפתוח לרגע את אפליקציית הצעדים כדי שתשמור את הצעדים האחרונים ב-Health Connect. אחר כך לחזור לרות
בתנועה ולהקיש על **רענון** בראש המסך.

**עדיין לא מסתדר?**
אפשר לבקש עזרה בכתובת <https://github.com/hagaybar/ruth-on-the-move/issues>.

</div>
