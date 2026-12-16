# Source this before building:  . scripts/env.sh  (copied from clock_a14)
# Keeps the SDK, Gradle caches and tool configs inside ~/Projects/playground/tools (see AGENTS.md).
T=/mnt/c_drive/Projects/playground/tools
export ANDROID_HOME=$T/android-sdk
export ANDROID_USER_HOME=$T/android-home
export GRADLE_USER_HOME=$T/gradle-home
export XDG_CONFIG_HOME=$T/xdg-config
export XDG_CACHE_HOME=$T/xdg-cache
# Use the already-installed Gradle (same version as the wrapper) instead of downloading it again.
alias gw="$T/gradle-9.9.4/bin/gradle"
