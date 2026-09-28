# Сохранённое состояние курса читается через kotlinx.serialization:
# сериализаторы и их поля не должны переименовываться/удаляться.
-keepattributes *Annotation*, InnerClasses, Signature, SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile

-keepclassmembers @kotlinx.serialization.Serializable class me.ivanosh.tabex.** {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class me.ivanosh.tabex.**$$serializer { *; }
-keepclassmembers enum me.ivanosh.tabex.domain.** { *; }
