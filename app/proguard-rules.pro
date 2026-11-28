# GALAXY MAP keeps its local JSON models through kotlinx.serialization generated serializers.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.galaxymap.app.data.model.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
