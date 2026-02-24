# Quick Start Guide

## 📁 Project Structure Overview

```
android_reason_for_calling/
├── app/                          # Android app module
│   ├── src/main/
│   │   ├── java/com/callscreening/
│   │   │   ├── CallScreeningApp.kt          # App class
│   │   │   ├── service/                     # Services
│   │   │   │   ├── CallScreeningService.kt  # Call screening
│   │   │   │   └── CallRecordingService.kt  # Audio recording
│   │   │   ├── ui/                          # UI layer
│   │   │   │   ├── MainActivity.kt          # Main screen
│   │   │   │   ├── CallScreeningActivity.kt # Call overlay
│   │   │   │   └── settings/                # Settings screen
│   │   │   ├── viewmodel/                   # ViewModels
│   │   │   ├── data/                        # Data layer
│   │   │   ├── manager/                     # Managers
│   │   │   └── util/                        # Utilities
│   │   ├── res/                             # Resources
│   │   └── AndroidManifest.xml              # Manifest
│   ├── src/test/                            # Unit tests
│   └── src/androidTest/                     # Instrumented tests
├── magisk/                                 # Magisk module
├── fdroid/                                 # F-Droid metadata
├── .github/                                # GitHub config
└── Documentation files
```

## 🚀 Quick Setup

### For Users

1. **Root your device** (see INSTALLATION.md)
2. **Install APK**
3. **Flash Magisk module**
4. **Grant permissions**
5. **Start screening calls!**

### For Developers

```bash
# Clone repository
git clone https://github.com/YOUR_USERNAME/call-screening-app.git
cd call-screening-app

# Open in Android Studio
# Sync Gradle (automatic)
# Run tests
./gradlew test

# Build debug APK
./gradlew assembleDebug

# Install on device
./gradlew installDebug
```

### For Contributors

1. Read [CONTRIBUTING.md](CONTRIBUTING.md)
2. Check [GitHub Issues](https://github.com/YOUR_USERNAME/call-screening-app/issues)
3. Fork and create PR
4. Follow code style guidelines

## 📚 Documentation Index

| Document | Purpose |
|----------|---------|
| [README.md](README.md) | User-facing documentation |
| [INSTALLATION.md](INSTALLATION.md) | Rooting guide |
| [PROJECT_OVERVIEW.md](PROJECT_OVERVIEW.md) | Technical details |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Contribution guide |
| [CHANGELOG.md](CHANGELOG.md) | Version history |
| [LICENSE](LICENSE) | GPL v3 license |

## 🎯 Key Features

- ✅ Automatic call screening
- ✅ Real-time transcription
- ✅ Audio recording
- ✅ Privacy-first (offline)
- ✅ Open source (GPL v3)
- ✅ F-Droid compatible

## ⚠️ Requirements

- **Android**: 10+ (API 29)
- **Root**: Required (Magisk or custom recovery)
- **Storage**: ~100MB for app + speech model
- **Permissions**: Phone, Microphone, Call Log, Notifications

## 🔧 Build Requirements

- JDK 17
- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK 34
- Gradle 8.0+

## 📞 Support

- **Issues**: [GitHub Issues](https://github.com/YOUR_USERNAME/call-screening-app/issues)
- **Discussions**: [GitHub Discussions](https://github.com/YOUR_USERNAME/call-screening-app/discussions)
- **Email**: support@example.com

## 🎉 What's New in v1.0.0

- Initial public release
- Complete call screening functionality
- Settings screen
- Unit tests
- F-Droid metadata
- Full documentation

---

**Status**: Ready for GitHub & F-Droid submission ✅  
**Version**: 1.0.0  
**Last Updated**: 2026-02-02
