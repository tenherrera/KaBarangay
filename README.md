# KaBarangay Information Mobile App

A mobile application designed to streamline barangay-level information management and community services.
Residents can easily view announcements, request documents, track request, and contact barangay officials,

---

## Project Structure

```
KaBarangay/
│
├── app/
│   ├── manifests/
│   │   └── AndroidManifest.xml
│   │
│   ├── kotlin+java/
│   │   └── com/example/kabarangay/
│   │       ├── MainActivity.kt
│   │       │
│   │       ├── ui/
│   │       │   ├── adapters/
│   │       │   │   ├── AnnouncementAdapter.kt
│   │       │   │   └── BarangayOfficialsAdapter.kt
│   │       │   │
│   │       │   ├── data/
│   │       │   │   ├── Announcement.kt
│   │       │   │   └── BarangayOfficials.kt
│   │       │   │
│   │       │   └── home/
│   │       │       ├── HomeFragment.kt
│   │       │       ├── AnnouncementsFragment.kt
│   │       │       ├── OfficialsFragment.kt
│   │       │       ├── RequestDocumentFragment.kt
│   │       │       ├── RequestStatusFragment.kt
│   │       │       ├── SettingsFragment.kt
│   │       │       └── LoginFragment.kt
│   │
│   ├── res/
│   │   ├── drawable/                 # Icons, shapes, and background assets
│   │   ├── layout/                   # XML layouts for UI screens and components
│   │   ├── menu/                     # Bottom navigation menu
│   │   ├── navigation/               # Navigation graph (nav_graph.xml)
│   │   ├── values/                   # Colors, strings, styles, and themes
│   │   └── mipmap*/                  # App launcher icons
│   │
│   └── build.gradle                  # App-level Gradle configuration
│
├── build.gradle                      # Project-level Gradle configuration
├── proguard-rules.pro                # Code obfuscation rules
└── .gitignore                        # Ignored files for Git

```


---

## Key Components

| Component | Description |
|------------|-------------|
| **Activities & Fragments** | Each screen is modularized into Fragments (e.g., `HomeFragment`, `OfficialsFragment` ,etc.) for reusability under `MainActivity`. |
| **Adapters** | Custom `RecyclerView` adapters for dynamic lists (e.g., Announcements, Barangay Officials). |
| **Layouts** | XML files in `res/layout` defining UI appearance and Material Design structure. |
| **Drawables** | Backgrounds, icons, shapes, and image resources for UI styling. |
| **Values** | Centralized resources such as colors, dimensions, strings, and themes. |
| **Data Models** | Kotlin data classes representing entities like `Announcement` and `BarangayOfficials`. |
| **Material Design 3** | UI follows Google’s Material Design 3 for a modern look and feel. |

---

## Current Features

**Module**
- Login and registration screens
- View barangay announcements
- Browse barangay officials with contact details
- Submit document requests (e.g., clearance, residency)
- View document request status
- Home dashboard with quick actions


---


## Tools & Technologies

- **Language:** Kotlin  
- **IDE:** Android Studio (Giraffe / Jellyfish or newer)  
- **UI Framework:** Material Design 3  
- **Architecture:** Activity-based modular structure  
- **Minimum SDK:** 24 (Android 7.0 Nougat)  
- **Target SDK:** 34  
- **Libraries Used:**
  - `com.google.android.material:material`
  - AndroidX Components
  - Kotlin Android Extensions

---

## Running the App

1. **Clone the repository**
   ```bash
   git clone https://github.com/Auxile01/KaBarangayApp.git

2. **Open in Android Studio**

      File → Open → Select the KaBarangay folder

3. Sync Gradle

      Android Studio will automatically download dependencies.

4. Run the app

      Click Run app or press Shift + F10.
(You can use either an emulator or a physical device.)


---

## Notes

- Ensure the device/emulator has an active internet connection (for upcoming data sync features).
- View runtime logs using Logcat (shortcut: Alt + 6 → Filter by “Error”).
- Gradle and Kotlin versions must match your Android Studio setup.


---

## Version History

| Version | Date | Changes |
|--------:|:-----|:--------|
| **1.0.0** | 2025-10-15 | Initial Build — Resident Module (Login, Registration, Home, Document Request, Officials, Track Request) |
| **1.1.0 (WIP)** | — | Upcoming (TBD) |

---

## Developer

- Developer: Group 8 - Sam Joseph Magtiza, Alex Resurreccion, Christenne Jsele Herrera, Jason Bryan Tan
- Institution: Mapúa Malayan Digital College (MMDC)
- Program: BS Information Technology
  
---
