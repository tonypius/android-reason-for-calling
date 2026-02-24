id=call_screening_magisk
name=Call Screening System App
version=v1.0.0
versionCode=1
author=CallScreeningApp
description=Installs Call Screening App as a privileged system app to enable call audio capture. Requires the Call Screening APK to be installed first.
updateJson=https://github.com/yourusername/call-screening-app/releases/latest/module.json

## System app installation
## This module moves the installed app to /system/priv-app/ and sets proper permissions

SKIPUNZIP=0

# Print module info
print_modname() {
  ui_print " "
  ui_print "  *************************************"
  ui_print "  *   Call Screening System Module     *"
  ui_print "  *   v1.0.0                          *"
  ui_print "  *************************************"
  ui_print " "
}

# Check if app is installed
check_app() {
  ui_print "- Checking if Call Screening App is installed..."
  
  if [ ! -f "/data/app/com.callscreening.app*/base.apk" ]; then
    ui_print " "
    ui_print "  ERROR: Call Screening App not found!"
    ui_print "  Please install the APK first, then flash this module."
    ui_print " "
    abort "Installation cancelled"
  fi
  
  ui_print "- App found, proceeding with installation..."
}

# Create system directories
create_sys_dirs() {
  ui_print "- Creating system directories..."
  
  mkdir -p /system/priv-app/CallScreeningApp
  mkdir -p /system/priv-app/CallScreeningApp/lib
  
  ui_print "- Directories created"
}

# Copy APK to system partition
copy_apk() {
  ui_print "- Copying APK to system partition..."
  
  # Find the installed APK
  APK_PATH=$(find /data/app -name "base.apk" -path "*/com.callscreening.app/*" | head -n 1)
  
  if [ -z "$APK_PATH" ]; then
    ui_print "  ERROR: Could not find APK"
    abort "Installation failed"
  fi
  
  ui_print "- Found APK at: $APK_PATH"
  
  # Copy APK
  cp -f "$APK_PATH" /system/priv-app/CallScreeningApp/CallScreeningApp.apk
  
  # Copy native libraries if they exist
  if [ -d "/data/app/com.callscreening.app*/lib" ]; then
    ui_print "- Copying native libraries..."
    cp -rf /data/app/com.callscreening.app*/lib/* /system/priv-app/CallScreeningApp/lib/
  fi
}

# Set proper permissions
set_permissions() {
  ui_print "- Setting permissions..."
  
  # APK permissions
  chmod 644 /system/priv-app/CallScreeningApp/CallScreeningApp.apk
  chown root:root /system/priv-app/CallScreeningApp/CallScreeningApp.apk
  
  # Library permissions
  if [ -d "/system/priv-app/CallScreeningApp/lib" ]; then
    chmod -R 755 /system/priv-app/CallScreeningApp/lib
    chown -R root:root /system/priv-app/CallScreeningApp/lib
  fi
  
  # Directory permissions
  chmod 755 /system/priv-app/CallScreeningApp
  
  ui_print "- Permissions set"
}

# Set SELinux context
set_selinux() {
  if [ -d "/sys/fs/selinux" ]; then
    ui_print "- Setting SELinux context..."
    
    # Set proper SELinux context for system app
    restorecon -R /system/priv-app/CallScreeningApp
    
    ui_print "- SELinux context set"
  fi
}

# Remove from user partition
remove_user_app() {
  ui_print "- Removing app from user partition..."
  
  # This will be done on next reboot by Android system
  # But we can try to remove it now
  pm uninstall com.callscreening.app 2>/dev/null || true
  
  ui_print "- App will be removed from /data on next boot"
}

# Main installation
on_install() {
  ui_print " "
  ui_print "- Starting installation..."
  ui_print " "
  
  # Check Android version
  if [ "$API" -lt 29 ]; then
    ui_print " "
    ui_print "  ERROR: This module requires Android 10 (API 29) or higher"
    ui_print "  Your device: Android $API"
    ui_print " "
    abort "Installation cancelled"
  fi
  
  # Run installation steps
  check_app
  create_sys_dirs
  copy_apk
  set_permissions
  set_selinux
  remove_user_app
  
  ui_print " "
  ui_print "- Installation completed successfully!"
  ui_print " "
  ui_print "  Please reboot your device to complete the installation."
  ui_print "  After reboot, open Call Screening App to set up permissions."
  ui_print " "
}

# Cleanup on uninstall
on_uninstall() {
  ui_print "- Removing Call Screening App from system partition..."
  
  rm -rf /system/priv-app/CallScreeningApp
  
  ui_print "- App removed from system"
}

# Module is enabled
on_enable() {
  ui_print "- Module enabled"
}

# Module is disabled
on_disable() {
  ui_print "- Module disabled (app will not be loaded on next boot)"
}
