# Keep AIDL and Shizuku UserService classes
-keep class com.debloatmyphone.app.core.ShellUserService { *; }
-keep interface com.debloatmyphone.app.IShellService { *; }
-keep class com.debloatmyphone.app.IShellService$Stub { *; }
