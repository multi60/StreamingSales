# Keep Room entities
-keep class com.streaming.sales.data.database.entity.** { *; }

# Keep Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }

# Keep Apache POI
-keep class org.apache.poi.** { *; }

# Keep iText
-keep class com.itextpdf.** { *; }
