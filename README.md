# Marco — eigen versie van WakeHermesClaw

Een Android-spraakassistent voor [Hermes Agent](https://github.com/NousResearch/hermes-agent), aangepast voor dagelijks gebruik in het Nederlands (Vlaams).

Dit is een aangepaste versie van [yuga-hashimoto/openclaw-assistant](https://github.com/yuga-hashimoto/openclaw-assistant) (MIT-licentie). Alles over installatie, koppelen en de overige functies staat in de [originele README](README.original.md).

## Wat is er anders dan het origineel

### Spraak
- **Spraakherkenning via Gemini.** De app neemt zelf op en laat de opname uitschrijven door een plugin (`voice-transcribe`) op je Hermes-server. De Google-sleutel blijft op de server. Lukt dat niet, dan valt de app terug op de spraakherkenning van Android.
- **Betere stem.** Standaard de spraakmotor van Google, met de beste stem voor je taal (Vlaams als de taal gewoon `nl` is).

### Gesprekken
- **Hermes onthoudt het gesprek.** De app stuurt de gespreks-id mee, zodat een vervolgvraag ("zet hem uit") begrepen wordt.
- **Eén chat per dag**, gedeeld door de zijknop en het chatscherm. De volgende dag begint vanzelf een nieuwe.
- **Gesproken vragen staan in de chat**, niet alleen de antwoorden.
- **Chats van vandaag wissen** met één knop in de gesprekkenlijst.
- **Oude chats verdwijnen vanzelf** als er 7 dagen niets in gezegd is. Dit wist alleen op de telefoon, niet op de server.

### Chatscherm
- Links zijn aanklikbaar.
- Een knop om voorlezen in de chat aan of uit te zetten.

### Privacy en updates
- Firebase en Crashlytics zijn verwijderd.
- De app biedt nooit de APK van het origineel aan als update.

## Bouwen

Met JDK 17 en de Android SDK:

```sh
./gradlew :app:assembleStandardDebug
```

Er zitten geen API-sleutels of serveradressen in de code: die vul je zelf in de app in.

De plugin `voice-transcribe` voor de server zit niet in deze repository. Zonder die plugin werkt de app met de spraakherkenning van Android.

## Licentie

MIT, zoals het origineel. Zie [LICENSE](LICENSE).
