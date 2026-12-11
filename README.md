# cyme_Android_Code — KSEB UtilityNet App

Android app for **KSEB (Kerala State Electricity Board)** network survey, GIS and network analysis, built by Trident TechLabs.
It shows the electrical network (feeders, sections, poles, transformers and other devices) on a map, runs load-flow studies,
manages SXST scenarios and work measurement, and uploads SLD documents to the KSEB DMS.

| | |
|---|---|
| Package | `com.techlabs.apdcl` |
| Language | Java 17 |
| Min / target SDK | 26 / 37 |
| Build | Gradle (Android Studio) |
| Backend | KSEB API gateway `https://hris.kseb.in/ipdstest/api/ipds/gis/` |

## Features

- **KSEB SSO login** (OpenID Connect via AppAuth, in an in-app web view), with automatic token refresh.
- **Map module** (osmdroid + OSMBonusPack KML): feeders, sections, poles and devices with tap-to-view details
  (pole number, pole type, asset ID, cut point, feeder name, pole structure).
- **Network analysis**: load flow, abnormal conditions, feeder loading and summary reports, exported as PDF (iText) and Excel (Apache POI).
  The "Prepared By" line shows the logged-in HRIS user.
- **SXST scenarios and work measurement**: scenario list, finalize, labour and material lists.
- **SLD upload to DMS**: upload SLD images per work ID, linked to a DMS request number; view and delete uploaded
  documents by document ID or by whole request.
- **New connection** and **tree view** modules.
- **In-app update**: Firebase Remote Config tells installed apps when a newer version is available.
- Firebase Crashlytics, Analytics and Performance Monitoring.

## Project structure

```
app/src/main/java/com/techlabs/apdcl/
├── DataBase/      Room database (offline data)
├── Level/         level / hierarchy helpers
├── Utils/         PrefManager, AppUpdateChecker, DayNightTheme, sso/ (KSEBSsoManager, config)
├── adapters/      RecyclerView adapters
├── models/        Gson response models (models/sxst for SXST and DMS)
├── retrofit/      RetrofitClient (base URL, gateway headers, SSO 401 refresh), ApiInterface
└── view/
    ├── activity/      SplashScreen, LoginActivity, KSEBSsoWebViewActivity, ModuleSelectActivity,
    │                  MapActivity, Reports, SXSTListActivity, WorkMeasurementActivity, Profile, ...
    ├── fragment/
    ├── sxst/          SXST dialogs (e.g. SldUploadDialog)
    ├── newConnection/
    └── LayerInfo/
treelib/           local library module used by the tree view
```

## Setup

1. Install **Android Studio** (recent stable) with JDK 17 and Android SDK 37.
2. Clone the repository and open the project root in Android Studio.
3. Add these keys to `local.properties` in the project root (ask the team lead for the values; **never commit them**):

   ```properties
   sdk.dir=<path to your Android SDK>
   kseb.gateway.apiKey=<KSEB gateway API key>
   kseb.gis.userId=<GIS service user ID>
   kseb.gis.password=<GIS service user password>
   ```

   They are compiled into `BuildConfig` (`KSEB_GATEWAY_API_KEY`, `KSEB_GIS_USER_ID`, `KSEB_GIS_PASSWORD`).
   If the GIS user ID and password are empty, the app shows the manual login form after SSO.
4. Make sure `app/google-services.json` is the one for the Firebase project **Kerala** (`phone-auth-60c03`).
5. Sync Gradle and run the `app` configuration on a device or emulator.

## Login flow

1. `SplashScreen` → `LoginActivity`.
2. The app refreshes the stored KSEB SSO token; if there is none, it opens the **KSEB SSO Login** web view
   (HRIS employee code + SSO password).
3. After SSO, the app logs in to `AdminPanel/user/login/` with the GIS service user from `local.properties`.
4. Every gateway request carries `x-api-key` and the SSO `Authorization: Bearer` token. On a 401 the app
   refreshes the SSO token once and retries (`RetrofitClient` authenticator).

> **Known issue:** the server allows only one active session per GIS user. Because all installs share the same
> GIS service user, a second device gets *"User is already logged in on another session. Please logout first."*
> until the first session logs out or the backend clears it.

## Build and release

- Debug: run from Android Studio. Debug builds log full HTTP bodies (OkHttp `BODY` logging).
- Release: **Build → Generate Signed App Bundle / APK** or the `assembleRelease` task. The release build is signed
  with the TechLabs keystore configured in `app/build.gradle`. All updates must use the **same keystore**,
  or Android will not install them over the existing app.
- Output: `app/release/` (e.g. `NA_App_<version>.apk`).

### Versioning and in-app update

1. Increase `versionCode` (must be higher than the installed one) and `versionName` in `app/build.gradle`.
2. Build the signed release APK and host it at a direct, unauthenticated download URL.
3. In Firebase console → **Remote Config** (project `phone-auth-60c03`), update and publish:

   | Key | Meaning |
   |---|---|
   | `latest_version_code` | newest `versionCode` |
   | `latest_version_name` | text shown to users, e.g. `2.5` |
   | `apk_url` | direct download link of the APK |
   | `force_update` | `true` hides the **Later** button |
   | `release_notes` | optional text shown in the dialog |

Installed apps check this on every screen resume (`AppUpdateChecker`, called from `DayNightTheme`), download the APK
with `DownloadManager`, and open the Android installer (the user must allow "Install unknown apps" once).

## Main APIs (relative to the gateway base URL)

| Area | Endpoint |
|---|---|
| Login / logout | `AdminPanel/user/login/`, `AdminPanel/user/logout/` |
| Employee seats | employee details by HRIS code (Profile) |
| DMS request number | `AdminPanel/user/getRequestNumber/` |
| SLD upload | `SXST/upload_sld/` |
| Uploaded documents | `SXST/get_uploaded_documents/?workid=` |
| Delete documents | `SXST/dms_document_deletion/` (`flag`: `file` + `document_ids`, or `request` + `request_numbers`) |
| View document | `RequestManager/DownloadDocument?...` |

See `retrofit/ApiInterface.java` for the full list.

## Pending on the backend

- `RequestManager/DownloadDocument` through the gateway returns 400 (HttpMessageConverter); it should proxy the file as `byte[]`.
- `get_uploaded_documents` still lists files after they are deleted from DMS.
- One-session rule for the shared GIS service user (see Known issue).
- `AdminPanel/user/logout/` answers "Invalid token" for the access token; confirm which token it expects.
- Hosting location for the release APK (`apk_url`).

## Security notes

- Never commit `local.properties`, keystore files or passwords.
- When sharing logs, remove `x-api-key`, `x-na-token`, `Authorization` and any JWT lines.
