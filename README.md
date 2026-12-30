# Marco — a personal build of WakeHermesClaw

An Android voice assistant for [Hermes Agent](https://github.com/NousResearch/hermes-agent), adapted for everyday use in Dutch (Flemish).

This is a modified version of [yuga-hashimoto/openclaw-assistant](https://github.com/yuga-hashimoto/openclaw-assistant) (MIT licence). For installation, pairing and all other features, see the [original README](README.original.md).

## What differs from the original

### Voice
- **Speech recognition through Gemini.** The app records your voice itself and has it transcribed by a plugin (`voice-transcribe`) on your Hermes server, so the Google API key stays on the server. If that fails, the app falls back to Android's speech recognition.
- **Better voice.** Google's speech engine by default, with the best voice for your language (Flemish when the language is plain `nl`).

### Conversations
- **Hermes remembers the conversation.** The app sends the session ID along, so a follow-up ("turn it off") is understood.
- **One chat per day**, shared by the side button and the chat screen. The next day a new one starts by itself.
- **Spoken questions are saved in the chat**, not only the answers.
- **Delete today's chats** with one button in the conversation list.
- **Old chats disappear by themselves** after 7 days without a message. This only deletes them on the phone, not on the server.

### Chat screen
- Links are clickable.
- A button to turn reading aloud on or off.

### Start page and look
- A calm, dark start page with everything on one screen: one big microphone button, four ready-made questions, today's conversation, side button, wake word, model and thinking level. Permissions and diagnostics are folded away at the bottom. The same colours on every screen, chat bubbles included.
- **Model choice** for the chat and the side button alike: Claude Haiku 5.5, Gemini Flash or Claude Sonnet 5.6. The model is named in each request, so the server settings stay as they are. Hermes needs keys for the providers you use.
- **Costs**: a rough price per question for the chosen model, and what Hermes estimates was spent today over all models.
- **Thinking level** (Low, Medium, High): tap it on the start page, or say "denkniveau hoog", "denk harder" or "denk sneller". It is sent along with each request to Hermes.

### Privacy and updates
- Firebase and Crashlytics are removed.
- The app never offers the original project's APK as an update.

## Building

With JDK 17 and the Android SDK:

```sh
./gradlew :app:assembleStandardDebug
```

The code contains no API keys or server addresses: you enter those in the app.

The `voice-transcribe` server plugin is not part of this repository. Without it, the app uses Android's speech recognition.

## Licence

MIT, like the original. See [LICENSE](LICENSE).
