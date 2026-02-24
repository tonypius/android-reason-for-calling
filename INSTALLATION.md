# Rooting and Installation Guide

Complete guide to root your Android device and install the Call Screening app.

---

## 🔒 Safety & Warnings

**Before proceeding, understand:**

- ⚠️ **Void Warranty**: Rooting typically voids your device warranty
- ⚠️ **Data Loss**: You may lose all data - backup first!
- ⚠️ **Security Risk**: Root access can expose your device if misused
- ⚠️ **Banking Apps**: Some apps (banking, Netflix) won't work on rooted devices
- ✅ **Reversible**: Can often unroot by flashing stock firmware
- ✅ **Full Control**: You own your device completely

**You accept these risks by proceeding.**

---

## 📋 Step-by-Step Rooting Guides

### Google Pixel Devices (Easiest)

#### Requirements
- Pixel device (any model)
- USB cable
- Computer with `adb` and `fastboot` tools

#### Step 1: Enable Developer Options & OEM Unlocking

1. Go to **Settings → About Phone**
2. Tap **Build Number** 7 times
3. Go back to **Settings → System → Developer Options**
4. Enable **OEM Unlocking** and **USB Debugging**

#### Step 2: Unlock Bootloader

```bash
# Connect device to computer
adb devices

# Reboot to bootloader
adb reboot bootloader

# Unlock (this will wipe your device!)
fastboot flashing unlock

# Confirm on device screen
# Use volume keys to select, power button to confirm
```

#### Step 3: Flash Magisk

**Option A: Using Custom Recovery (Recommended)**

1. Download latest [TWRP](https://twrp.me/pixel/) for your Pixel
2. Download [Magisk](https://github.com/topjohnwu/Magisk/releases) (rename `.apk` to `.zip`)
3. Boot to fastboot mode: `adb reboot bootloader`
4. Flash TWRP:
   ```bash
   # For Pixel 5 and earlier
   fastboot flash recovery twrp-3.x.x-x.img
   fastboot reboot recovery
   ```

5. In TWRP:
   - Tap **Install** → Select Magisk zip → Swipe to flash
   - Reboot → System

**Option B: Patch Boot Image (Easier)**

1. Download factory image from [Google](https://developers.google.com/android/ota)
2. Extract `boot.img` from the factory image zip
3. Push to device:
   ```bash
   adb push boot.img /sdcard/
   ```

4. Install Magisk APK from [GitHub](https://github.com/topjohnwu/Magisk/releases)
5. Open Magisk → Install → Select **Patch Boot Image** → Select `boot.img`
6. Copy patched image: `adb pull /sdcard/magisk_patched_[random].img`
7. Flash to device:
   ```bash
   adb reboot bootloader
   fastboot flash boot magisk_patched_[random].img
   fastboot reboot
   ```

#### Step 4: Verify Root

```bash
adb shell
su
# Should show "$" change to "#"
id
# Should show uid=0(root)
```

---

### Samsung Devices

#### Warning
- Samsung Knox security makes rooting harder
- Tripping Knox triggers eFuse (permanent)
- Cannot use Samsung Pay after rooting

#### Step 1: Enable Developer Options
1. Settings → About Phone → Software Information
2. Tap **Build Number** 7 times
3. Back to Settings → Developer Options
4. Enable **OEM Unlocking** (may require Samsung account)

#### Step 2: Download Odin & Firmware

1. Download [Odin](https://odindownload.com/) (Windows only)
2. Download firmware from [SamFWRP](https://samfw.com/) or [SamMobile](https://www.sammobile.com/)

#### Step 3: Flash Custom Recovery

```bash
# On device, enable OEM Unlock
# Reboot to download mode (Volume Down + Bixby + Power)

# On Windows with Odin:
# 1. Load firmware (AP file)
# 2. Load TWRP tar file in CP slot
# 3. Uncheck "Auto-Reboot"
# 4. Click Start
# 5. After flash, hold Volume Up + Bixby + Power to enter TWRP
```

#### Step 4: Flash Magisk

1. In TWRP, install Magisk zip
2. Reboot to system

---

### OnePlus Devices

#### Prerequisites
- OnePlus device
- Unlock code from [OnePlus](https://support.oneplus.com/app/answers/detail/a_id/96623)

#### Steps

```bash
# Enable Developer Options
Settings → About Phone → Build Number (7 taps)
Settings → Developer Options → Enable OEM Unlock & USB Debugging

# Request unlock code
adb reboot bootloader
fastboot oem unlock
# Enter unlock code from OnePlus

# Flash TWRP
fastboot flash recovery twrp.img
fastboot reboot recovery

# In TWRP: Install Magisk zip
```

---

### Xiaomi Devices

#### Warning
- Unlocking requires Mi account approval (wait period)
- Some newer devices cannot unlock bootloader

#### Steps

1. Apply for unlock at [Mi Unlock](https://en.miui.com/unlock/)
2. Wait for approval (1-30 days)
3. Download Mi Unlock tool (Windows)
4. Enable Developer Options and link device to Mi account
5. Run Mi Unlock tool
6. Flash TWRP via fastboot
7. Flash Magisk

---

### Motorola Devices

#### Steps

```bash
# Unlock bootloader (may void warranty)
# Get unlock code from [Motorola](https://motorola-global-portal.custhelp.com/app/standalone/bootloader/unlock-your-device)

adb reboot bootloader
fastboot oem get_unlock_data
# Submit data to Motorola website to get code

fastboot oem unlock YOUR_UNLOCK_CODE

# Flash TWRP & Magisk
fastboot flash recovery twrp.img
fastboot reboot recovery
# Install Magisk in TWRP
```

---

## 📦 Installing Call Screening App

### Method 1: Magisk Module (Recommended)

#### Automated Installation

1. Download `call-screening-v1.0.zip` from [Releases](../../releases)
2. Copy to device: `adb push call-screening-v1.0.zip /sdcard/`
3. Open **Magisk** app on device
4. Tap **Modules** icon (bottom)
5. Tap **Install from storage**
6. Select `call-screening-v1.0.zip`
7. Reboot when prompted

#### Manual Verification

```bash
adb shell
su
ls -l /system/priv-app/CallScreeningApp/
# Should show CallScreeningApp.apk with permissions -rw-r--r--
```

---

### Method 2: Manual System App Installation

#### For Advanced Users

**Prerequisites:**
- Root access
- ADB setup
- System partition mounted as read-write

#### Installation Script

1. Download `CallScreeningApp.apk`
2. Push to device:
   ```bash
   adb push CallScreeningApp.apk /sdcard/
   ```

3. Run installation:
   ```bash
   adb shell su -c '
     mount -o remount,rw /system &&
     mkdir -p /system/priv-app/CallScreeningApp &&
     cp /sdcard/CallScreeningApp.apk /system/priv-app/CallScreeningApp/CallScreeningApp.apk &&
     chmod 644 /system/priv-app/CallScreeningApp/CallScreeningApp.apk &&
     chown root:root /system/priv-app/CallScreeningApp/CallScreeningApp.apk &&
     mount -o remount,ro /system &&
     reboot
   '
   ```

#### Verification After Reboot

```bash
adb shell dumpsys package com.yourapp.callscreen | grep -A 20 "granted=true"
# Should show CAPTURE_AUDIO_OUTPUT and CONTROL_INCALL_EXPERIENCE
```

---

### Method 3: ADB Install (Testing Only)

**Limited functionality - for UI testing only**

```bash
adb install CallScreeningApp.apk
```

**Note**: This won't grant system permissions. Use only for development testing.

---

## 🔧 Post-Installation Setup

### 1. Grant Permissions

On first launch, the app will request:
- **Phone**: View and manage calls
- **Microphone**: Record call audio
- **Storage**: Save transcriptions
- **Notifications**: Show call alerts

### 2. Set as Call Screening Service

1. Open **Settings → Apps → Default Apps**
2. Select **Call Screening** (or **Assist & Voice Input**)
3. Choose **Call Screening App**

### 3. Configure Preferences

1. Open **Call Screening App**
2. Go to **Settings**
3. Configure:
   - Screening mode (automatic/manual)
   - Greeting message
   - Transcription language
   - Privacy settings

### 4. Test the Service

1. Call your device from another phone
2. Should automatically answer after 2 rings
3. Listen for greeting
4. Speak your reason
5. See transcription on screen
6. Choose action (answer/ignore/respond)

---

## 🐛 Troubleshooting Installation

### Magisk Module Won't Install

**Error**: "Installation failed" or "Module corrupt"

**Solution**:
1. Verify SHA256 checksum of downloaded zip
2. Download again from official source
3. Check Magisk version (update if needed)
4. Ensure sufficient storage space

### App Not Showing in Launcher

**Error**: App installed but no icon

**Solution**:
1. Reboot device
2. Check if installed: `adb shell pm list packages | grep callscreen`
3. Manually launch: `adb shell am start -n com.yourapp.callscreen/.MainActivity`

### No Call Audio Access

**Error**: "Permission denied" for audio capture

**Solution**:
1. Verify root: `adb shell su -c 'id'`
2. Check if installed as system app:
   ```bash
   adb shell ls -l /system/priv-app/CallScreeningApp/
   ```
3. Verify permissions:
   ```bash
   adb shell dumpsys package com.yourapp.callscreen | grep CAPTURE_AUDIO_OUTPUT
   ```
4. Reinstall as system app if needed

### Boot Loop After Installation

**Error**: Device stuck on boot animation

**Solution**:
1. Boot to recovery mode
2. Mount system as RW
3. Remove app:
   ```bash
   rm /system/priv-app/CallScreeningApp/CallScreeningApp.apk
   ```
4. Reboot

### Magisk Shows "Module Not Installed"

**Error**: Module appears in Magisk but doesn't work

**Solution**:
1. Check Magisk log: Magisk → Modules → Call Screening → Logs
2. Manually run script:
   ```bash
   adb shell su -c '
     sh /data/adb/modules/call-screening/service.sh
   '
   ```

---

## 🔄 Updating the App

### Via Magisk Module

1. Download new version zip
2. Open Magisk → Modules
3. Uninstall old version (don't delete data)
4. Install new version
5. Reboot

### Manual Update

```bash
adb push CallScreeningApp-v2.0.apk /sdcard/

adb shell su -c '
  mount -o remount,rw /system &&
  cp /sdcard/CallScreeningApp-v2.0.apk /system/priv-app/CallScreeningApp/CallScreeningApp.apk &&
  chmod 644 /system/priv-app/CallScreeningApp/CallScreeningApp.apk &&
  mount -o remount,ro /system &&
  reboot
'
```

---

## 🗑️ Uninstallation

### Via Magisk

1. Open Magisk → Modules
2. Tap **Call Screening**
3. Tap **Remove** and confirm
4. Reboot

### Manual Removal

```bash
adb shell su -c '
  mount -o remount,rw /system &&
  rm -rf /system/priv-app/CallScreeningApp &&
  mount -o remount,ro /system &&
  rm -rf /data/data/com.yourapp.callscreen &&
  reboot
'
```

---

## 📚 Additional Resources

### Rooting Communities
- [XDA Developers Forums](https://forum.xda-developers.com/)
- [Android Forums](https://androidforums.com/)
- [Reddit r/rootingandroid](https://reddit.com/r/rootingandroid)

### Device-Specific Guides
- [Pixel Phone Help](https://support.google.com/pixelphone/)
- [LineageOS Wiki](https://wiki.lineageos.org/)
- [TWRP Devices](https://twrp.me/Devices/)

### Security & Privacy
- [GrapheneOS](https://grapheneos.org/) - Privacy-focused Android
- [CalyxOS](https://calyxos.org/) - Privacy by default
- [CopperheadOS](https://copperhead.co/) - Hardened Android

---

## ⚖️ Legal Disclaimer

Call recording laws vary by jurisdiction:

- **USA**: Federal law requires one-party consent (18 U.S.C. § 2511)
- **California**: Two-party consent required
- **UK**: One-party consent generally allowed
- **EU**: GDPR - must inform callers
- **Australia**: One-party consent (Federal) but varies by state

**Always comply with local laws. Inform callers where required.**

---

**Need Help?** Open an issue on [GitHub](../../issues) with:
- Device model
- Android version
- Root method used
- Error messages or logs

