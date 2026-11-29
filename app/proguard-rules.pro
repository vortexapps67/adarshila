# AADHARSHILA Institute Management App Proguard Rules
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.aadharshila.institute.data.model.** { *; }
