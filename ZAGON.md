# MacroCounter: zagon projekta

Navodila za prvi zagon aplikacije (faza Must). Projekt je Gradle projekt za Android Studio (Java, `minSdk 26`, `compileSdk 34`).

## 1. Firebase projekt

1. Odprite <https://console.firebase.google.com> in izberite **Add project** (npr. ime `macrocounter`). Google Analytics ni potreben (NFR-06), zato ga izklopite.
2. Projekt ostane na brezplačnem načrtu **Spark** (NFR-11).

## 2. Prijava z e-naslovom in geslom

1. V konzoli izberite **Build → Authentication → Get started**.
2. Na zavihku **Sign-in method** vklopite **Email/Password** (samo prvo stikalo, »Email link« ni potreben) in shranite.

## 3. Cloud Firestore

1. **Build → Firestore Database → Create database**.
2. Izberite lokacijo (npr. `eur3 (europe-west)`) in začnite v **production mode**. Pravila boste naložili v naslednjem koraku.

## 4. Pravila in indeksi

Datoteki `firestore.rules` in `firestore.indexes.json` sta v korenu repozitorija.

**Možnost A: Firebase CLI**

```bash
npm install -g firebase-tools
firebase login
firebase use --add            # izberite svoj projekt
firebase deploy --only firestore
```

Če `firebase.json` še ne obstaja, ga ustvarite v korenu repozitorija s to vsebino:

```json
{
  "firestore": {
    "rules": "firestore.rules",
    "indexes": "firestore.indexes.json"
  }
}
```

**Možnost B: konzola**

1. **Firestore Database → Rules**: prilepite celotno vsebino `firestore.rules` in tapnite **Publish**.
2. **Firestore Database → Indexes → Composite → Create index** trikrat:
   - zbirka `vnosi`: `datum` Ascending, `cas` Ascending, Query scope *Collection*,
   - zbirka `narocila`: `trgovecUid` Ascending, `ustvarjeno` Descending,
   - zbirka `narocila`: `uporabnikUid` Ascending, `ustvarjeno` Descending.

   Gradnja indeksa traja nekaj minut. Če indeks manjka, aplikacija ob prvem branju izpiše napako, Logcat pa vsebuje povezavo, ki indeks ustvari z enim klikom.

## 5. Android aplikacija in `google-services.json`

1. V nastavitvah projekta (zobnik → **Project settings**) v razdelku **Your apps** izberite ikono Android.
2. **Android package name**: `si.fri.macrocounter`. Vzdevek je poljuben, SHA-1 ni potreben.
3. Prenesite **`google-services.json`** in ga shranite v mapo **`app/`** (poleg `app/build.gradle`). Datoteka je v `.gitignore` in je ne objavljajte v repozitoriju.
4. Korake »Add Firebase SDK« preskočite, ker so odvisnosti že v `build.gradle`.

## 6. Android Studio

1. **File → Open** in izberite koren repozitorija (mapo, v kateri je `settings.gradle`).
2. Počakajte na **Gradle sync**. Projekt pričakuje Android Gradle Plugin 8.5.2 in Gradle 8.7 (`gradle/wrapper/gradle-wrapper.properties`).
   - V repozitoriju ni datotek `gradlew`, `gradlew.bat` in `gradle/wrapper/gradle-wrapper.jar`, ker jih ni bilo mogoče ustvariti brez Gradla. Android Studio za sync uporabi `gradle-wrapper.properties` in Gradle prenese sam. Za gradnjo iz ukazne vrstice jih ustvarite z ukazom `gradle wrapper --gradle-version 8.7` (potrebna je lokalna namestitev Gradla).
   - Če sync predlaga drugo različico AGP ali knjižnice, sprejmite predlog.
   - Gradle JDK naj bo 17 ali novejši (**Settings → Build Tools → Gradle → Gradle JDK**, privzeti »jbr-17/21« je ustrezen).
3. Zaženite konfiguracijo **app** na emulatorju (Pixel 8, API 34) ali na telefonu. Za skeniranje je potrebna kamera. V emulatorju lahko uporabite ročno polje za črtno kodo.
4. Teste poslovne logike zaženete z desnim klikom na `app/src/test/java` → **Run 'Tests in …'** ali z ukazom `./gradlew test`.

## 7. Testna računa in ponudba

1. **Trgovec**: v aplikaciji tapnite **Registracija**, izberite vlogo **Trgovec** in vnesite ime, e-naslov (npr. `joze@example.com`), geslo z vsaj 8 znaki, naziv **Trgovina Pri Jožetu**, naslov ter označite **prevzem** in/ali **dostava**. Po registraciji se odpre zaslon **Ponudba**.
2. Na zaslonu **Ponudba** tapnite **+** in dodajte nekaj izdelkov (črtno kodo skenirajte z ikono v polju ali jo vtipkajte):

   | Črtna koda | Naziv | Cena | Zaloga |
   |---|---|---|---|
   | 3838847012347 | Jogurt navadni 3,2 % | 0,89 | 10 |
   | 3835001234560 | Ovseni kosmiči | 2,49 | 3 |

3. Tapnite **Profil → Odjava**.
4. **Uporabnik**: **Registracija** z vlogo **Uporabnik** (npr. `jan@example.com`). Odpre se **Profil**: vnesite 80 kg, 180 cm, 22 let, m, zmerna, hujšanje in **Shrani** (cilj 2003 kcal).
5. Na zaslonu **Domov** tapnite **Skeniraj**, vnesite kodo `3838847012347` (ali jo skenirajte), izpolnite obrazec **Nov izdelek** (62 kcal; 3,4 / 4,7 / 3,2 g) in dodajte 200 g. Enako dodajte še `3831002003105` (mleko) in `3835001234560` (kosmiči).
6. **Seznam → Dodaj izdelek**: jogurt 4 kosi, mleko 1 kos, kosmiči 1 kos. **Naročilo** → izberite *Trgovina Pri Jožetu*, način *prevzem* in termin → **Oddaj naročilo**. Skupaj mora biti 6,05 €, mleko pa označeno »ni v ponudbi«.
7. Prijavite se kot trgovec in na zavihku **Naročila** naročilo potrdite (zaloga jogurta pade z 10 na 6), nato tapnite **Pripravljeno** in **Prevzeto**.
