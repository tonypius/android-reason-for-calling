# Call Screening App for Android

Replicate iOS's "Ask Reason for Calling" functionality on Android with real-time transcription and call screening.

## ✨ Features

- 🎯 **Automatic Call Screening** - Screens unknown numbers automatically
- 🎤 **Real-time Transcription** - Live speech-to-text using on-device recognition
- 🔊 **Audio Recording** - Full call recording with WAV export
- ⚡ **Instant Actions** - Answer, Block, or Send Custom Response
- 🔒 **Privacy-First** - All processing happens offline on your device
- 📚 **Call History** - Searchable transcriptions and playback
- 🎧 **Headphone Support** - Works with Bluetooth and wired headsets

## ⚠️ Requirements

This app **ONLY works on rooted Android devices** due to system-level permissions required to access call audio.

- **Android**: 10+ (API 29)
- **Root**: Required (Magisk or custom recovery)
- **Storage**: ~100MB for app + speech model
- **Permissions**: Phone, Microphone, Call Log, Notifications

**Target Audience**: ~5-10% of Android users (rooted device owners, privacy enthusiasts)

## 🚀 Quick Start

### Installation

1. **Root your device** (see [INSTALLATION.md](INSTALLATION.md))
2. **Install APK** from [Releases](../../releases)
3. **Flash Magisk module** (included in release)
4. **Grant permissions** when prompted
5. **Set as default call screener** in Settings
6. **Test with an incoming call!**

### For Developers

```bash
# Clone repository
git clone https://github.com/YOUR_USERNAME/call-screening-app.git
cd call-screening-app

# Build debug APK
./gradlew assembleDebug

# Run tests
./gradlew test

# Install on connected device
./gradlew installDebug
```

## 📖 Documentation

| Document | Description |
|----------|-------------|
| [README.md](README.md) | This file |
| [INSTALLATION.md](INSTALLATION.md) | Device-specific rooting guide |
| [PROJECT_OVERVIEW.md](PROJECT_OVERVIEW.md) | Technical architecture |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Contribution guidelines |
| [CHANGELOG.md](CHANGELOG.md) | Version history |
| [QUICKSTART.md](QUICKSTART.md) | Quick start guide |

## 🏗️ Architecture

- **Language**: Kotlin 1.9+
- **UI**: Jetpack Compose (Material 3)
- **Architecture**: MVVM with Clean Architecture
- **DI**: Hilt
- **Database**: Room (SQLite)
- **Speech**: Vosk (offline) + Android Speech API (cloud fallback)
- **Async**: Coroutines + Flow

## 📦 Distribution

- **GitHub Releases**: Latest APK and Magisk module
- **F-Droid**: [Submit for inclusion](https://f-droid.org/en/contribute/Submit/) ⏳
- **XDA Developers**: Community support and discussion
- **Source Code**: Available on GitHub (GPL v3)

## 🔒 Privacy & Security

✅ **All processing is on-device** - No cloud services  
✅ **No analytics or tracking** - Open source, auditable code  
✅ **Local storage only** - Recordings never leave your phone  
✅ **No internet required** - Works offline after model download  

## 🛠️ Tech Stack

```kotlin
// Core Technologies
- Kotlin                // Modern Android development
- Jetpack Compose       // Declarative UI framework
- Room                  // Local database
- Hilt                  // Dependency injection
- Coroutines + Flow     // Reactive programming

// Key Libraries
- Vosk                  // On-device speech recognition
- Timber                // Logging
- Material 3            // Design system
```

## 🧪 Testing

```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest

# Code coverage
./gradlew jacocoTestReport
```

## 🤝 Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a Pull Request

## 📊 Project Status

```
Phase 1: Core Implementation  ████████████████████ 100% ✅
Phase 2: Beta Features         ████████████████████ 100% ✅
Phase 3: Polish                ░░░░░░░░░░░░░░░░░░░░   20%
Phase 4: Advanced              ░░░░░░░░░░░░░░░░░░░░   0%

Overall: ~50% to v1.0 release
```

**Current Version**: v1.0.0  
**Status**: Phase 2 Complete, ready for GitHub & F-Droid submission

## 🐛 Known Issues

- Only works on rooted devices
- Requires system app installation
- Banking apps may not work on rooted devices
- Vosk model must be downloaded separately (~50MB)

See [GitHub Issues](../../issues) for full list.

## 📄 License

This project is licensed under the **GPL v3** - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [Vosk](https://alphacephei.com/vosk/) - On-device speech recognition
- [Magisk](https://github.com/topjohnwu/Magisk) - Systemless root
- [Android Open Source Project](https://source.android.com/) - Telecom framework
- [Jetpack Compose](https://developer.android.com/jetpack/compose) - Modern UI toolkit

## 📞 Support

- **Issues**: [GitHub Issues](../../issues)
- **Discussions**: [GitHub Discussions](../../discussions)
- **Email**: support@example.com

## 🌟 Star History

[![Star History Chart](https://api.star-history.com/svg?repos=YOUR_USERNAME/call-screening-app&type=Date)](https://star-history.com/#YOUR_USERNAME/call-screening-app&Date)

---

**Note**: This app requires understanding of Android root and system modifications. Use at your own risk. Always backup your data before rooting or installing system apps.

<div align="center">

**Made with ❤️ for privacy-conscious Android users**

[⬆ Back to Top](#call-screening-app-for-android)

</div>
