# Firebase Setup Guide — Grama-Yatri

## Step 1: Create a Firebase Project

1. Go to [https://console.firebase.google.com](https://console.firebase.google.com)
2. Click **Add project** → name it `grama-yatri`
3. Disable Google Analytics (not needed) → **Create project**

---

## Step 2: Register your Android App

1. In the Firebase console, click the **Android** icon
2. Enter package name: `com.gramayatri`
3. Enter nickname: `Grama Yatri`
4. Click **Register app**
5. **Download `google-services.json`**
6. Place it at: `d:\grama-yatri\app\google-services.json`

---

## Step 3: Enable Realtime Database

1. In the left sidebar, go to **Build → Realtime Database**
2. Click **Create Database**
3. Choose a region (e.g., `asia-southeast1`)
4. Start in **Test mode** (allows read/write for 30 days — fine for development)
5. Click **Enable**

---

## Step 4: Set Database Rules (for development)

In the Realtime Database console, go to the **Rules** tab and paste:

```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```

> **For production**, lock down writes to authenticated users.

---

## Step 5: Seed Sample Data

In the Realtime Database console, click the three-dot menu → **Import JSON**
and paste this JSON to seed a sample route:

```json
{
  "routes": {
    "route_001": {
      "name": "Dharwad → Hubli Express",
      "stops": {
        "stop_001": {
          "name": "Dharwad Bus Stand",
          "order": 0,
          "scheduled_departure": "07:00 AM",
          "avg_travel_time_to_next": 15
        },
        "stop_002": {
          "name": "SDM College",
          "order": 1,
          "scheduled_departure": "07:15 AM",
          "avg_travel_time_to_next": 20
        },
        "stop_003": {
          "name": "Unkal Cross",
          "order": 2,
          "scheduled_departure": "07:35 AM",
          "avg_travel_time_to_next": 10
        },
        "stop_004": {
          "name": "Hubli KSRTC Stand",
          "order": 3,
          "scheduled_departure": "07:45 AM",
          "avg_travel_time_to_next": 0
        }
      }
    },
    "route_002": {
      "name": "Gadag → Haveri Passenger",
      "stops": {
        "stop_001": {
          "name": "Gadag Bus Stand",
          "order": 0,
          "scheduled_departure": "08:00 AM",
          "avg_travel_time_to_next": 25
        },
        "stop_002": {
          "name": "Shirahatti",
          "order": 1,
          "scheduled_departure": "08:25 AM",
          "avg_travel_time_to_next": 20
        },
        "stop_003": {
          "name": "Haveri",
          "order": 2,
          "scheduled_departure": "08:45 AM",
          "avg_travel_time_to_next": 0
        }
      }
    }
  },
  "live_pings": {}
}
```

---

## Step 6: Build and Run

```bash
cd d:\grama-yatri
./gradlew assembleDebug
```

Or open the project in **Android Studio** → Sync Gradle → Run on emulator/device.

---

## How ETA Calculation Works

When a user taps **"I'm on the bus"** at Stop B (index 1):

| Stop | Status | ETA Logic |
|---|---|---|
| Stop A | 🔘 Bus passed | muted / grayed out |
| Stop B | 🟡 Bus is here | "🚌 Bus is here" + pulsing amber |
| Stop C | ⬜ Upcoming | `timestamp + avg_travel_time_B→C` |
| Stop D | ⬜ Upcoming | `timestamp + avg_travel_time_B→C + avg_travel_time_C→D` |

Pings older than **90 minutes** are automatically discarded (bus assumed to have completed the route).

---

## Localization

| Language | Folder |
|---|---|
| English | `res/values/strings.xml` |
| Kannada | `res/values-kn/strings.xml` |
| Hindi   | `res/values-hi/strings.xml` |

Android automatically uses the correct locale based on device settings.
