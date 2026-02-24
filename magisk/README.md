# Magisk Module for Call Screening App

This Magisk module installs the Call Screening App as a privileged system app, enabling it to access call audio streams.

## What This Does

1. **Moves APK to system partition**: Copies the installed app from `/data/app/` to `/system/priv-app/`
2. **Grants system permissions**: App gets `CAPTURE_AUDIO_OUTPUT` permission
3. **Sets proper permissions**: Configures correct file permissions and SELinux context
4. **Removes user copy**: Uninstalls the regular app copy to avoid conflicts

## Requirements

- **Rooted device** with Magisk v23.0+
- **Android 10** (API 29) or higher
- **Call Screening App APK** installed first

## Installation

### Method 1: Automatic (Recommended)

1. Install `CallScreeningApp.apk` normally on your device
2. Download the Magisk module zip file
3. Open Magisk Manager → Modules → Install from storage
4. Select the module zip file
5. Reboot your device

### Method 2: Recovery Mode

1. Install `CallScreeningApp.apk` normally
2. Download the Magisk module zip file
3. Boot into recovery (TWRP, Lineage Recovery, etc.)
4. Flash the module zip
5. Reboot

## Verification

After reboot, verify the installation:

```bash
# Check if app exists in system partition
adb shell
su
ls -l /system/priv-app/CallScreeningApp/

# Should show:
# -rw-r--r-- root     root       12345678 2024-01-15 CallScreeningApp.apk
# drwxr-xr-x root     root              2024-01-15 lib
```

## What Gets Installed

```
/system/priv-app/CallScreeningApp/
├── CallScreeningApp.apk
└── lib/
    ├── arm64-v8a/
    │   └── libvosk.so
    └── armeabi-v7a/
        └── libvosk.so
```

## Permissions Granted

When installed as a system app, the app gets access to:

- `CAPTURE_AUDIO_OUTPUT` - Capture call audio
- `CONTROL_INCALL_EXPERIENCE` - Control in-call UI
- `BIND_INCALL_SERVICE` - Bind to in-call service
- `BIND_SCREENING_SERVICE` - Screen incoming calls
- `READ_PRIVILEGED_PHONE_STATE` - Access phone state

## Uninstallation

### Via Magisk Manager

1. Open Magisk Manager
2. Go to Modules
3. Find "Call Screening System App"
4. Click uninstall
5. Reboot

### Manual Removal

```bash
adb shell
su
rm -rf /system/priv-app/CallScreeningApp
reboot
```

## Troubleshooting

### "App not found" error

**Cause**: APK is not installed

**Solution**: Install the Call Screening App APK first, then flash the module

### App doesn't appear after reboot

**Cause**: System partition not mounted or incorrect permissions

**Solution**: 
```bash
adb shell
su
mount -o remount,rw /system
ls -l /system/priv-app/CallScreeningApp/
```

### "Permission denied" errors

**Cause**: SELinux context not set correctly

**Solution**:
```bash
adb shell
su
restorecon -R /system/priv-app/CallScreeningApp
reboot
```

### Module installation fails

**Cause**: Magisk version too old or incompatible device

**Solution**: 
- Update Magisk to latest version
- Check device compatibility
- Verify Android version is 10+

## Building the Module

To create a distributable module zip:

```bash
# Create module structure
mkdir -p magisk_module
cd magisk_module

# Copy service script
cp ../magisk/service.sh .

# Create module.prop
cat > module.prop << 'EOF'
id=call_screening_magisk
name=Call Screening System App
version=v1.0.0
versionCode=1
author=CallScreeningApp
description=Installs Call Screening App as privileged system app
EOF

# Create zip
zip -r ../call_screening_magisk_v1.0.0.zip .
```

## Systemless vs System Installation

This module uses **systemless** installation (Magisk's default):
- Changes are reversible
- Doesn't modify actual system partition
- Safer for testing and development

If you prefer **true system installation**, manual method is required (see INSTALLATION.md).

## Safety & Risks

✅ **Safe**: Systemless installation is reversible  
✅ **No warranty void**: If using systemless root (Magisk)  
✅ **No bootloops**: Proper error handling and checks  

⚠️ **Risks**: 
- Removing module requires uninstalling app
- May not work on all custom ROMs
- System app installation is advanced usage

## Module Structure

```
call_screening_magisk.zip
├── META-INF/
│   └── com/
│       └── google/
│           └── android/
│               ├── update-binary      # Installation script
│               └── updater-script     # Metadata
├── system/                            # Files to install (auto-generated)
└── module.prop                        # Module metadata
```

## Version History

- **v1.0.0** - Initial release
  - Basic system app installation
  - Android 10+ support
  - SELinux context handling

## Support

- **Issues**: [GitHub Issues](https://github.com/yourusername/call-screening-app/issues)
- **XDA Thread**: [Link to XDA thread]
- **Discord**: [Join our Discord]

## License

This module is part of the Call Screening App project, licensed under GPL v3.

## Acknowledgments

- [Magisk](https://github.com/topjohnwu/Magisk) - Systemless root implementation
- [Magisk Module Template](https://github.com/topjohnwu/Magisk/tree/master/docs/sample)

---

**Note**: This module requires understanding of Android root and system modifications. Use at your own risk.
