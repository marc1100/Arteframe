# Keep Android entry points (Activities, Services, Providers, Receivers)
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.app.Application

# Keep data models used in SharedPreferences JSON serialization
-keep class com.mark1100.arteframe.Painting { *; }
-keep class com.mark1100.arteframe.AppSettings { *; }
-keep class com.mark1100.arteframe.ReleaseInfo { *; }

# OkHttp: keep public API and internal classes accessed reflectively (prevents IllegalAccessError on obfuscation)
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-keep class okio.** { *; }
-keep interface okio.** { *; }

# Coil: keep image loading pipeline
-keep class coil.** { *; }
-keep interface coil.** { *; }

# Coroutines metadata used by OkHttp's TaskRunner
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }
