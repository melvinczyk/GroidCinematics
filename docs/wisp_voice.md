# Wisp voice hearing

Players talk on Simple Voice Chat; the server turns it into text and the Wisp treats it like chat.

- `voice/VoiceEars` is a `@ForgeVoicechatPlugin` (voice chat is an optional dependency; `Wisps.voiceActive`/`voiceLeft` are the only hooks the rest of the mod touches, so nothing loads it unless voice chat is there).
- Mic packets (Opus, 48 kHz) -> `OpusDecoder` -> averaged 3:1 to 16 kHz -> Vosk recognizer per player on one worker thread (bounded queue; overload drops speech instead of lagging). An empty packet (key released) or Vosk's own pause detection ends an utterance; the text goes to `Wisps.hearVoice`.
- `WispTalk.voiceFix` puts back the slips of its name speech-to-text makes ("whisper", "wasp", "wish") at the start/end of a message only. After that it is routed exactly like chat (`Wisps.route`), including the conversation window, so "what's around me" works without saying "wisp" once it is talking to you.
- `voice/Vosk` is a minimal JNA binding (8 functions). No extra jar: JNA ships with Minecraft. The native library and the model are NOT in the mod jar; they live in `<config>/groidcinematics_vosk/{lib,model}` (set up by an operator running `/wisp voice setup` in game or console: it downloads them on the server itself, ~65 MB, Apache-2.0; needed because rented panels give no shell access). Reason for our own binding: the official Java wrapper registers every function at class init and its macOS build lacks one, and bundling 90 MB of natives would bloat the jar every client downloads.
- Privacy: audio is decoded in memory and discarded; nothing is stored or sent anywhere. Players are told at login; `/wisp voice off` opts out; `wispVoice=false` disables it server-wide.
- Not covered: whispering is transcribed like talking; other languages need another Vosk model.
