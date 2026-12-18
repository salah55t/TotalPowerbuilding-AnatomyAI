# R8 rules for Total Power & Anatomy AI.
# The release build enables minification + resource shrinking; these rules keep
# what reflection needs (kotlinx.serialization) while everything else is shrunk.

# --- kotlinx.serialization -------------------------------------------------
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Generated serializers for this package (com.totalpower.anatomy).
-keep,includedescriptorclasses class com.totalpower.anatomy.**$$serializer { *; }
-keepclassmembers class com.totalpower.anatomy.** {
    *** Companion;
}
-keepclasseswithmembers class com.totalpower.anatomy.** {
    kotlinx.serialization.KSerializer serializer(...);
}
