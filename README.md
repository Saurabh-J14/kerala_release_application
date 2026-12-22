# KSEB UtilityNet App

Android app for **KSEB (Kerala State Electricity Board)** network survey, GIS and network analysis, built by Trident TechLabs.
It shows the electrical network (feeders, sections, poles, transformers and other devices) on a map, runs load-flow studies,
manages SXST scenarios and work measurement, and uploads SLD documents to the KSEB DMS.

| | |
|---|---|
| Language | Java 17 |
| Min / target SDK | 26 / 37 |
| Build | Gradle (Android Studio) |

## Features

- **KSEB SSO login** (OpenID Connect via AppAuth, in an in-app web view), with automatic token refresh.
- **Map module** (osmdroid + OSMBonusPack KML): feeders, sections, poles and devices with tap-to-view details
  (pole number, pole type, asset ID, cut point, feeder name, pole structure).
- **Network analysis**: load flow, abnormal conditions, feeder loading and summary reports, exported as PDF (iText) and Excel (Apache POI).
  The "Prepared By" line shows the logged-in HRIS user.
- **Samagra scenarios and work measurement**: Samagra and Orumanet lists, create and edit scenarios, load flow
  before and after changes, finalize, augmentation, labour and material lists.
- **SLD upload to DMS**: upload SLD images per work ID, linked to a DMS request number; view and delete uploaded
  documents by document ID or by whole request, and download them to `Documents/DMS File` on the phone.
- **New connection** module.
- **In-app update**: Firebase Remote Config tells installed apps when a newer version is available.
- Firebase Crashlytics, Analytics and Performance Monitoring.

## Modules

After login, the **Select Module** screen offers two modules:

| Module | Opens | Use |
|---|---|---|
| **View** | Dashboard, Network and Profile tabs | Pick a database and feeders, then see them on the map and run analysis |
| **Samagra** | Work Measurement | Pick a work ID, then open its scenarios with **Load Study** |

### Opened from the Orumanet app

Another app can also open this app directly for one application ID, in one of three modes:

| Mode | What the user can do |
|---|---|
| **Create** | Create a new scenario file for the application; the map opens at the consumer's location |
| **Edit** | Edit, delete and finalize scenarios, and upload or delete SLD documents |
| **View** | View and analysis only: no editing, deleting or finalizing |

The user must already be signed in to KSEB SSO on the phone.

### Scenario workflow

1. Create or open a scenario.
2. Run the **Before** load flow. When it is already done for the file, the menu shows only **After**.
3. Edit the network: move nodes, draw lines, change device values, delete sections. Moved nodes are saved only with
   **Node Update**; pressing BACK before that shows an "Unsaved Changes" warning.
4. Run the **After** load flow and check the feasibility result.
5. Choose **Finalize** to finish, or **Augmentation** to create another scenario file. Work Measurement does not
   offer these two in the result; finalize there from the scenario list.

## Project structure

```
app/src/main/java/com/techlabs/apdcl/
├── DataBase/      Room database (offline data)
├── Utils/         PrefManager, AppUpdateChecker, DayNightTheme, sso/ (KSEBSsoManager, config)
├── adapters/      RecyclerView adapters
├── models/        Gson response models (models/sxst for SXST and DMS)
├── retrofit/      network client and API definitions
└── view/
    ├── activity/      SplashScreen, LoginActivity, KSEBSsoWebViewActivity, ModuleSelectActivity,
    │                  MapActivity, Reports, SXSTListActivity, WorkMeasurementActivity, Profile, ...
    ├── fragment/
    ├── sxst/          SXST dialogs (e.g. SldUploadDialog)
    ├── newConnection/
    └── LayerInfo/
treelib/           local library module for tree lists (used by Load Allocation)
```

## Setup

1. Install **Android Studio** (recent stable) with JDK 17 and Android SDK 37.
2. Clone the repository and open the project root in Android Studio.
3. Add these keys to `local.properties` in the project root (ask the team lead for the values; **never commit them**):

   ```properties
   sdk.dir=<path to your Android SDK>
   kseb.gateway.apiKey=<KSEB gateway API key>
   ```

   The key is compiled into `BuildConfig`. The old GIS service user ID and password are no longer used by the app.
4. Make sure `app/google-services.json` is the one for the team's Firebase project **Kerala**.
5. Sync Gradle and run the `app` configuration on a device or emulator.

## Login flow

1. `SplashScreen` → `LoginActivity`.
2. The app refreshes the stored KSEB SSO token; if there is none, it opens the **KSEB SSO Login** web view
   (HRIS employee code + SSO password).
3. After SSO, the app signs the same employee in to the GIS backend and opens **Select Module**.
   There is no separate GIS user ID or password form.
4. Expired tokens are refreshed automatically.
5. After 2 hours without activity the user is logged out. Opening the app from the Orumanet app counts as activity.

> If the server reports that the user already has an active session, the app shows *"User is already logged in"*.

## Build and release

- Debug: run from Android Studio. Debug builds log full HTTP bodies (OkHttp `BODY` logging).
- Release: **Build → Generate Signed App Bundle / APK** or the `assembleRelease` task. The release build is signed
  with the TechLabs keystore configured in `app/build.gradle`. All updates must use the **same keystore**,
  or Android will not install them over the existing app.
- Output: `app/release/` (e.g. `NA_App_<version>.apk`).

### Versioning and in-app update

1. Increase `versionCode` (must be higher than the installed one) and `versionName` in `app/build.gradle`.
2. Build the signed release APK and host it at a direct, unauthenticated download URL.
3. In Firebase console → **Remote Config** (project **Kerala**), update and publish:

   | Key | Meaning |
   |---|---|
   | `latest_version_code` | newest `versionCode` |
   | `latest_version_name` | text shown to users, e.g. `2.5` |
   | `apk_url` | direct download link of the APK |
   | `force_update` | `true` hides the **Later** button |
   | `release_notes` | optional text shown in the dialog |

Installed apps check this on every screen resume (`AppUpdateChecker`, called from `DayNightTheme`), download the APK
with `DownloadManager`, and open the Android installer (the user must allow "Install unknown apps" once).

## Pending on the backend

- Viewing an uploaded document through the gateway fails; the gateway has to pass the file through as binary.
- The uploaded-documents list still shows files after they are deleted from DMS.
- Server logout rejects the token the app sends; the backend has to confirm which token it expects.
- Hosting location for the release APK (`apk_url`).

## Security notes

- Never commit `local.properties`, keystore files or passwords.
- When sharing logs, remove API keys, tokens, `Authorization` headers and any JWTs.
