-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class me.preonic.clearline.domain.model.**$$serializer { *; }
-keepclassmembers class me.preonic.clearline.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class me.preonic.clearline.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
