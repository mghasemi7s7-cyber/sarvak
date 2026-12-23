# Sarvak ProGuard / R8 rules
-dontobfuscate
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class ir.sarvak.app.data.model.** { *; }
-keep class ir.sarvak.app.data.remote.** { *; }
-keep class org.json.** { *; }
-keep class androidx.biometric.** { *; }
