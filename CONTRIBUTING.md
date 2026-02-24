# Contributing to Call Screening App

Thank you for your interest in contributing! This document provides guidelines for contributing to the project.

## 🤝 How to Contribute

### Reporting Issues

1. Search existing issues first
2. Use the issue template
3. Provide:
   - Device model and Android version
   - Root method (Magisk, KernelSU, etc.)
   - Detailed steps to reproduce
   - Logs and screenshots

### Submitting Pull Requests

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Make your changes
4. Add/update tests
5. Ensure all tests pass
6. Commit your changes (`git commit -m 'Add amazing feature'`)
7. Push to the branch (`git push origin feature/amazing-feature`)
8. Open a Pull Request

## 📝 Code Style

### Kotlin

- Follow [Android Kotlin style guide](https://developer.android.com/kotlin/style-guide)
- Use 4 spaces for indentation (no tabs)
- Max line length: 120 characters
- Use meaningful names for variables and functions

### Compose

- Follow [Compose best practices](https://developer.android.com/jetpack/compose/bestpractices)
- Keep composables small and focused
- Use `@Preview` for UI components
- Prefer stateless composables

### Example

```kotlin
// Good ✅
private fun formatPhoneNumber(number: String): String {
    return when {
        number.length == 10 -> "($number.substring(0,3)}) $number.substring(3,6)}-$number.substring(6)}"
        else -> number
    }
}

// Bad ❌
private fun f(n:String):String {
    // cryptic logic
}
```

## 🧪 Testing

### Unit Tests

```bash
./gradlew test
```

### Instrumented Tests

```bash
./gradlew connectedAndroidTest
```

### Test Coverage

- Aim for >80% coverage on business logic
- Test edge cases (null values, empty strings, etc.)
- Mock external dependencies (Vosk, AudioManager, etc.)

## 📦 Commit Messages

Follow conventional commits:

```
feat: add settings screen
fix: resolve crash when answering call
docs: update installation guide
test: add tests for TranscriptionRepository
refactor: simplify audio capture logic
```

## 🎯 Development Workflow

1. Check for open issues
2. Comment on the issue you want to work on
3. Create a branch from `develop`
4. Make your changes
5. Write tests
6. Submit PR to `develop` branch
7. Address review feedback
8. Once approved, PR will be merged

## 🔧 Setting Up Development Environment

### Prerequisites

- JDK 17
- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK 34
- A rooted test device (recommended)

### Setup Steps

```bash
# Clone repository
git clone https://github.com/yourusername/call-screening-app.git
cd call-screening-app

# Open in Android Studio
# Android Studio will sync Gradle automatically

# Run tests
./gradlew test

# Install debug APK on connected device
./gradlew installDebug
```

## 🐛 Debugging Tips

### Enable Detailed Logging

```kotlin
// In your Application class
if (BuildConfig.DEBUG) {
    Timber.plant(Timber.DebugTree())
}
```

### Test Call Screening

1. Install app as system app (use Magisk module)
2. Grant all permissions
3. Set as default call screener
4. Call from another phone
5. Check logcat: `adb logcat | grep CallScreening`

## 📚 Resources

- [Android Developers](https://developer.android.com/)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Vosk Speech Recognition](https://alphacephei.com/vosk/)
- [Magisk Documentation](https://github.com/topjohnwu/Magisk)

## 🎖️ Recognition

Contributors will be recognized in:
- CONTRIBUTORS.md file
- Release notes
- About screen in the app

## 📄 License

By contributing, you agree that your contributions will be licensed under the **GPL v3** license.

## 💬 Questions?

- Open an issue for bugs
- Start a discussion for questions
- Join our Discord server (link in README)

---

Thank you for contributing! 🎉
