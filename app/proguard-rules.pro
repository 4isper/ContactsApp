# Glance pulls androidx.work transitively; WorkManager 2.7.1 instantiates its
# Room database by reflecting on the generated WorkDatabase_Impl class name.
# R8 full mode renames that class (nothing references it directly), so the
# startup initializer crashes before any activity shows. Keep the generated
# implementation and its name.
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class androidx.work.impl.WorkDatabase { <init>(); }

# InputMergerFactory creates the merger by class name via Class.newInstance(), so
# nothing references the constructor directly. WorkManager 2.7.1 keeps the class
# but not its constructor, and R8 full mode removes the unused <init> — every
# worker then fails with InstantiationException. In Glance 1.2 a widget session
# runs in a WorkManager worker, so widget updates silently fell back to the
# initialLayout (an empty widget) in release builds. WorkManager 2.12 ships this
# rule itself; the version resolved here is 2.7.1.
-keepclassmembers class * extends androidx.work.InputMerger {
    <init>();
}
