# Libraries (serialization, Ktor, Coil, Media3, SQLDelight) bring their own rules.

# Keeps line numbers so Play Console can turn crash reports back into source lines.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Ktor refers to JVM-only debugging classes that Android does not have.
-dontwarn java.lang.management.**
-dontwarn org.slf4j.**
