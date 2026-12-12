# NetMax Pro Android // WireGuard Edition ProGuard Rules

# Preserve WireGuard tunnel JNI / GoBackend entry points
-keep class com.wireguard.android.backend.** { *; }
-keep class com.wireguard.config.** { *; }
-keep class com.wireguard.crypto.** { *; }

# Preserve ZXing QR decoder core classes
-keep class com.google.zxing.** { *; }

# Preserve line numbers for local crash diagnosis (no remote telemetry)
-keepattributes SourceFile,LineNumberTable
