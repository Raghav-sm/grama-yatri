# Add project specific ProGuard rules here.

# Firebase Realtime Database
-keepattributes Signature
-keepattributes *Annotation*
-keepclassmembers class com.gramayatri.data.model.** {
    *;
}

# Keep data model classes for Firebase deserialization
-keep class com.gramayatri.data.model.** { *; }
-keep class com.google.firebase.** { *; }
