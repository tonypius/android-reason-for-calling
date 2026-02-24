# Changelog

All notable changes to the Call Screening App will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Settings screen with speech engine selection
- Auto-delete recordings feature
- Biometric lock option
- Notification preferences
- Data export functionality
- Unit tests for data layer and utilities
- GitHub Actions CI/CD workflows
- F-Droid metadata for submission

### Changed
- Improved permission checking with PermissionManager
- Better WAV file header writing
- Enhanced error handling in services

### Fixed
- Fixed transcription segment appending logic

## [1.0.0] - 2025-01-15

### Added
- Initial release of Call Screening App
- Automatic call screening for incoming calls
- Real-time speech-to-text transcription using Vosk
- Full audio recording of calls
- Answer, Block, and Custom Response actions
- Call history with searchable transcriptions
- Magisk module for system app installation
- Complete documentation (README, INSTALLATION, PROJECT_OVERVIEW)
- Room database for local storage
- Jetpack Compose UI with Material 3 design

### Features
- Privacy-first design (all on-device processing)
- Works with headphones and Bluetooth
- No analytics or tracking
- Open source (GPL v3 license)
- F-Droid compatible

### Requirements
- Rooted Android device (Android 10+)
- Magisk or custom recovery
- App installed as privileged system app

### Known Limitations
- Only works on rooted devices
- Requires system app installation
- Banking apps may not work on rooted devices
- Target audience: ~5-10% of Android users

## [0.9.0-beta] - 2025-01-10

### Added
- Beta release for testing
- Core call screening functionality
- Basic transcription support
- Magisk module installer

### Known Issues
- Transcription accuracy varies by background noise
- Some devices may have compatibility issues
- Documentation incomplete

---

[Unreleased]: https://github.com/yourusername/call-screening-app/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/yourusername/call-screening-app/compare/v0.9.0-beta...v1.0.0
[0.9.0-beta]: https://github.com/yourusername/call-screening-app/releases/tag/v0.9.0-beta
