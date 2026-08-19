# Kindred 🔥

> *Find your people. Right where you are.*

**Kindred** is a location-aware social Android app that surfaces real-time "hotspots" — active zones where people nearby have gathered. Open the map, see who's around, enter a hotspot based on your interests, and start talking — anonymously at first, with the option to reveal yourself when trust is built.

---

## 🎯 The Problem

One in three adults feel chronically lonely — not because people aren't around them, but because modern life has made it harder than ever to actually *connect* with the people nearby. Kindred is built to fix that.

### Core Philosophy

- **Proximity creates context.** The best conversations start with a shared "we're both here right now."
- **Anonymity removes pressure.** You're not judged by your photo. You show up as a vibe, a mood, an interest.
- **The goal is real life.** Every digital connection is a stepping stone to an actual human interaction.

This is not a dating app. It is not social media. It is a bridge — between the loneliness of looking at your phone and the aliveness of being with people who get you.

---

## 🧑‍💻 Who This Is For

- College students in a new city who know nobody yet
- Remote workers who've lost their social circle
- People who've moved somewhere new and want to find their people
- Anyone who's sat in a café, park, or gym and thought *"I wish I knew someone like me here"*

---

## ✨ Features

### Implemented (Phase 1 — In Progress)

#### 🗺️ Map & Hotspots
- **Live hotspot map** — Google Maps overlay showing active hotspots nearby with bubble size reflecting activity level
- **Hotspot creation** — Pick a location on the map, set a radius, name it, pick an interest category, set an expiry
- **Interest categories** — Music · Gaming · Gym · Books · Food · Travel · Work · Just Talk · Nightlife
- **Location gating** — GPS verifies you are physically inside a hotspot before you can join
- **Hotspot types** — Permanent (a café, a park) vs Temporary (a flash gathering, a study session)
- **Geofencing** — Android Geofencing API with BroadcastReceiver for ENTER/EXIT transitions

#### 🎭 Anonymous Identity
- **Anon-first profile** — No name, no face; you get a random animal avatar + colour on join
- **Mood check-in** — Pick a vibe when entering a hotspot: Chill · Deep Talk · Hype · Vent · Explore
- **Anonymous display name** — Auto-generated (e.g. "Amber Wolf", "Quiet Penguin") — unique per hotspot session

#### 💬 Group Chat
- **Geofenced group chat** — Text chat per hotspot with real-time Firestore listeners
- **Image sharing** — Share photos via Cloudinary (free tier) + Coil display
- **Typing indicators** — Live "someone is typing…" state via Firestore presence with debouncing
- **Sent/delivered checkmarks** — Visual message status indicators
- **Date headers** — Smart formatting: Today, Yesterday, weekday names, full dates
- **Linkified text** — Auto-detect and make URLs clickable
- **Copy/paste support** — SelectionContainer for message text
- **Offline message cache** — Last 50 messages cached locally via Room for instant re-entry

#### 🔐 Authentication
- **Phone number auth** — Firebase OTP sign-in
- **Google Sign-In** — One-tap OAuth via Firebase Auth

### Planned

#### 📅 Events & Meetups (Day 23–24)
- IRL event creation inside hotspots with Google Places API
- RSVP flow with anonymous avatars
- Push notification reminders via FCM
- Calendar integration

#### 🔔 Push Notifications (Day 25)
- Hotspot activity nearby
- New messages in joined hotspots
- Event reminders

### Future Phases

#### Phase 2 — Backend, Real-time & Safety (Days 26–45)
- **Ktor REST API** with PostgreSQL + PostGIS for geospatial queries
- **WebRTC voice/video** rooms inside hotspots
- **Spark matching** — Mutual opt-in to unlock private DMs
- **Trust & safety** — Trust score, safe meet protocol, report/block system

#### Phase 3 — Polish & Cross-Platform (Days 46–50+)
- Night mode / SOS Talk rooms
- Kotlin Multiplatform Mobile (KMM) for iOS
- Venue web dashboard

---

## 🏗️ Architecture

### Pattern: MVI + Clean Architecture

Kindred uses **MVI (Model–View–Intent)** with strict **Clean Architecture** layer separation. This pattern is chosen specifically because the app has multiple concurrent real-time data sources — Firestore listeners, GPS callbacks, Room database flows — that must never produce inconsistent UI state.

The domain layer contains **zero Android imports** — it is pure Kotlin, making it portable to KMM.

```
app/src/main/java/com/example/kindred/
├── ui/              ← Jetpack Compose screens (MapScreen, ChatScreen, etc.)
├── presentation/    ← ViewModels (Orbit MVI), UiState, Intent, SideEffect
├── domain/          ← Repository interfaces, Domain models, Use Cases (pure Kotlin)
├── data/
│   ├── remote/      ← Firestore data sources, Cloudinary upload
│   ├── local/       ← Room entities, DAOs, KindredDatabase
│   ├── repository/  ← Repository implementations
│   └── mapper/      ← Firestore ↔ Domain ↔ Room mappers
├── platform/        ← Android-only: Geofencing, Location, Notifications
├── di/              ← Hilt modules (Firebase, Database, Location, Repository)
├── constants/       ← App-wide constants
└── util/            ← Utilities (GeoHashUtil)
```

### MVI Data Flow

```
User Action  (tap · swipe · type · GPS enters geofence)
      ↓
 Intent  (sealed class — e.g. SendMessage · JoinHotspot)
      ↓
 ViewModel.reduce(intent)   ←── Firestore realtime listener (Flow)
      ↓                     ←── GPS / Geofence broadcast
 Single UiState             ←── Room offline cache (Flow)
 (one data class)
      ↓
 Compose recompose  (UI is a pure function of UiState)
      ↓
 SideEffect channel  (one-shot events: Navigate · ShowToast · ScrollToBottom)
```

### Offline-First Chat Architecture

```
User opens a chat they've visited before:

    IMMEDIATELY (<10ms)
    ┌────────────────────────────────────────┐
    │  Room Cache → Flow emits cached msgs   │
    │  → UI shows messages instantly         │
    └────────────────────────────────────────┘
    
    SHORTLY AFTER (100-500ms)
    ┌────────────────────────────────────────┐
    │  Firestore listener fires              │
    │  → Fresh messages from server          │
    │  → Update Room cache                   │
    │  → UI seamlessly updates               │
    └────────────────────────────────────────┘
```

Implemented using `channelFlow` with Room as the single source of truth. Firestore writes to Room in the background, and Room streams to the UI.

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin |
| **UI** | Jetpack Compose + Material 3 |
| **Architecture** | MVI + Clean Architecture |
| **MVI Library** | Orbit MVI |
| **Navigation** | Compose Navigation |
| **Dependency Injection** | Hilt + KSP |
| **Async** | Kotlin Coroutines + Flow |
| **Maps** | Maps SDK for Android + Maps Compose |
| **Local Database** | Room |
| **Preferences** | DataStore |
| **Image Loading** | Coil (Compose) |
| **Image Hosting** | Cloudinary (free tier, unsigned uploads) |
| **Realtime Chat** | Firebase Firestore (realtime listeners) |
| **Authentication** | Firebase Auth (Phone OTP + Google Sign-In) |
| **Push Notifications** | Firebase Cloud Messaging (FCM) |
| **Geofencing** | Android Geofencing API |
| **Location** | FusedLocationProviderClient |
| **Geohashing** | GeoFire (geofirestore-android) |
| **HTTP Client** | OkHttp (Cloudinary uploads) |
| **Background Work** | WorkManager + HiltWorker |

---

## 📁 Project Structure

```
Kindred/
├── app/
│   └── src/main/java/com/example/kindred/
│       ├── KindredApp.kt                    ← @HiltAndroidApp Application class
│       ├── MainActivity.kt                  ← Single Activity entry point
│       ├── ui/
│       │   ├── KindredNavGraph.kt           ← Compose Navigation routes
│       │   ├── auth/PhoneAuthScreen.kt
│       │   ├── map/MapScreen.kt             ← Google Maps with hotspot markers
│       │   ├── hotspot/
│       │   │   ├── CreateHotspotScreen.kt   ← Hotspot creation wizard
│       │   │   ├── PickLocationScreen.kt    ← Map-based location picker
│       │   │   └── MoodPickerBottomSheet.kt
│       │   ├── chat/ChatScreen.kt           ← Real-time chat with images
│       │   ├── event/                       ← (Planned)
│       │   ├── profile/                     ← (Planned)
│       │   └── theme/                       ← Material 3 theming
│       ├── presentation/
│       │   ├── auth/                        ← AuthViewModel + MVI state
│       │   ├── map/                         ← MapViewModel + MVI state
│       │   ├── hotspot/                     ← CreateHotspotViewModel + MVI state
│       │   ├── chat/                        ← ChatViewModel + MVI state
│       │   └── event/                       ← (Planned)
│       ├── domain/
│       │   ├── model/                       ← Hotspot, Message, AnonProfile, Event, User
│       │   ├── repository/                  ← AuthRepo, ChatRepo, HotspotRepo, EventRepo
│       │   └── usecase/                     ← GetNearbyHotspots, AnonIdentityGenerator
│       ├── data/
│       │   ├── remote/                      ← FirestoreChat/Hotspot/Event/Auth DataSources
│       │   │   ├── CloudinaryImageDataSource.kt
│       │   │   └── model/                   ← FirestoreMessage, FirestoreHotspot, etc.
│       │   ├── local/                       ← Room: MessageEntity, HotspotEntity, DAOs
│       │   ├── repository/                  ← Auth/Chat/Hotspot/Event RepositoryImpl
│       │   └── mapper/                      ← Message/Hotspot/Event/User/Member mappers
│       ├── platform/
│       │   ├── geofence/                    ← GeofenceManager, BroadcastReceiver, Worker
│       │   ├── location/                    ← Location tracking service
│       │   └── notification/                ← (Planned)
│       ├── di/                              ← Hilt modules (Firebase, Database, Location, Repository)
│       ├── constants/
│       └── util/GeoHashUtil.kt
├── docs/                                    ← Architecture guides & daily build plan
│   ├── README.md                            ← Full project vision & roadmap
│   ├── kindred_phase1_daily_plan.md         ← 25-day implementation plan
│   ├── 04_firebase_complete_guide.md
│   ├── 05_maps_location_geofencing.md
│   └── 06_local_storage_and_background_work.md
└── gradle/                                  ← Version catalog (libs.versions.toml)
```

---

## 📊 Firestore Data Model

```
/hotspots/{hotspotId}
  - name: String
  - category: String              // "music" | "gaming" | "gym" | "books" | ...
  - createdBy: String             // Firebase UID
  - center: GeoPoint
  - geohash: String               // For proximity queries
  - radiusMeters: Int
  - expiresAt: Timestamp
  - memberCount: Int
  - type: String                  // "permanent" | "temporary"

/hotspots/{hotspotId}/messages/{messageId}
  - text: String
  - imageUrl: String?             // Cloudinary secure_url
  - anonymousId: String
  - anonDisplayName: String
  - timestamp: Timestamp

/hotspots/{hotspotId}/members/{uid}
  - anonymousId: String
  - anonDisplayName: String
  - mood: String
  - joinedAt: Timestamp
  - isTyping: Boolean

/hotspots/{hotspotId}/events/{eventId}
  - title: String
  - time: Timestamp
  - venueId: String               // Google Places ID
  - venueName: String
  - rsvpList: List<String>        // anonymousIds

/users/{uid}
  - trustScore: Int
  - createdAt: Timestamp
  - activeHotspotId: String?
```

---

## 🚀 Getting Started

### Prerequisites

- Android Studio (latest stable)
- JDK 11+
- A physical Android device or emulator (API 24+)
- Google Maps API key
- Firebase project with Firestore, Auth, and FCM enabled
- Cloudinary account (free tier)

### Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/kindred.git
   cd kindred
   ```

2. **Add your Google Maps API key** to `local.properties`:
   ```properties
   MAPS_API_KEY=your_google_maps_api_key_here
   ```

3. **Add your Firebase config:**
   - Download `google-services.json` from the [Firebase Console](https://console.firebase.google.com/)
   - Place it in `app/google-services.json`

4. **Configure Cloudinary:**
   - Create a free account at [Cloudinary](https://cloudinary.com/)
   - Create an unsigned upload preset
   - Update `CloudinaryImageDataSource.kt` with your cloud name and upload preset

5. **Build and run:**
   ```bash
   ./gradlew assembleDebug
   ```

---

## 📅 Build Progress

| Day | Focus | Status |
|-----|-------|--------|
| 1–2 | Project setup, Hilt DI, module structure | ✅ Complete |
| 3–4 | Firebase Auth (Phone OTP + Google Sign-In) | ✅ Complete |
| 5–7 | Google Maps, live location, marker rendering | ✅ Complete |
| 8–9 | Firestore data model, security rules | ✅ Complete |
| 10–11 | Hotspot discovery via Geohash proximity | ✅ Complete |
| 12–13 | Hotspot creation UI (radius, category, expiry) | ✅ Complete |
| 14–15 | Geofencing API (register fences, ENTER/EXIT) | ✅ Complete |
| 16–17 | FusedLocationProvider, battery-optimised tracking | ✅ Complete |
| 18–20 | Anonymous profile, mood picker, real-time chat | ✅ Complete |
| 21 | Image sharing (Cloudinary + Coil) | ✅ Complete |
| 22 | Room offline cache, offline-first architecture | ✅ Complete |
| 23–24 | Events & Meetups | 🔲 In Progress |
| 25 | FCM push notifications, polish | 🔲 Not Started |

---

## 📄 License

This project is for educational and portfolio purposes.

---

*Built with the conviction that technology should bring people closer — not just online, but in real life.*
