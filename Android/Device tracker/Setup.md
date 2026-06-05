# Home Device Tracker — Setup Guide

A step-by-step guide to building and installing the app on an Android phone.

---

## Requirements

Before you begin, make sure you have the following installed on your computer:

| Tool | Version | Download |
|---|---|---|
| Android Studio | Hedgehog (2023.1.1) or newer | https://developer.android.com/studio |
| Java Development Kit (JDK) | 17 or newer | Bundled with Android Studio |
| Android SDK | API level 26 (Android 8.0) or higher | Installed via Android Studio |

Your Android phone must be running **Android 8.0 (Oreo) or newer**.

---

## Step 1: Clone the Repository

Open a terminal and run:

```bash
git clone https://github.com/antonymsanders-twister/Android-Development.git
cd Android-Development
```

---

## Step 2: Open the Project in Android Studio

1. Open **Android Studio**
2. Click **File → Open**
3. Navigate to and select the folder:
   ```
   Android-Development/Android/Device tracker
   ```
4. Click **OK**
5. Wait for the Gradle sync to finish (this may take a few minutes the first time)

If prompted to install missing SDK components, click **OK** to allow Android Studio to download them automatically.

---

## Step 3: Enable Developer Mode on Your Phone

You only need to do this once.

1. Open **Settings** on your phone
2. Scroll down and tap **About phone**
3. Find **Build number** and tap it **7 times** in a row
4. You will see the message: *"You are now a developer!"*
5. Go back to **Settings → System → Developer options**
6. Enable **USB debugging**

> On Samsung phones, Developer options may be under **Settings → About phone → Software information → Build number**.

---

## Step 4: Connect Your Phone to Your Computer

1. Use a USB cable to connect your Android phone to your computer
2. On your phone, a pop-up will appear asking to **"Allow USB debugging"** — tap **Allow**
3. In Android Studio, look at the toolbar at the top — your phone should appear in the device dropdown (e.g. *"Samsung Galaxy S23"*)

If your phone does not appear:
- Try a different USB cable (some cables are charge-only)
- Install your phone manufacturer's USB drivers on your computer (Windows only — search for "[your phone brand] USB drivers")
- Make sure USB debugging is still enabled

---

## Step 5: Grant Bluetooth Permissions (First Launch)

The app requires Bluetooth to scan for item tags. On **Android 12 and above**, you must grant these permissions manually the first time:

1. When the app opens, you will see a permission request dialog
2. Tap **Allow** for each permission:
   - *Allow Home Tracker to find and connect to nearby devices* (Bluetooth)
   - *Allow Home Tracker to send notifications*
3. If you dismiss a permission by mistake, go to:
   **Settings → Apps → Home Device Tracker → Permissions**
   and enable **Nearby devices** and **Notifications**

---

## Step 6: Build and Install the App

### Option A — Install directly from Android Studio (recommended)

1. In Android Studio, make sure your phone is selected in the device dropdown
2. Click the green **Run** button (▶) or press **Shift + F10**
3. Android Studio will build the app and install it directly onto your phone
4. The app will launch automatically

### Option B — Build an APK file and install manually

Use this option if you want to share the app with someone else without Android Studio.

1. In Android Studio, click **Build → Build Bundle(s) / APK(s) → Build APK(s)**
2. Wait for the build to complete — a notification will appear in the bottom right
3. Click **locate** in the notification to find the APK file on your computer
   - The file will be at: `app/build/outputs/apk/debug/app-debug.apk`
4. Transfer the APK file to your phone (via USB, email, or Google Drive)
5. On your phone, open the APK file to install it
   - You may need to enable **"Install from unknown sources"** in your phone settings:
     **Settings → Security → Install unknown apps**, then allow your file manager or browser

---

## Step 7: First-Time App Setup

Once the app is installed and open:

1. **Add Rooms** — tap the **Settings** (gear) icon, then **Add Room** for each room in your home (e.g. Living Room, Kitchen, Bedroom)
2. **Add Items** — tap the **+** button on the main screen to add a tracked item
   - Give it a name (e.g. "House Keys")
   - Choose an icon
   - Select the room it normally lives in
   - If you have a Bluetooth tag (e.g. Tile, AirTag alternative), tap **Scan for Nearby Devices** and select the tag
   - If you have no tag, tap **Add without BLE tag** for manual location tracking
3. **Background Tracking** — the app runs a background service to keep scanning. You may see a persistent notification in your notification bar — this is normal and keeps tracking alive

---

## Bluetooth Tag Compatibility

The app works with any generic **Bluetooth Low Energy (BLE)** tag. Recommended options:

- **Tile Mate / Tile Slim** (widely available)
- **Samsung SmartTag** (Android-friendly)
- Any generic **iTAG** or **iBeacon** BLE tracker

> Apple AirTags use a proprietary protocol and are **not compatible** with this app.

---

## Troubleshooting

| Problem | Solution |
|---|---|
| Phone not showing in Android Studio | Check USB cable, reinstall USB drivers, toggle USB debugging off/on |
| Gradle sync fails | Check your internet connection; try **File → Invalidate Caches → Restart** |
| App crashes on launch | Make sure Bluetooth is turned on and all permissions were granted |
| BLE scan finds no devices | Ensure your Bluetooth tag has a fresh battery and is within 10 metres |
| App not tracking in background | Disable battery optimisation for the app: **Settings → Battery → Battery optimisation → Home Device Tracker → Don't optimise** |
| "Install blocked" when sideloading APK | Enable "Install unknown apps" for your file manager in phone Settings |

---

## Uninstalling

To remove the app from your phone:

- Long-press the **Home Device Tracker** icon and tap **Uninstall**, or
- Go to **Settings → Apps → Home Device Tracker → Uninstall**

All tracked item data stored on the device will be deleted.

---

## Support

If you encounter issues, please open an issue on GitHub:
https://github.com/antonymsanders-twister/Android-Development/issues
