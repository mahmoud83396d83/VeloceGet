# VeloceGet - High-Speed Video & Media Downloader ⚡

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)](https://developer.android.com/jetpack/compose)
[![AdMob](https://img.shields.io/badge/Monetization-Google%20AdMob-orange.svg)](https://admob.google.com)

**VeloceGet** is a modern, high-performance Android video and media downloader built with Jetpack Compose, Room DB, ExoPlayer, and Google Mobile Ads (AdMob). It features a parallel multi-threaded download engine, an integrated web browser media sniffer, and an in-app video player.

Designed & Developed by **Eng. Mahmoud** (`@mahmoudbedox`).

---

## ✨ Features & Architecture

### 1. 🚀 Turbo Multi-Threaded Engine
* **Segmented Parallel Downloads**: Splits large files into chunks for maximum network bandwidth utilization.
* **Pause & Resume Support**: Resume interrupted downloads without losing progress.
* **Network Throttling Options**: Auto-switch between Wi-Fi and Cellular modes.

### 2. 🌐 Web Browser & Link Sniffer
* **Built-In Web View**: Browse video sites directly inside the app.
* **Automatic Media Extraction**: Sniffs HTML5 video streams, MP4 files, and direct download links automatically as you browse.

### 3. 🎬 In-App ExoPlayer Video Player
* **Seamless Local Playback**: Native player supporting fullscreen playback, timeline scrubbing, speed control, and video details.
* **Auto-Play on Complete**: Configurable setting to auto-play downloaded videos once completed.

### 4. 📢 Monitization via Google AdMob
* **Smart Interstitial Ad Loading**: Loads interstitial ads smoothly prior to playing videos or after completing downloads.
* **Non-Blocking Fallback Logic**: If an ad is loading or unavailable, the app seamlessly proceeds directly to video playback without delay.
* **Configured AdMob App ID**: `ca-app-pub-1270885163968679~7052770724`
* **Configured Ad Unit ID**: `ca-app-pub-1270885163968679/6446954426`

### 5. 📂 Persistent Library & Storage Management
* **Room Database Integration**: Track downloaded videos, total file sizes, download speed, and timestamps.
* **Storage Metrics**: Dynamic internal storage bar showing available space and application library usage.
* **File Sharing & Deletion**: Share downloaded videos directly to other applications via Android FileProvider.

### 6. 🎨 Material Design 3 UI
* Dark-themed, high-contrast aesthetic with custom typography and smooth animations.
* Clipboard auto-detection with instant one-tap paste banner.

---

## 🛠 Tech Stack & Libraries

* **Language**: [Kotlin](https://kotlinlang.org/)
* **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
* **Local Database**: [Room Persistence Library](https://developer.android.com/training/data-storage/room) with KSP
* **Media Player**: [AndroidX Media3 ExoPlayer](https://developer.android.com/guide/topics/media/media3)
* **Monetization**: [Google Mobile Ads SDK (AdMob)](https://developers.google.com/admob/android/quick-start)
* **Networking**: [OkHttp 4](https://square.github.io/okhttp/) & [Retrofit](https://square.github.io/retrofit/)
* **Asynchronous Programming**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [StateFlow](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.flow/-state-flow/)

---

## 🏗 Building & Running the Project

### Prerequisites
1. **Android Studio** Ladybug or newer.
2. **JDK**: 17 or higher.
3. **Android SDK**: `compileSdk = 35`, `minSdk = 24`.

### Building APK
```bash
# Clone repository
git clone https://github.com/mahmoudbedox/VeloceGet.git

# Navigate to project root
cd VeloceGet

# Build debug APK using Gradle
gradle assembleDebug
```

---

## 👤 Designer & Lead Engineer

**Eng. Mahmoud**
- **Email**: `mahmoudbedox@gmail.com`
- **GitHub**: [github.com/mahmoudbedox](https://github.com/mahmoudbedox)

---

## 📄 License

This project is open-source and maintained by **Eng. Mahmoud**.
