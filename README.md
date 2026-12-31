# Video Converter App (Android)

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](./LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%2010%2B%20(API%2029%2B)-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![FFmpegKit](https://img.shields.io/badge/FFmpegKit-8.1.7%20(Full%20GPL)-007808.svg)](https://github.com/ffmpegkit-maintained/ffmpeg-kit)
[![Version](https://img.shields.io/badge/Version-2.1.1-7C4DFF.svg)](./app/build.gradle.kts)

[![Get it on Google Play](https://img.shields.io/badge/Get_it_on-Google_Play-01875F?style=for-the-badge&labelColor=1F1F1F&logo=google-play&logoColor=3DDC84)](https://play.google.com/store/apps/details?id=com.pro.videoconverter)

An Android **Video & Audio Converter** built with **Kotlin**, **Jetpack Compose (Material 3)**, and **FFmpegKit (`ffmpeg-kit-full-gpl`)** for offline on-device video transcoding, compression, trimming, merging, audio extraction, and social media framing.

## Features

- **Video Conversion & Compression:** `MP4`, `MKV`, `MOV`, `AVI`, `WEBM` with `H.264 (libx264)`, `H.265 (libx265)`, `AV1 (libaom-av1)`, `VP9`, `VP8`, `MPEG-4`, and lossless `Stream Copy`.
- **Advanced Encoding Controls:** CRF quality, bitrate, speed presets (`ultrafast`–`veryslow`), tune, 8-bit/10-bit pixel formats, H.264/HEVC profiles, frame rate, and CPU thread count.
- **Audio Converter & Extractor:** `MP3`, `AAC`, `FLAC`, `WAV`, `Opus`, `OGG`, `AC3`, `E-AC3`, `ALAC`, `AIFF` with CBR/VBR modes, sample rate, bit depth, surround channels (up to 7.1), normalization, fade-in/out, cover art, and metadata editing.
- **Trim & Multi-Clip Merge:** Stream-copy trimming with re-encode fallback, plus multi-clip video and audio merging.
- **Social Media Framing & Filters:** Aspect ratios (`9:16`, `16:9`, `1:1`, `4:5`, `21:9`), blur/black padding, center crop, Force Resolution presets, rotation/flip, playback speed, deinterlacing (`yadif`), and external audio/subtitle burn-in.
- **Background Queue & History:** Foreground service conversion queue with real-time progress and Room-backed history.

## Tech Stack

- **UI:** Kotlin, Jetpack Compose, Material 3, Compose Navigation
- **Media Engine:** [`dev.ffmpegkit-maintained:ffmpeg-kit-full-gpl:8.1.7`](https://github.com/ffmpegkit-maintained/ffmpeg-kit)
- **Persistence & Async:** Room (KSP), DataStore Preferences, Kotlin Coroutines & Flow, Coil (`coil-video`)
- **Ads & Consent Configuration:** Configured with official **Google AdMob Test IDs** out of the box in `AndroidManifest.xml` and `AdMobManager.kt` (alongside Google UMP GDPR consent handling in `ConsentManager.kt`) so the project builds safely without exposing production ad unit IDs.

## Build & Setup

1. Clone this repository:
   ```bash
   git clone https://github.com/MrPiku6/video-converter-android.git
   cd video-converter-android
   ```
2. Open the project in **Android Studio** (JDK 21, Android SDK 37, `minSdk = 29`).
3. Sync Gradle and run the `app` module on an Android 10+ device or emulator.
4. For your own release builds, configure your own signing config and optional R8 optimization in `app/build.gradle.kts`.

## Third-Party Notices

See [THIRD_PARTY_NOTICES.md](./THIRD_PARTY_NOTICES.md) for FFmpeg, FFmpegKit, and open-source library attributions.

## License

This project is licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See the [LICENSE](./LICENSE) file for the full license text.

## Contact & Support

- **Email:** [mrpiku323@gmail.com](mailto:mrpiku323@gmail.com)
- **Bug Reports & Feature Requests:** [GitHub Issues](https://github.com/MrPiku6/video-converter-android/issues)
