# MacroCounter

Android aplikacija (Java) za spremljanje dnevnega vnosa kalorij in makrohranil. Izdelke uporabnik dodaja s skeniranjem črtne kode, hranilne vrednosti vpiše samo ob prvem skeniranju. Iz skeniranih izdelkov sestavi nakupovalni seznam in ga odda kot naročilo pri lokalnem trgovcu. Napredne funkcije (zgodovina vseh dni, graf napredka) so del naročnine Premium.

Seminarska naloga pri predmetu Elektronsko in mobilno poslovanje (2026/27).

## Člani

- Jan Tavčar Kukanja
- Sašo Simčič

## Dokumentacija

- [Funkcionalna specifikacija](docs/SPECIFIKACIJA.md)

## Tehnologije

- Android (Java), `minSdk 26`
- Firebase Authentication in Cloud Firestore
- CameraX in ML Kit Barcode Scanning
- AndroidX Navigation in Lifecycle (ViewModel, LiveData), Material Components
- MPAndroidChart

## Stanje

Faza specifikacije (različica dokumenta 0.1). Koda aplikacije bo dodana v mapo `app/`.

## Zagon

Navodila bodo dodana skupaj s kodo. Datoteke `app/google-services.json` ni v repozitoriju (glej `.gitignore`), ustvari se jo v konzoli Firebase za projekt MacroCounter.
