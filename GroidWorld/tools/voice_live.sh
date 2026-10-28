#!/bin/sh
# Live "what does the Wisp hear" tool: speak into this computer's microphone and see the raw Whisper words, the Wisp's repair, and the command it takes it for.
# Usage: tools/voice_live.sh [--setup turbo|medium|small|base] [dir]    (first run: --setup turbo downloads Whisper, about 580 MB, into ~/.groid_whisper)
cd "$(dirname "$0")/.." || exit 1
CP="build/classes/java/main:build/resources/main"
for j in $(find ~/.gradle/caches -name 'forge-1.20.1*universal*.jar' -o -name 'gson-2*.jar' -o -name 'log4j-api-2*.jar' -o -name 'log4j-core-2*.jar' 2>/dev/null | head -8); do CP="$CP:$j"; done
exec java -cp "$CP" com.groid.cinematics.voice.VoiceLive "$@"
