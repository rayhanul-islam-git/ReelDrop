<div align="center">
  <img src="./assets/reeldrop-3d-showcase.svg" alt="ReelDrop 3D Showcase Banner" width="100%" />
  <br /><br />
  <img src="./assets/reeldrop-logo.svg" alt="ReelDrop Logo" width="84" height="84" />
  <h1>ReelDrop</h1>
  <p><strong>Share any Reel or video link — it auto-downloads straight into your Android Gallery.</strong><br />Crafted by <strong>Rayhan</strong></p>

  <p>
    <a href="https://github.com/rayhanul-islam-git/ReelDrop/releases/latest">
      <img src="https://img.shields.io/github/v/release/rayhanul-islam-git/ReelDrop?style=for-the-badge&color=4F46E5&label=Download%20APK" alt="Download APK" />
    </a>
    <img src="https://img.shields.io/badge/Android-7.0%2B-2563EB?style=for-the-badge&logo=android&logoColor=white" alt="Android 7.0+" />
    <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-0EA5E9?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin Jetpack Compose" />
    <img src="https://img.shields.io/badge/License-MIT-10B981?style=for-the-badge" alt="MIT License" />
  </p>

  <p>
    <a href="https://reeldrop-app-one.vercel.app"><strong>Live Website</strong></a> ·
    <a href="https://github.com/rayhanul-islam-git/ReelDrop/releases"><strong>GitHub Releases</strong></a> ·
    <a href="#how-it-works"><strong>How It Works</strong></a> ·
    <a href="#build-from-source"><strong>Build from Source</strong></a>
  </p>
</div>

---

## Why ReelDrop?

Most downloaders force you to copy a link, leave Facebook or Instagram, paste it into another app, wait through popups, and pick a format every single time.

**ReelDrop eliminates all of that:**
1. Tap **Share → ReelDrop** on any Facebook Reel, Instagram Reel, TikTok, YouTube Short, or X video.
2. ReelDrop's transparent background receiver starts the download automatically using your saved default quality (or **Best Quality MP4**) via **yt-dlp + FFmpeg** — you never even leave your social feed.
3. The finished video is saved directly into your Android **Gallery (`Movies/ReelDrop`)** via `MediaStore` with a completion notification.

---

## Features

- **Zero-Touch Share Sheet Mode** — Transparent `ShareReceiverActivity` enqueues background downloads immediately and closes itself.
- **Auto Quality & Format Presets** — Choose once in Settings: *Best Quality (Auto)*, *1080p Full HD*, *720p HD*, *480p Data Saver*, or *Audio Only (MP3)*.
- **Direct Gallery Integration** — Uses native Android `MediaStore` (`Movies/ReelDrop` and `Music/ReelDrop`) so media appears immediately in your Gallery.
- **Background Foreground Service Queue** — Share multiple Reels back-to-back with live progress notifications and a one-tap Cancel action.
- **Built-in yt-dlp Engine Updater** — Update `yt-dlp` inside Settings with one tap whenever platforms change.
- **White & Night Mode + Dynamic Logo** — Crisp white light theme, full Night Mode, animated dynamic logo, and Android 13+ Material You monochrome adaptive icon.

---

## Project Structure

```text
ReelDrop/
├── android/          # Native Kotlin + Jetpack Compose Android app (yt-dlp + FFmpeg)
├── web/              # Responsive White/Night Mode 3D mockup website (Vite + React + Tailwind)
├── assets/           # Brand dynamic vector logo
└── .github/          # Automated Android APK release build workflow
```

---

## Install on Android

1. Download **`ReelDrop-v1.0.0.apk`** from [GitHub Releases](https://github.com/rayhanul-islam-git/ReelDrop/releases/latest).
2. Install the APK on your Android device (Android 7.0 – 15).
3. Open **ReelDrop** once to allow Notification permission and choose your default download quality.
4. Go to Facebook, Instagram, TikTok, or YouTube and tap **Share → ReelDrop**!

---

## Build from Source

### Android App
```bash
cd android
./gradlew assembleRelease
```

### Showcase Website
```bash
cd web
npm install
npm run dev
```

---

## License

Released under the [MIT License](./LICENSE).
