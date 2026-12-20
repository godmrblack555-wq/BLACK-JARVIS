BLACK JARVIS — ANDROID SOURCE PROJECT
=====================================

இதில் உள்ளவை:
- Tamil/English typed AI chat
- Android SpeechRecognizer மூலம் tap-to-talk
- Tamil text-to-speech reply (device voice availability-ஐப் பொறுத்தது)
- Chat context/history (app memory-ல் local session history)
- YouTube / WhatsApp / Chrome launch
- Porcupine built-in "JARVIS" wake-word integration
- Foreground microphone service + persistent notification

முக்கியமான உண்மைகள்:
1. இது SOURCE PROJECT ZIP; APK அல்ல. இந்த build இங்கு compile/test செய்யப்படவில்லை.
2. Wake word-க்கு Picovoice AccessKey தேவை. https://console.picovoice.ai/ இல் account உருவாக்கி key பெறவும்.
3. OpenAI chat-க்கு OpenAI API key தேவை; API usage கட்டணம் இருக்கலாம். API key-ஐ யாரிடமும் share செய்ய வேண்டாம். App-இல் உள்ள local setting-ல் மட்டும் உள்ளிடவும்.
4. "JARVIS" built-in wake word பயன்படுத்தப்படுகிறது. "Hey Jarvis" custom phrase வேண்டும் என்றால் Picovoice Console-ல் Android .ppn model உருவாக்கி assets-ல் சேர்த்து code-ஐ மாற்ற வேண்டும்.
5. Android 14+ microphone foreground service-க்கு user permission மற்றும் visible notification அவசியம். சில phone-களில் battery saver/background restrictions காரணமாக screen-off listening நிறுத்தப்படலாம். இது எல்லா phone-களிலும் உறுதி செய்யப்பட்டதல்ல.
6. Wake word கண்டறிந்தால் notification வரும்; பாதுகாப்பு/Android background-launch கட்டுப்பாடுகள் காரணமாக app தானாக screen-ஐத் திறக்காது. Notification-ஐ tap செய்து பேசவும்.
7. இது ஒரு ஆரம்ப ஒருங்கிணைப்பு. Production-ready பாதுகாப்பு, API-key encryption, background OEM testing, crash testing இன்னும் தேவை.

BUILD:
- Android Studio-ல் இந்த project folder-ஐ open செய்யவும்.
- Gradle sync செய்யவும்.
- local.properties அல்லது Gradle user properties-ல் PICOVOICE_ACCESS_KEY அமைக்கவும்:
  PICOVOICE_ACCESS_KEY=உங்கள்_key
- Build > Build APK(s)
- முதலில் app open செய்து microphone permission கொடுக்கவும்.
- OpenAI API key-ஐ app-ல் SET OPENAI API KEY வழியாக சேர்க்கவும்.
- Wake word பயன்படுத்த START / STOP JARVIS WAKE WORD அழுத்தவும்.

இது Android Studio/Gradle build செய்யக்கூடிய source layout. இந்த ZIP-ல் APK இல்லை.


JARVIS VOICE:
- Speech output uses a JARVIS-inspired calm, lower-pitched, slower delivery.
- English responses prefer an installed offline English voice and try a voice whose name indicates male when Android exposes that metadata.
- Tamil responses use the phone's installed Tamil TTS voice with a slightly lower pitch.
- The exact cinematic JARVIS voice is not included or cloned. Android's installed TTS engine determines the actual voice quality.
- For a different voice, install/configure a preferred Text-to-Speech voice engine in Android Settings > Accessibility / Text-to-speech output (menu wording varies by phone).
