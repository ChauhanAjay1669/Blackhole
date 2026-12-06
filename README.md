<div align="center">

<img src="assets/blackhole_banner_1440p.jpg" alt="Blackhole Banner" width="100%" style="border-radius: 16px;" />

<h1>Blackhole</h1>

**Clean Minimalist Material You Android music client with Bit-Perfect playback, Automix, Lossless addons & advanced audiophile features.**

</div>

---

## Overview

Blackhole is a fast, native YouTube Music client for Android built with Jetpack Compose and a Clean Minimalist Material You design that adapts dynamically to your wallpaper and music.

For audio lovers, Blackhole includes Bit-Perfect USB DAC output, Lossless FLAC addon support, AutoEQ headphone presets with a 15-band parametric EQ, smooth Automix transitions, Spotify Canvas & playlist import, and real-time synced lyrics.

---

## Features

<table>
  <tr>
    <td width="50%" valign="top">

#### Playback
- Stream any track or video from YouTube Music
- Background playback with lockscreen & Android Auto controls
- High-res audio downloads with embedded tags & `.lrc` lyrics
- Download & cache for offline listening
- Skip silence & sleep timer

</td>
    <td width="50%" valign="top">

#### Audio
- Bit-Perfect USB DAC output (direct hardware bypass)
- Lossless FLAC addon support (up to 24-bit Hi-Res)
- 15-band Parametric Equalizer & AutoEQ headphone presets
- Smart Automix transitions & smooth crossfade
- Audio normalization (ReplayGain / LUFS)
- Real-time tempo & pitch control

</td>
  </tr>
  <tr>
    <td width="50%" valign="top">

#### Lyrics & Discovery
- Live millisecond-synchronized lyrics (LRCLIB)
- Lyrics romanization for non-Latin scripts (Japanese, Korean, etc.)
- Multi-language lyrics translation
- Spotify Canvas & animated video backgrounds
- Personalized quick picks, mood radios & genre discovery
- Search songs, albums, artists, videos, and playlists

</td>
    <td width="50%" valign="top">

#### Library & Account
- Full library management & offline cached library
- Spotify Integration (Account login, Liked Songs sync & deep links)
- Import public playlists from Spotify & Apple Music
- YouTube Music account login & bidirectional sync
- Local & cloud playlists with custom reordering
- Custom audio tag editing & cover art selection

</td>
  </tr>
  <tr>
    <td width="50%" valign="top">

#### Social & Sharing
- Listen together with friends in real-time
- Built-in Last.fm scrobbler with background tracking
- Discord Rich Presence with live album art
- Export and share lyrics as quote cards

</td>
    <td width="50%" valign="top">

#### Interface
- Clean Minimalist Material You (Dynamic Monet theming)
- Light, Dark, Pure Black (AMOLED), and Dynamic modes
- Optional Liquid Glass chrome & custom accent palettes
- Interactive home screen widgets & tactile haptics

</td>
  </tr>
</table>

---

## Building from Source

### Prerequisites
- **JDK:** OpenJDK 17 or higher
- **Android SDK:** API Level 34+ with CMake & Android NDK installed (for native audio C++ engine & USB driver)

### Build Instructions

```bash
# Build the release APK
./gradlew assembleRelease

# The generated APK will be at:
# app/build/outputs/apk/release/app-release-unsigned.apk
```

> [!TIP]
> For local development and debugging, run `./gradlew assembleDebug` or install directly to a connected device via `./gradlew installDebug`.

---

## Acknowledgements

Blackhole builds on top of great open-source projects:

- **[Metrolist](https://github.com/MetrolistGroup/Metrolist)** — InnerTubeX & stream resolving
- **[SimpMusic](https://github.com/maxrave-dev/SimpMusic)** — Canvas extraction & UI inspiration
- **[InnerTune](https://github.com/z-huang/InnerTune)** — InnerTube extraction architecture
- **[Decent USB Audio Driver](https://github.com/silva96/decent-usb-audio-driver)** — Bit-perfect direct USB DAC audio engine
- **[AutoEQ](https://github.com/jaakkopasanen/AutoEq)** — Headphone & IEM frequency-response calibration targets
- **[NewPipe](https://github.com/TeamNewPipe/NewPipeExtractor)** — Stream extraction & media URL resolving
- **[LRCLIB](https://lrclib.net/)** — Real-time millisecond-synchronized lyrics database

---

## Disclaimer

Blackhole is an open-source, non-commercial application.

- **No Affiliation:** This project is not affiliated with, funded, authorized, endorsed by, or in any way associated with Google LLC, YouTube, YouTube Music, Spotify, Apple Inc., Last.fm, or any of their subsidiaries.
- **Content Delivery:** Blackhole does not host, store on private servers, or distribute copyrighted media. All playback streams and metadata are resolved directly from public endpoints.
- **Trademarks:** All product names, logos, trademarks, and registered trademarks belong to their respective owners.
