# MacroCounter: funkcionalna specifikacija

| | |
|---|---|
| **Člani** | Jan Tavčar Kukanja, Sašo Simčič |
| **Repozitorij** | https://github.com/Jank1y/macrocounter |
| **Platforma in orodja** | Android (Java), Android Studio; Firebase Authentication in Cloud Firestore; CameraX in ML Kit Barcode Scanning |
| **Različica dokumenta** | 0.2, 2026-12-14 |

---

## 1. Uvod

### 1.1 Namen

MacroCounter je Android aplikacija za spremljanje dnevnega vnosa kalorij in makrohranil (beljakovine, ogljikovi hidrati, maščobe) za posameznike, ki želijo shujšati, ohranjati težo ali pridobivati maso. Izdelke dodajajo s skeniranjem črtne kode, hranilne vrednosti pa vpišejo samo ob prvem skeniranju posameznega izdelka. Iz že skeniranih izdelkov uporabnik sestavi nakupovalni seznam in ga odda kot naročilo pri lokalnem trgovcu, ki ima v aplikaciji svojo ponudbo in obdeluje naročila.

Aplikacija pokriva dva poslovna procesa: naročanje pri trgovcu s statusi naročila (uporabnik, trgovec) in naročnino Premium na napredne funkcije.

### 1.2 Uporabniki

| Vloga | Opis |
|---|---|
| Uporabnik | Odrasla oseba, ki beleži, kaj je pojedla, želi videti preostale kalorije in makrohranila za dan ter naročiti izdelke s svojega seznama pri trgovcu. |
| Trgovec | Lokalni prodajalec (npr. mala trgovina ali kmetija), ki v aplikaciji objavi ponudbo izdelkov s ceno in zalogo ter potrjuje in pripravlja prejeta naročila. |

### 1.3 Obseg

**Aplikacija omogoča:**

- registracijo in prijavo z e-naslovom in geslom, v vlogi uporabnika ali trgovca,
- izračun dnevnega cilja kalorij in makrohranil iz teže, višine, starosti, spola, aktivnosti in cilja,
- skeniranje črtne kode s kamero, shranitev hranilnih vrednosti ob prvem skeniranju in samodejni prikaz ob naslednjih,
- dnevnik zaužitega s sprotnim seštevkom in preostankom za dan, zgodovino in graf napredka (Premium),
- nakupovalni seznam iz skeniranih izdelkov in oddajo naročila pri izbranem trgovcu (prevzem ali dostava),
- trgovcu upravljanje ponudbe in zaloge ter obdelavo naročil po statusih,
- naročnino Premium s simuliranim plačilom,
- brisanje računa z vsemi osebnimi podatki.

**Izven obsega** (v tej različici aplikacija tega ne dela):

- pravo plačilo naročnine (Google Play Billing, Stripe) in samodejna obnova ali preklic naročnine,
- plačilo naročil v aplikaciji (trgovec in kupec se plačilo dogovorita ob prevzemu ali dostavi),
- skupna baza izdelkov, ki si jo delijo vsi uporabniki,
- iskanje izdelkov v zunanji bazi (npr. Open Food Facts),
- različica za iOS,
- načrtovanje obrokov in recepti,
- preverjanje identitete trgovcev, zemljevid trgovin in sledenje dostavi.

### 1.4 Slovar pojmov

| Pojem | Pomen v tej aplikaciji |
|---|---|
| Črtna koda | Številka izdelka v obliki EAN-13, EAN-8, UPC-A ali UPC-E (8, 12 ali 13 števk), ki je ključ izdelka v bazi izdelkov. |
| Izdelek | Zapis v uporabnikovi bazi izdelkov: črtna koda, ime in hranilne vrednosti na 100 g (ali 100 ml). Vsak uporabnik ima svojo bazo. |
| Vnos | Zaužita količina izdelka v dnevniku, s kalorijami in makrohranili, izračunanimi ob vnosu. |
| Makrohranila | Beljakovine, ogljikovi hidrati (OH) in maščobe, v gramih. |
| Dnevni cilj | Izračunane kalorije (kcal) in makrohranila (g), ki jih uporabnik naj bi zaužil v enem dnevu. |
| Ponudba | Izdelek, ki ga trgovec prodaja: črtna koda, naziv, cena v centih, zaloga v kosih. |
| Naročilo | Nabor postavk iz ponudbe enega trgovca z načinom (prevzem ali dostava), terminom in statusom. |
| Status naročila | Novo, Potrjeno, Pripravljeno, Prevzeto, Dostavljeno, Zavrnjeno ali Preklicano (diagram v razdelku 8.4). |
| Premium | Plačljiva različica: zgodovina starejša od 7 dni in graf napredka. Osnovna različica je brezplačna. |

---

## 2. Funkcionalne zahteve

**Prioritete (MoSCoW):** **Must**: brez tega aplikacija nima smisla, mora delovati na zagovoru. **Should**: pomembno, naredimo, če je le mogoče. **Could**: dobrodošlo, če ostane čas. **Won't**: zavestno izpuščeno.

| Oznaka | Zgodba | Prioriteta |
|---|---|---|
| US-01 | Registracija in prijava | Must |
| US-02 | Profil in dnevni cilj | Must |
| US-03 | Skeniranje izdelka in prvi vnos hranilnih vrednosti | Must |
| US-04 | Ročni vnos črtne kode | Should |
| US-05 | Dnevnik zaužitega | Must |
| US-06 | Zgodovina in napredek | Should |
| US-07 | Nakupovalni seznam | Must |
| US-08 | Oddaja naročila pri trgovcu | Must |
| US-09 | Trgovec: ponudba | Must |
| US-10 | Trgovec: obdelava naročil | Must |
| US-11 | Moja naročila: spremljanje in preklic | Should |
| US-12 | Naročnina Premium | Should |
| US-13 | Brisanje računa | Should |
| US-14 | E-poštno obvestilo o statusu naročila | Could |

**Stanje implementacije (različica 0.2):** implementirane so vse zgodbe Must in US-04. US-11 je implementirana delno: zaslon »Moja naročila« prikazuje naročila in statuse, preklic in sprotno osveževanje pa nista implementirana. US-06, US-12, US-13 in US-14 niso implementirane in ostajajo kot načrt za naslednjo različico. Zasloni »Zgodovina« in »Naročnina« v razdelku 4 so zato označeni kot neimplementirani. Stanje po zgodbah je v razdelku 9.

### US-01: Registracija in prijava

**Kot** obiskovalec **želim** ustvariti račun v vlogi uporabnika ali trgovca in se prijaviti, **da** so moji podatki shranjeni in dostopni samo meni.

**Prioriteta:** Must

```gherkin
Scenario: Uspešna registracija uporabnika
  Given je odprt zaslon »Prijava« in račun z e-naslovom jan@example.com ne obstaja
  When izbere »Registracija« in vlogo »Uporabnik«, vnese ime »Jan«, e-naslov »jan@example.com« in geslo z 8 ali več znaki
  Then se ustvari račun in odpre se zaslon »Profil« (US-02)

Scenario: Uspešna registracija trgovca
  Given je odprt zaslon »Registracija«
  When izbere vlogo »Trgovec«, vnese ime, e-naslov, geslo, naziv trgovine »Trgovina Pri Jožetu«, naslov in način »prevzem« ali »dostava«
  Then se ustvari račun in dokument trgovine ter odpre se zaslon »Ponudba« (US-09)

Scenario: Geslo je prekratko
  Given je odprt zaslon »Registracija«
  When vnese geslo s 7 znaki in tapne »Ustvari račun«
  Then se izpiše »Geslo mora imeti vsaj 8 znakov« in račun se ne ustvari

Scenario: Napačno geslo pri prijavi
  Given račun z e-naslovom jan@example.com obstaja
  When se prijavi z e-naslovom jan@example.com in napačnim geslom
  Then se izpiše »Napačen e-naslov ali geslo« in zaslon »Prijava« ostane odprt
```

### US-02: Profil in dnevni cilj

**Kot** uporabnik **želim** vnesti težo, višino, starost, spol, aktivnost in cilj, **da** aplikacija izračuna moj dnevni cilj kalorij in makrohranil.

**Prioriteta:** Must

```gherkin
Scenario: Izračun cilja za hujšanje
  Given je odprt zaslon »Profil«
  When vnese težo 80 kg, višino 180 cm, starost 22, spol »m«, aktivnost »zmerna« in cilj »hujšanje« ter tapne »Shrani«
  Then se prikaže dnevni cilj 2003 kcal, beljakovine 144 g, ogljikovi hidrati 231 g in maščobe 56 g (izračun v razdelku 8.5)

Scenario: Vrednost izven dovoljenega območja
  Given je odprt zaslon »Profil«
  When vnese težo 20 kg in tapne »Shrani«
  Then se izpiše »Teža mora biti med 30 in 300 kg« in profil se ne shrani

Scenario: Izračunani cilj je pod spodnjo mejo
  Given je odprt zaslon »Profil«
  When vnese težo 50 kg, višino 160 cm, starost 30, spol »ž«, aktivnost »nizka« in cilj »hujšanje«
  Then je dnevni cilj 1200 kcal in prikaže se opozorilo »Cilj je zvišan na najmanj 1200 kcal«
```

### US-03: Skeniranje izdelka in prvi vnos hranilnih vrednosti

**Kot** uporabnik **želim** s kamero prebrati črtno kodo izdelka in ob prvem skeniranju vnesti hranilne vrednosti, **da** jih pri naslednjih skeniranjih ni treba več vpisovati.

**Prioriteta:** Must

```gherkin
Scenario: Znan izdelek
  Given je v bazi izdelkov uporabnika črtna koda 3838847012347 z imenom »Jogurt navadni 3,2 %«
  When na zaslonu »Skener« usmeri kamero v to črtno kodo
  Then se odpre zaslon »Dodaj zaužito« z imenom in hranilnimi vrednostmi izdelka, brez vnosa vrednosti

Scenario: Neznan izdelek, prvi vnos
  Given črtne kode 3838847012347 ni v bazi izdelkov uporabnika
  When jo skenira ter v obrazcu »Nov izdelek« vnese ime »Jogurt navadni 3,2 %«, energijo 62 kcal, beljakovine 3,4 g, ogljikove hidrate 4,7 g in maščobe 3,2 g (na 100 g) ter tapne »Shrani izdelek«
  Then se izdelek shrani in odpre se zaslon »Dodaj zaužito«

Scenario: Vsota makrohranil presega 100 g
  Given je odprt obrazec »Nov izdelek«
  When vnese beljakovine 60 g, ogljikove hidrate 50 g in maščobe 5 g na 100 g
  Then se izpiše »Vsota makrohranil ne sme presegati 100 g na 100 g izdelka« in izdelek se ne shrani

Scenario: Popravek vrednosti izdelka
  Given je v dnevniku vnos izdelka z 62 kcal na 100 g in je odprt zaslon »Dodaj zaužito« za ta izdelek
  When tapne »Uredi izdelek« in spremeni energijo na 64 kcal
  Then novi vnosi uporabljajo 64 kcal na 100 g, obstoječi vnosi v dnevniku pa ostanejo nespremenjeni
```

### US-04: Ročni vnos črtne kode

**Kot** uporabnik **želim** črtno kodo vnesti ročno, **da** lahko dodam izdelek, kadar kamera ni na voljo ali koda ni berljiva.

**Prioriteta:** Should

```gherkin
Scenario: Dovoljenje za kamero je zavrnjeno
  Given aplikacija še nima dovoljenja CAMERA
  When tapne »Skeniraj« in dovoljenje zavrne
  Then se izpiše »Za skeniranje potrebujemo kamero« in prikaže se polje »Vnesi črtno kodo ročno«

Scenario: Ročni vnos veljavne kode
  Given je prikazano polje za ročni vnos
  When vnese 3838847012347 in tapne »Potrdi«
  Then se nadaljuje enako kot po skeniranju (US-03)

Scenario: Neveljavna kontrolna številka
  Given je prikazano polje za ročni vnos
  When vnese 3838847012340
  Then se izpiše »Črtna koda ni veljavna« in izdelek se ne išče
```

### US-05: Dnevnik zaužitega

**Kot** uporabnik **želim** dodati zaužito količino izdelka v dnevnik in videti, koliko kalorij in makrohranil mi še ostane, **da** ostanem znotraj dnevnega cilja.

**Prioriteta:** Must

```gherkin
Scenario: Dodajanje vnosa
  Given je odprt zaslon »Dodaj zaužito« za izdelek z 62 kcal, 3,4 g beljakovin, 4,7 g OH in 3,2 g maščob na 100 g
  When vnese količino 200 g in tapne »Dodaj v dnevnik«
  Then se shrani vnos s 124 kcal, 6,8 g beljakovin, 9,4 g OH in 6,4 g maščob in zaslon »Domov« prikaže te vrednosti v dnevnem seštevku

Scenario: Količina izven območja
  Given je odprt zaslon »Dodaj zaužito«
  When vnese količino 0 ali 5001
  Then se izpiše »Količina mora biti med 1 in 5000« in vnos se ne shrani

Scenario: Presežen dnevni cilj
  Given je dnevni cilj 2003 kcal in je danes zaužitih 1950 kcal
  When doda vnos s 124 kcal
  Then zaslon »Domov« prikaže »Presežek: 71 kcal«

Scenario: Izbris vnosa
  Given je danes v dnevniku vnos »Jogurt navadni 3,2 %, 200 g«
  When ga na zaslonu »Domov« podrsa v stran in potrdi izbris
  Then vnos izgine in dnevni seštevek se zmanjša za 124 kcal
```

### US-06: Zgodovina in napredek

**Kot** uporabnik **želim** videti zgodovino vnosov in napredek, **da** ocenim, ali dosegam cilj.

**Prioriteta:** Should

```gherkin
Scenario: Brezplačna različica
  Given ima uporabnik status naročnine »brezplačna«
  When odpre zaslon »Zgodovina«
  Then se prikaže seznam zadnjih 7 dni (danes in 6 prejšnjih) s kalorijami in makrohranili za vsak dan, pod njim pa »Starejša zgodovina je na voljo v različici Premium« z gumbom »Naročnina«

Scenario: Različica Premium
  Given ima uporabnik status naročnine »premium«
  When na zaslonu »Zgodovina« izbere obdobje »30 dni«
  Then se prikaže graf zaužitih kalorij na dan s črto trenutnega dnevnega cilja

Scenario: Dan brez vnosov
  Given za dan 2026-12-10 ni nobenega vnosa
  When odpre zaslon »Zgodovina«
  Then je pri tem dnevu izpisano »Ni vnosov« in 0 kcal
```

### US-07: Nakupovalni seznam

**Kot** uporabnik **želim** iz že skeniranih izdelkov sestaviti nakupovalni seznam, **da** ga lahko oddam kot naročilo.

**Prioriteta:** Must

```gherkin
Scenario: Dodajanje izdelka na seznam
  Given je v bazi izdelkov »Jogurt navadni 3,2 %« in je seznam prazen
  When na zaslonu »Seznam« tapne »Dodaj izdelek«, izbere ta izdelek in vnese 4 kose
  Then je na seznamu ena postavka »Jogurt navadni 3,2 %, 4 kosi«

Scenario: Izdelek je že na seznamu
  Given je na seznamu »Jogurt navadni 3,2 %, 4 kosi«
  When ga ponovno doda z 2 kosoma
  Then je na seznamu ena postavka s 6 kosi

Scenario: Baza izdelkov je prazna
  Given uporabnik še ni skeniral nobenega izdelka
  When tapne »Dodaj izdelek«
  Then se izpiše »Najprej skenirajte kakšen izdelek« in gumb »Skeniraj«

Scenario: Odstranitev postavke
  Given je na seznamu postavka »Jogurt navadni 3,2 %«
  When jo podrsa v stran
  Then postavka izgine s seznama
```

### US-08: Oddaja naročila pri trgovcu

**Kot** uporabnik **želim** seznam oddati kot naročilo pri izbranem trgovcu, **da** izdelke prevzamem ali mi jih dostavijo.

**Prioriteta:** Must

```gherkin
Scenario: Uspešna oddaja naročila
  Given je na seznamu jogurt (3838847012347) 4 kosi, mleko (3831002003105) 1 kos in ovseni kosmiči (3835001234560) 1 kos
  And ima »Trgovina Pri Jožetu« v ponudbi jogurt po 0,89 € z zalogo 10 in kosmiče po 2,49 € z zalogo 3, mleka pa ne
  When izbere to trgovino, način »prevzem« in termin 2026-12-19 ter tapne »Oddaj naročilo«
  Then se ustvari naročilo s statusom »Novo« in postavkama jogurt 4 kosi ter kosmiči 1 kos, skupaj 6,05 €, mleko je označeno »ni v ponudbi« in se ne naroči, in odpre se zaslon »Moja naročila«

Scenario: Nobena postavka ni v ponudbi
  Given nobena postavka s seznama ni v ponudbi izbranega trgovca
  When odpre zaslon »Naročilo«
  Then je gumb »Oddaj naročilo« onemogočen in izpisano je »Trgovec nima nobenega izdelka z vašega seznama«

Scenario: Zaloga je manjša od količine
  Given je na seznamu jogurt 4 kosi in ima trgovec jogurt z zalogo 3
  When odpre zaslon »Naročilo«
  Then je količina jogurta 3 kosi z oznako »Na voljo samo 3«

Scenario: Dostava brez naslova
  Given je izbran način »dostava«
  When pusti polje »Naslov dostave« prazno in tapne »Oddaj naročilo«
  Then se izpiše »Vnesite naslov dostave« in naročilo se ne odda

Scenario: Brez povezave
  Given naprava nima povezave z internetom
  When tapne »Oddaj naročilo«
  Then se izpiše »Naročila ni mogoče oddati brez povezave« in naročilo se ne ustvari
```

### US-09: Trgovec: ponudba

**Kot** trgovec **želim** objaviti izdelke s ceno in zalogo, **da** jih lahko uporabniki naročijo.

**Prioriteta:** Must

```gherkin
Scenario: Dodajanje izdelka v ponudbo
  Given je trgovec prijavljen in je ponudba prazna
  When tapne »+«, skenira ali vnese črtno kodo 3838847012347, vnese naziv »Jogurt navadni 3,2 %«, ceno 0,89 € in zalogo 10 ter tapne »Shrani«
  Then je izdelek v seznamu ponudbe z ceno 0,89 € in zalogo 10

Scenario: Črtna koda je že v ponudbi
  Given je v ponudbi izdelek s črtno kodo 3838847012347
  When doda še en izdelek z isto črtno kodo
  Then se izpiše »Izdelek s to črtno kodo je že v ponudbi« in se ne shrani

Scenario: Neveljavna cena ali zaloga
  Given je odprt obrazec za izdelek v ponudbi
  When vnese ceno 0 € ali zalogo -1
  Then se izpiše »Cena mora biti večja od 0 €« oziroma »Zaloga ne sme biti negativna« in se ne shrani

Scenario: Sprememba zaloge in deaktivacija
  Given je v ponudbi jogurt z zalogo 10
  When zalogo spremeni na 25 in nato izdelek deaktivira
  Then je zaloga 25 in izdelek ni več prikazan uporabnikom pri novih naročilih
```

### US-10: Trgovec: obdelava naročil

**Kot** trgovec **želim** videti prejeta naročila in jim spreminjati status, **da** uporabnik ve, v kakšnem stanju je njegovo naročilo.

**Prioriteta:** Must

```gherkin
Scenario: Potrditev naročila
  Given je naročilo s statusom »Novo« za jogurt 4 kosi in je zaloga jogurta 10
  When trgovec tapne »Potrdi«
  Then je status »Potrjeno« in zaloga jogurta je 6

Scenario: Zaloge ni dovolj ob potrditvi
  Given je naročilo za jogurt 4 kosi in je zaloga jogurta med tem padla na 2
  When trgovec tapne »Potrdi«
  Then se izpiše »Zaloga ni dovolj za Jogurt navadni 3,2 % (2 od 4)«, status ostane »Novo« in zaloga se ne spremeni

Scenario: Zavrnitev naročila
  Given je naročilo s statusom »Novo«
  When trgovec tapne »Zavrni«
  Then je status »Zavrnjeno«

Scenario: Zaključek naročila
  Given je naročilo s statusom »Potrjeno« in načinom »prevzem«
  When trgovec tapne »Pripravljeno« in nato »Prevzeto«
  Then je končni status »Prevzeto«, pri načinu »dostava« pa »Dostavljeno«

Scenario: Preskok statusa ni mogoč
  Given je naročilo s statusom »Novo«
  When trgovec odpre naročilo
  Then gumba »Pripravljeno« in »Prevzeto« nista na voljo
```

### US-11: Moja naročila: spremljanje in preklic

**Kot** uporabnik **želim** videti status svojih naročil in jih preklicati, dokler niso potrjena, **da** vem, kdaj lahko prevzamem izdelke.

**Prioriteta:** Should

```gherkin
Scenario: Status se posodobi sam
  Given uporabnik gleda zaslon »Moja naročila« z naročilom v statusu »Potrjeno« in ima povezavo z internetom
  When trgovec spremeni status v »Pripravljeno«
  Then se status na uporabnikovi napravi spremeni v največ 5 sekundah, brez ročnega osveževanja

Scenario: Preklic novega naročila
  Given ima naročilo status »Novo«
  When uporabnik tapne »Prekliči naročilo« in potrdi
  Then je status »Preklicano«

Scenario: Preklic potrjenega naročila ni mogoč
  Given ima naročilo status »Potrjeno«
  When uporabnik odpre naročilo
  Then gumba »Prekliči naročilo« ni, izpisano pa je »Naročilo je že potrjeno, preklic ni mogoč«
```

### US-12: Naročnina Premium

**Kot** uporabnik **želim** skleniti naročnino Premium, **da** vidim zgodovino starejšo od 7 dni in graf napredka.

**Prioriteta:** Should

Plačilo je simulirano: številka kartice se ne shrani in denar se ne prenese.

```gherkin
Scenario: Nakup mesečne naročnine
  Given ima uporabnik status naročnine »brezplačna«
  When izbere paket »Mesečna, 2,99 €« in plača s testno kartico 4242 4242 4242 4242
  Then je status »premium« in naročnina velja 30 dni, na zaslonu pa piše »Premium do 2027-01-11« (ob nakupu 2026-12-12)

Scenario: Zavrnjeno plačilo
  Given je odprt plačilni zaslon
  When vnese testno kartico 4000 0000 0000 0002
  Then se izpiše »Plačilo je bilo zavrnjeno« in status ostane »brezplačna«

Scenario: Potek naročnine
  Given je datum poteka naročnine v preteklosti
  When uporabnik odpre aplikacijo
  Then je status »brezplačna« in zgodovina je spet omejena na 7 dni
```

### US-13: Brisanje računa

**Kot** uporabnik **želim** izbrisati svoj račun, **da** aplikacija ne hrani več mojih osebnih podatkov.

**Prioriteta:** Should

```gherkin
Scenario: Uspešen izbris
  Given je uporabnik prijavljen
  When na zaslonu »Profil« tapne »Izbriši račun« in potrdi z geslom
  Then se izbrišejo profil, izdelki, vnosi, nakupovalni seznam in račun v Firebase Authentication, v njegovih naročilih pa se ime kupca zamenja z »Izbrisan uporabnik« in naslov dostave izbriše, nato se odpre zaslon »Prijava«

Scenario: Napačno geslo
  Given je odprt potrditveni pogovor za izbris
  When vnese napačno geslo
  Then se izpiše »Napačno geslo« in nič se ne izbriše

Scenario: Preklic izbrisa
  Given je odprt potrditveni pogovor za izbris
  When tapne »Prekliči«
  Then se pogovor zapre in podatki ostanejo nespremenjeni
```

### US-14: E-poštno obvestilo o statusu naročila

**Kot** uporabnik **želim** prejeti e-pošto ob spremembi statusa naročila, **da** zanj izvem, tudi ko aplikacija ni odprta.

**Prioriteta:** Could. Zahteva načrt Firebase Blaze in zunanjega ponudnika SMTP (razdelek 7.2).

```gherkin
Scenario: E-pošta ob spremembi statusa
  Given ima uporabnik naročilo s statusom »Potrjeno« in je razširitev za pošiljanje e-pošte nameščena
  When trgovec spremeni status v »Pripravljeno«
  Then uporabnik v največ 1 minuti prejme e-pošto z novim statusom naročila

Scenario: Pošiljanje e-pošte ni uspelo
  Given ponudnik SMTP ni dosegljiv
  When trgovec spremeni status v »Pripravljeno«
  Then se status kljub temu spremeni in je viden v aplikaciji (US-11)
```

### Won't (zavestno izpuščeno)

- Pravo plačilo naročnine (Google Play Billing, Stripe): zahteva strežnik, ki preveri plačilo. Pri simulaciji odjemalec sam zapiše status naročnine, zato ni zaščiten pred posegom uporabnika.
- Samodejna obnova in preklic naročnine: ni plačilnega strežnika, naročnina po izteku preprosto preneha (US-12).
- Plačilo naročil v aplikaciji: aplikacija ureja naročila, plačilo se dogovorita kupec in trgovec.
- Skupna baza izdelkov: vsak uporabnik ima svojo, da ni treba nadzorovati napačnih vnosov drugih uporabnikov.
- Iskanje v zunanji bazi izdelkov: hranilne vrednosti vnese uporabnik, zato ni zunanjega API-ja.
- iOS: aplikacija je napisana v Javi za Android.
- Načrtovanje obrokov in recepti: možna nadgradnja, če bo ostalo časa.
- Preverjanje trgovcev, zemljevid in sledenje dostave: ni potrebno za prikaz poslovnega procesa.

---

## 3. Nefunkcionalne zahteve

| Oznaka | Kategorija | Zahteva | Kako preverimo |
|---|---|---|---|
| NFR-01 | Zmogljivost | Črtna koda EAN-13 se prebere v največ 2 s od trenutka, ko je ostra v kadru. | 10 ponovitev na fizičnem telefonu z Androidom 12 ali novejšim, merjenje s štoparico, mediana. |
| NFR-02 | Zmogljivost | Dnevnik z 200 vnosi se prikaže v manj kot 1 s po odprtju zaslona »Domov«, ko so podatki v lokalnem predpomnilniku. | Merjenje v Android Studio Profilerju na emulatorju Pixel 8, API 34, z 200 vnosi. |
| NFR-03 | Varnost (MASVS-NETWORK) | Ves promet z Firebase poteka prek HTTPS, v manifestu je `android:usesCleartextTraffic="false"`. | Pregled `AndroidManifest.xml` in prometa v Network Inspectorju. |
| NFR-04 | Varnost (MASVS-AUTH) | Uporabnik ne more brati ali pisati dokumentov drugega uporabnika (pravila v razdelku 6). | Poskus branja tujega dokumenta z dvema testnima računoma vrne PERMISSION_DENIED. |
| NFR-05 | Varnost (MASVS-AUTH) | Geslo ima najmanj 8 znakov in se na napravi ne shranjuje, prijava poteka prek žetona Firebase Authentication. | Pregled kode in shranjenih datotek aplikacije (`shared_prefs`, baza) po prijavi. |
| NFR-06 | Zasebnost (MASVS-PRIVACY) | Osebni podatki (e-naslov, ime, teža, višina, starost, spol) so samo v Firebase Authentication in Firestoru, brez analitike in oglasov. Po izbrisu računa jih v Firestoru ni več. | Pregled odvisnosti v `build.gradle` in pregled zbirk v konzoli Firebase po izbrisu. |
| NFR-07 | Dostopnost | Vse dotikalne površine so velike vsaj 48 × 48 dp, kontrast besedila z ozadjem je vsaj 4,5 : 1. | Pregled z orodjem Accessibility Scanner na vseh zaslonih iz razdelka 4. |
| NFR-08 | Združljivost | Najnižja različica je Android 8.0 (API 26). Testirano na emulatorju Pixel 8 (API 34) in na eni fizični napravi. | Nastavitev `minSdk 26` v `build.gradle` in ročni test na obeh napravah. |
| NFR-09 | Zanesljivost | Brez povezave aplikacija prikaže zadnje naložene podatke in vrstico »Ni povezave«, vnosi v dnevnik se sinhronizirajo ob povezavi, naročila pa se brez povezave ne dajo oddati (US-08). | Test v načinu letala: dodajanje vnosa, ponovna vzpostavitev povezave, preverjanje v konzoli Firebase. |
| NFR-10 | Pravilnost izračuna | Izračun dnevnega cilja in vnosa se ujema s primeri iz razdelka 8.5 na 1 kcal oziroma 0,1 g natančno. | Avtomatski testi JUnit z vrednostmi iz razdelka 8.5. |
| NFR-11 | Omejitve (stroški) | Aplikacija deluje na brezplačnem načrtu Firebase Spark. Pri testiranju s 5 računi ostane dnevna poraba Firestora pod 10 % kvote (5.000 branj in 2.000 pisanj na dan). | Zavihek Usage v konzoli Firebase po testnem dnevu. |

### 3.1 Osebni podatki in dovoljenja

| Podatek ali dovoljenje | Zakaj ga potrebujemo | Kdaj ga zahtevamo | Kje je shranjen |
|---|---|---|---|
| E-naslov | Prijava in identifikacija računa | Ob registraciji | Firebase Authentication |
| Ime | Prikaz trgovcu pri naročilu | Ob registraciji | Firestore, `users/{uid}` |
| Teža, višina, starost, spol, aktivnost, cilj | Izračun dnevnega cilja | Na zaslonu »Profil« po prvi prijavi | Firestore, `users/{uid}` |
| Dnevnik vnosov | Dnevni seštevek in zgodovina | Ob dodajanju vnosa | Firestore, `users/{uid}/vnosi` |
| Naslov dostave | Dostava naročila | Samo če uporabnik izbere dostavo | Firestore, `narocila/{id}`, viden uporabniku in izbranemu trgovcu |
| Dovoljenje CAMERA | Branje črtne kode | Ob prvem dotiku »Skeniraj«, ne ob zagonu | Upravlja Android. Če ga uporabnik zavrne, velja scenarij v US-04. |
| Dovoljenji INTERNET in ACCESS_NETWORK_STATE | Komunikacija s Firebase in zaznava povezave | Ob namestitvi, brez poizvedbe (običajni dovoljenji) | Upravlja Android |

Številka testne kartice pri naročnini (US-12) se ne shrani nikamor.

---

## 4. Uporabniški vmesnik

### 4.1 Tok zaslonov

```mermaid
flowchart LR
    P["Prijava in registracija"] -->|"uporabnik"| D["Domov"]
    P -->|"trgovec"| TP["Trgovec: Ponudba"]
    D -->|"Skeniraj"| S["Skener"]
    S -->|"znan izdelek"| DZ["Dodaj zaužito"]
    S -->|"neznan izdelek"| NI["Nov izdelek"]
    NI -->|"Shrani izdelek"| DZ
    DZ -->|"Dodaj v dnevnik"| D
    D --> Z["Zgodovina"]
    D --> SE["Seznam"]
    SE -->|"Naročilo"| N["Naročilo"]
    N -->|"Oddaj naročilo"| MN["Moja naročila"]
    D --> MN
    D --> PR["Profil"]
    PR --> NA["Naročnina"]
    Z -->|"Naročnina"| NA
    TP --> TN["Trgovec: Naročila"]
```

### 4.2 Zasloni

Zaslone uporabnika povezuje spodnja navigacijska vrstica (v implementirani različici: Domov, Seznam, Naročila, Profil; zavihek Zgodovina je predviden z US-06), zaslone trgovca pa vrstica z zavihki Ponudba, Naročila in Profil.

#### Prijava in registracija

![Prijava in registracija](img/01-prijava.png)

Uporabnik se prijavi ali ustvari račun. Pri registraciji izbere vlogo, trgovec vnese še naziv trgovine, naslov in način (prevzem ali dostava). **Pokriva:** US-01

#### Profil

![Profil](img/02-profil.png)

Vnos teže, višine, starosti, spola, aktivnosti in cilja z izračunanim dnevnim ciljem ter gumb »Odjava«. Poti na naročnino in izbris računa sta predvideni z US-12 in US-13 in v implementirani različici še ne obstajata. **Pokriva:** US-02, US-13

#### Domov

![Domov](img/03-domov.png)

Dnevni pregled: preostale kalorije, poraba makrohranil glede na cilj in seznam današnjih vnosov. Gumb »Skeniraj« odpre skener. **Pokriva:** US-05

#### Skener

![Skener](img/04-skener.png)

Predogled kamere z okvirjem za črtno kodo. Pod njim je polje za ročni vnos kode, ki se prikaže tudi, če je dovoljenje za kamero zavrnjeno. **Pokriva:** US-03, US-04

#### Nov izdelek

![Nov izdelek](img/05-nov-izdelek.png)

Prikaže se samo ob prvem skeniranju neznane kode. Obrazec z imenom in hranilnimi vrednostmi na 100 g (ali 100 ml). **Pokriva:** US-03

#### Dodaj zaužito

![Dodaj zaužito](img/06-dodaj-zauzito.png)

Vnos količine z živim predogledom kalorij in makrohranil. Od tu je mogoče urediti izdelek. **Pokriva:** US-03, US-05

#### Zgodovina (ni implementirano)

![Zgodovina](img/07-zgodovina.png)

Seznam dni s seštevki, v brezplačni različici omejen na 7 dni. Različica Premium prikaže obdobje 30 dni z grafom. **Pokriva:** US-06

#### Seznam

![Seznam](img/08-seznam.png)

Nakupovalni seznam iz uporabnikovih izdelkov s količino v kosih. Od tu uporabnik odpre naročilo. **Pokriva:** US-07

#### Naročilo

![Naročilo](img/09-narocilo.png)

Izbira trgovca, pregled postavk, ki jih trgovec ima v ponudbi, izbira načina in termina ter skupna cena. **Pokriva:** US-08

#### Moja naročila

![Moja naročila](img/10-moja-narocila.png)

Seznam naročil s statusom, ki se osvežuje sam. Pri statusu »Novo« je na voljo preklic. **Pokriva:** US-11

#### Naročnina (ni implementirano)

![Naročnina](img/11-narocnina.png)

Primerjava brezplačne različice in različice Premium, izbira paketa in simulirano plačilo. **Pokriva:** US-12

#### Trgovec: Ponudba

![Trgovec: Ponudba](img/12-trgovec-ponudba.png)

Seznam izdelkov v ponudbi s ceno in zalogo ter obrazec za dodajanje in urejanje. **Pokriva:** US-09

#### Trgovec: Naročila

![Trgovec: Naročila](img/13-trgovec-narocila.png)

Prejeta naročila s filtrom po statusu in gumbi za potrditev, zavrnitev in zaključek. **Pokriva:** US-10

---

## 5. Arhitektura

### 5.1 Kontekst (C4, raven 1)

```mermaid
flowchart TB
    U([Uporabnik]) -->|"beleži vnos, sestavlja seznam, oddaja naročila"| APP["MacroCounter<br/>Android aplikacija"]
    T([Trgovec]) -->|"objavlja ponudbo, obdeluje naročila"| APP
    APP -->|"HTTPS, Firebase SDK"| FB["Firebase<br/>Authentication in Cloud Firestore"]
    FB -.->|"e-pošta ob spremembi statusa (Could)"| MAIL["Ponudnik SMTP"]
```

### 5.2 Vsebniki (C4, raven 2)

Aplikacija nima lastnega strežnika. Vso skupno stanje (račune, ponudbe, naročila) hranita Firebase Authentication in Cloud Firestore, zato ni datoteke `docs/openapi.yaml`. Firestore SDK na napravi vzdržuje lokalni predpomnilnik, iz katerega aplikacija bere brez povezave.

```mermaid
flowchart LR
    APP["MacroCounter, Android, Java<br/>Activity, Fragment, ViewModel, repozitoriji"] -->|"HTTPS, Firebase SDK"| AUTH["Firebase Authentication"]
    APP -->|"HTTPS, Firebase SDK"| FS[("Cloud Firestore")]
    APP --> LC[("Lokalni predpomnilnik Firestora na napravi")]
    APP -->|"na napravi"| MLK["CameraX in ML Kit Barcode Scanning"]
    FS -.->|"Could: razširitev Trigger Email"| SMTP["Ponudnik SMTP"]
```

### 5.3 Plasti aplikacije

Koda je razdeljena po Googlovem priporočilu: uporabniški vmesnik, ViewModel, repozitorij, viri podatkov. Zasloni so Fragmenti v eni Activity z AndroidX Navigation, postavitve so v XML z ViewBinding in komponentami Material Components. Stanje zaslonov hranijo `ViewModel` in `LiveData` (AndroidX Lifecycle). Repozitoriji (`UserRepository`, `ProductRepository`, `DiaryRepository`, `ShopRepository`, `OrderRepository`, `SubscriptionRepository`) skrivajo Firestore in Firebase Authentication, tako da ViewModel ne uporablja Firebase razredov neposredno, kar omogoča JUnit teste z lažnimi repozitoriji. Branje črtne kode (CameraX in ML Kit) je omejeno na plast uporabniškega vmesnika zaslona »Skener«. Graf napredka riše knjižnica MPAndroidChart.

```mermaid
flowchart LR
    UI["Zasloni: Activity, Fragment, XML"] --> VM["ViewModel in LiveData"]
    VM --> R["Repozitoriji: User, Product, Diary, Shop, Order, Subscription"]
    R --> L[("Lokalni vir: predpomnilnik Firestora")]
    R --> N["Oddaljeni vir: Cloud Firestore, Firebase Authentication"]
    UI --> CAM["CameraX in ML Kit, samo zaslon Skener"]
```

---

## 6. Podatkovni model

Podatki so v Cloud Firestoru. Imena zbirk in polj so brez šumnikov, da so enaka v kodi in v konzoli Firebase.

```mermaid
erDiagram
    UPORABNIK ||--o{ IZDELEK : "ima"
    UPORABNIK ||--o{ VNOS : "beleži"
    UPORABNIK ||--o{ SEZNAM_POSTAVKA : "ima na seznamu"
    UPORABNIK ||--o{ NAROCILO : "odda"
    TRGOVINA ||--o{ PONUDBA : "objavlja"
    TRGOVINA ||--o{ NAROCILO : "prejme"
    NAROCILO ||--|{ POSTAVKA_NAROCILA : "vsebuje"
    PONUDBA ||--o{ POSTAVKA_NAROCILA : "se naroči kot"
    UPORABNIK {
        string uid PK
        string vloga
        string email
        string ime
        number tezaKg
        number visinaCm
        int starost
        string spol
        string aktivnost
        string cilj
        int ciljKcal
        string narocnina
        timestamp narocninaDo
    }
    IZDELEK {
        string crtnaKoda PK
        string ime
        number kcal100
        number beljakovine100
        number oh100
        number mascobe100
        string enota
    }
    VNOS {
        string vnosId PK
        string datum
        timestamp cas
        string crtnaKoda
        number kolicina
        number kcal
    }
    SEZNAM_POSTAVKA {
        string crtnaKoda PK
        string ime
        int kosov
    }
    TRGOVINA {
        string trgovecUid PK
        string naziv
        string naslov
        boolean prevzem
        boolean dostava
    }
    PONUDBA {
        string ponudbaId PK
        string crtnaKoda
        string naziv
        int cenaCent
        int zaloga
        boolean aktivna
    }
    NAROCILO {
        string narociloId PK
        string uporabnikUid FK
        string trgovecUid FK
        string nacin
        string terminDatum
        string status
        int skupajCent
    }
    POSTAVKA_NAROCILA {
        string ponudbaId FK
        string crtnaKoda
        int cenaCent
        int kosov
    }
```

Pot do dokumentov: `users/{uid}`, `users/{uid}/izdelki/{crtnaKoda}`, `users/{uid}/vnosi/{vnosId}`, `users/{uid}/seznam/{crtnaKoda}`, `trgovine/{trgovecUid}`, `trgovine/{trgovecUid}/ponudba/{ponudbaId}`, `narocila/{narociloId}`. Trgovec je tudi uporabnik (`vloga = trgovec`), dokument trgovine ima isti identifikator kot njegov račun. Postavke naročila so polje `postavke` znotraj dokumenta naročila.

### UPORABNIK (`users/{uid}`)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| uid | string | da | Identifikator računa iz Firebase Authentication, enak ID-ju dokumenta. |
| vloga | string | da | `uporabnik` ali `trgovec`. |
| email | string | da | E-naslov računa. |
| ime | string | da | Prikazno ime, ki ga vidi trgovec pri naročilu. |
| tezaKg | number | ne | Teža v kg, 30–300. Izpolnjeno po vnosu profila. |
| visinaCm | number | ne | Višina v cm, 120–230. |
| starost | int | ne | Leta, 18–100. |
| spol | string | ne | `m` ali `z`. |
| aktivnost | string | ne | `nizka`, `zmerna` ali `visoka`. |
| cilj | string | ne | `hujsanje`, `vzdrzevanje` ali `pridobivanje`. |
| ciljKcal | int | ne | Dnevni cilj kalorij. Skupaj z `ciljBeljakovine`, `ciljMascobe` in `ciljOh` (int, g) se izračuna ob shranitvi profila. |
| narocnina | string | da | `brezplacna` ali `premium`. Privzeto `brezplacna`. |
| narocninaDo | timestamp | ne | Konec veljavnosti naročnine Premium. |

### IZDELEK (`users/{uid}/izdelki/{crtnaKoda}`)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| crtnaKoda | string | da | 8, 12 ali 13 števk z veljavno kontrolno številko, enaka ID-ju dokumenta. |
| ime | string | da | Ime izdelka, 1–80 znakov. |
| kcal100 | number | da | Kalorije na 100 g ali 100 ml, 0–900. |
| beljakovine100, oh100, mascobe100 | number | da | Gram na 100 g ali 100 ml. Vsota vseh treh je največ 100. |
| enota | string | da | `g` ali `ml`. |

### VNOS (`users/{uid}/vnosi/{vnosId}`)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| vnosId | string | da | Samodejni ID dokumenta. |
| datum | string | da | Lokalni datum naprave v obliki `yyyy-MM-dd`. |
| cas | timestamp | da | Čas vnosa. |
| crtnaKoda, ime | string | da | Kopija ob vnosu, da poznejša sprememba izdelka ne spremeni zgodovine. |
| kolicina | number | da | 1–5000 g ali ml. |
| kcal, beljakovine, oh, mascobe | number | da | Izračunano ob vnosu: vrednost na 100 g krat količina / 100. |

### SEZNAM_POSTAVKA (`users/{uid}/seznam/{crtnaKoda}`)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| crtnaKoda | string | da | Enaka ID-ju dokumenta, zato je na seznamu največ ena postavka za izdelek. |
| ime | string | da | Kopija imena izdelka. |
| kosov | int | da | 1–99. |

### TRGOVINA (`trgovine/{trgovecUid}`)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| naziv | string | da | Naziv trgovine, ki ga vidi uporabnik. |
| naslov | string | da | Naslov prevzema. |
| prevzem, dostava | boolean | da | Načini, ki jih trgovec ponuja. Vsaj eden je `true`. |

### PONUDBA (`trgovine/{trgovecUid}/ponudba/{ponudbaId}`)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| ponudbaId | string | da | Samodejni ID dokumenta. |
| crtnaKoda | string | da | Po njej se ponudba ujema s postavko s seznama. V ponudbi je največ ena z isto kodo. |
| naziv | string | da | Naziv izdelka pri trgovcu. |
| cenaCent | int | da | Cena za kos v centih, več kot 0. |
| zaloga | int | da | Zaloga v kosih, 0 ali več. |
| aktivna | boolean | da | `false` skrije izdelek pri novih naročilih. |

### NAROCILO (`narocila/{narociloId}`)

| Atribut | Tip | Obvezen | Opis |
|---|---|---|---|
| uporabnikUid, trgovecUid | string | da | Naročnik in trgovec. |
| kupecIme, trgovinaNaziv | string | da | Kopiji, da ju trgovec oziroma uporabnik vidita brez dodatnega branja. |
| nacin | string | da | `prevzem` ali `dostava`. |
| naslovDostave | string | pri dostavi | Obvezen samo, če je `nacin = dostava`. |
| terminDatum | string | da | Želeni datum `yyyy-MM-dd`, današnji ali poznejši. |
| status | string | da | `novo`, `potrjeno`, `pripravljeno`, `prevzeto`, `dostavljeno`, `zavrnjeno` ali `preklicano`. |
| postavke | array | da | Polje objektov `{ponudbaId, crtnaKoda, naziv, cenaCent, kosov}`, vsaj eden. |
| skupajCent | int | da | Vsota `cenaCent * kosov` po postavkah. |
| ustvarjeno, posodobljeno | timestamp | da | Čas oddaje in zadnje spremembe. |

**Hramba:** Glavni vir je Firestore v oblaku. Na napravi je lokalni predpomnilnik Firestore SDK. Če sta zapisa v nasprotju, velja zadnji zapis strežnika (last write wins). Pri naročilih ga ne uporabljamo: oddajo in potrditev izvedeta transakciji (razdelka 8.2 in 8.3), ki se ob spremenjeni zalogi ali ceni ne izvedeta. Potrebna sta sestavljena indeksa `vnosi(datum, cas)` in `narocila(trgovecUid, ustvarjeno)` ter `narocila(uporabnikUid, ustvarjeno)`.

**Dostop (Firestore Security Rules):**

| Pot | Branje | Pisanje |
|---|---|---|
| `users/{uid}` in podzbirke `izdelki`, `vnosi`, `seznam` | samo lastnik (`request.auth.uid == uid`) | samo lastnik |
| `trgovine/{trgovecUid}` in `ponudba` | vsak prijavljeni | samo lastnik z `vloga = trgovec` |
| `narocila/{id}` | uporabnik, ki je naročilo oddal, in trgovec, ki mu je namenjeno | ustvarjanje: prijavljen uporabnik z `uporabnikUid = request.auth.uid` in `status = novo`. Posodobitev: trgovec po dovoljenih prehodih (razdelek 8.4), uporabnik samo `novo` v `preklicano`. Brisanje: nihče. |

---

## 7. Zunanji vmesniki

### 7.1 Firebase Authentication

| | |
|---|---|
| **Namen** | Registracija, prijava in odjava z e-naslovom in geslom, brisanje računa. |
| **Dokumentacija** | https://firebase.google.com/docs/auth/android/password-auth |
| **Avtentikacija** | Konfiguracija projekta v `google-services.json` (ni v repozitoriju). |
| **Omejitve** | Brezplačen načrt Spark. Geslo ima po privzetem pravilu Firebase vsaj 6 znakov, aplikacija zahteva 8. |

**Zahteva** (klic SDK):

```java
FirebaseAuth.getInstance()
    .createUserWithEmailAndPassword("jan@example.com", geslo);
```

**Odgovor** (samo polja, ki jih uporabljamo):

```json
{
  "user": { "uid": "k3Jf9aXq2LmN0pRtUvW1yZ", "email": "jan@example.com" }
}
```

**Napake:**

| Izjema | Kaj stori aplikacija |
|---|---|
| `FirebaseAuthWeakPasswordException` | »Geslo mora imeti vsaj 8 znakov« |
| `FirebaseAuthUserCollisionException` | »Račun s tem e-naslovom že obstaja« |
| `FirebaseAuthInvalidCredentialsException`, `FirebaseAuthInvalidUserException` | »Napačen e-naslov ali geslo« |
| `FirebaseAuthRecentLoginRequiredException` (izbris računa) | Zahteva ponovno vnos gesla (US-13) |
| `FirebaseNetworkException` | »Ni povezave z internetom« |

### 7.2 Cloud Firestore

| | |
|---|---|
| **Namen** | Hramba vseh podatkov iz razdelka 6, sprotno poslušanje sprememb (status naročil) in lokalni predpomnilnik. |
| **Dokumentacija** | https://firebase.google.com/docs/firestore |
| **Avtentikacija** | Prijavljen uporabnik Firebase Authentication, dostop urejajo Security Rules (razdelek 6). |
| **Omejitve** | Brezplačna dnevna kvota: 1 GiB shranjenih podatkov, 50.000 branj, 20.000 pisanj in 20.000 izbrisov (po dokumentaciji Firestore, pregledano 2026-12-12). |

**Zahteva** (poslušanje današnjih vnosov):

```java
db.collection("users").document(uid).collection("vnosi")
    .whereEqualTo("datum", "2026-12-12")
    .orderBy("cas")
    .addSnapshotListener((snapshot, napaka) -> { /* posodobi LiveData */ });
```

**Odgovor** (en dokument, samo polja, ki jih uporabljamo):

```json
{
  "crtnaKoda": "3838847012347",
  "ime": "Jogurt navadni 3,2 %",
  "kolicina": 200,
  "kcal": 124,
  "beljakovine": 6.8,
  "oh": 9.4,
  "mascobe": 6.4
}
```

**Napake:**

| Koda | Kaj stori aplikacija |
|---|---|
| `UNAVAILABLE` ali odjemalec je brez povezave | Prikaže podatke iz predpomnilnika in vrstico »Ni povezave«. Transakcije (oddaja in potrditev naročila) se ne izvedejo, izpiše se »Naročila ni mogoče oddati brez povezave«. |
| `PERMISSION_DENIED` | Izpiše »Nimate dovoljenja za to dejanje« in ne ponavlja zahteve. |
| `ABORTED`, `FAILED_PRECONDITION` pri transakciji | SDK ponovi transakcijo do 5-krat, nato aplikacija izpiše »Ponudba se je spremenila« in osveži podatke. |
| `RESOURCE_EXHAUSTED` | Izpiše »Strežnik je trenutno preobremenjen, poskusite pozneje«. |

**Neobvezno (US-14):** e-pošto ob spremembi statusa bi poslala razširitev Trigger Email (https://firebase.google.com/docs/extensions/official/firestore-send-email), ki zahteva načrt Blaze in zunanjega ponudnika SMTP.

### 7.3 ML Kit Barcode Scanning

| | |
|---|---|
| **Namen** | Prepoznava črtne kode iz slike kamere na napravi, brez pošiljanja slik na splet. |
| **Dokumentacija** | https://developers.google.com/ml-kit/vision/barcode-scanning/android |
| **Avtentikacija** | brez |
| **Omejitve** | Podprti formati, ki jih vklopimo: EAN-13, EAN-8, UPC-A, UPC-E. Slike prihajajo iz CameraX (`ImageAnalysis`). |

**Zahteva** (klic SDK, za vsak okvir iz CameraX):

```java
BarcodeScannerOptions opcije = new BarcodeScannerOptions.Builder()
    .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                       Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E)
    .build();
BarcodeScanning.getClient(opcije)
    .process(InputImage.fromMediaImage(slika, rotacija));
```

**Odgovor** (samo polji, ki ju uporabljamo):

```json
{
  "format": "EAN_13",
  "rawValue": "3838847012347"
}
```

**Napake:** Če okvir ni berljiv, ga aplikacija preskoči in analizira naslednjega. Če črtne kode ni mogoče prebrati 30 s, se prikaže »Črtne kode ni mogoče prebrati« in polje za ročni vnos (US-04).

### API-ji naprave

| API | Dovoljenje | Za kaj |
|---|---|---|
| Kamera (CameraX) | CAMERA | Predogled in branje črtne kode (US-03, US-09) |
| Internet | INTERNET | Komunikacija s Firebase |
| Stanje omrežja | ACCESS_NETWORK_STATE | Zaznava povezave za vrstico »Ni povezave« in preverjanje pred oddajo naročila |

---

## 8. Dinamika

### 8.1 Skeniranje izdelka in vnos v dnevnik

Potek pokriva US-03, US-04 in US-05. Če je izdelek v predpomnilniku, ga aplikacija prebere tudi brez povezave.

```mermaid
sequenceDiagram
    actor U as Uporabnik
    participant A as Aplikacija
    participant K as Kamera in ML Kit
    participant F as Firestore
    U->>A: tapne Skeniraj
    A->>A: preveri dovoljenje CAMERA
    alt dovoljenje zavrnjeno
        A-->>U: Za skeniranje potrebujemo kamero, polje za ročni vnos
    else dovoljenje odobreno
        A->>K: zaženi predogled in analizo okvirjev
        K-->>A: črtna koda EAN-13, EAN-8, UPC-A ali UPC-E
        A->>F: get users/uid/izdelki/crtnaKoda
        alt izdelek obstaja
            F-->>A: dokument izdelka
        else izdelka ni
            F-->>A: dokument ne obstaja
            A-->>U: zaslon Nov izdelek
            U->>A: vnese ime in vrednosti na 100 g in shrani
            A->>F: set users/uid/izdelki/crtnaKoda
            F-->>A: potrdilo
        end
        A-->>U: zaslon Dodaj zaužito
        U->>A: vnese količino in potrdi
        A->>A: izračuna kcal in makrohranila
        A->>F: add users/uid/vnosi
        alt povezava obstaja
            F-->>A: potrdilo
        else brez povezave
            Note over A,F: zapis čaka v predpomnilniku in se sinhronizira ob povezavi
        end
        A-->>U: dnevni seštevek posodobljen
    end
```

### 8.2 Oddaja naročila

Potek pokriva US-08. Transakcija ponovno prebere ponudbo, zato se naročilo ne ustvari s staro ceno ali zalogo.

```mermaid
sequenceDiagram
    actor U as Uporabnik
    participant A as Aplikacija
    participant F as Firestore
    U->>A: izbere trgovca in tapne Naročilo
    A->>F: get trgovine/trgovecUid/ponudba, aktivna
    F-->>A: ponudba
    A->>A: ujame seznam s ponudbo, razdelek 8.6
    A-->>U: postavke v ponudbi, postavke ni v ponudbi, skupna cena
    U->>A: izbere način in termin in tapne Oddaj naročilo
    A->>F: runTransaction, preberi ponudbo, preveri zalogo in ceno, create narocila status novo
    alt transakcija uspe
        F-->>A: potrdilo
        A-->>U: Naročilo oddano, zaslon Moja naročila
    else cena ali zaloga se je spremenila
        F-->>A: napaka
        A-->>U: Ponudba se je spremenila, osvežena košarica
    else brez povezave
        A-->>U: Naročila ni mogoče oddati brez povezave
    end
```

### 8.3 Potrditev naročila

Potek pokriva US-10 in US-11. Zaloga se zmanjša šele ob potrditvi, ki jo izvede trgovec v transakciji.

```mermaid
sequenceDiagram
    actor T as Trgovec
    participant A as Aplikacija trgovca
    participant F as Firestore
    participant AU as Aplikacija uporabnika
    T->>A: odpre naročilo novo in tapne Potrdi
    A->>F: runTransaction, preberi ponudbo za vse postavke
    alt zaloge je dovolj za vse postavke
        A->>F: zmanjšaj zaloga in nastavi status potrjeno
        F-->>A: potrdilo
        A-->>T: status Potrjeno
        F-->>AU: sprememba prek snapshot listenerja
        AU-->>AU: status na zaslonu Moja naročila se posodobi
    else zaloge ni dovolj
        F-->>A: transakcija zavrnjena
        A-->>T: Zaloga za izdelek ni dovolj, status ostane Novo
    end
```

### 8.4 Stanja: naročilo

```mermaid
stateDiagram-v2
    [*] --> Novo : uporabnik odda naročilo
    Novo --> Potrjeno : trgovec potrdi, zaloga se zmanjša
    Novo --> Zavrnjeno : trgovec zavrne
    Novo --> Preklicano : uporabnik prekliče
    Potrjeno --> Pripravljeno : trgovec označi
    Pripravljeno --> Prevzeto : nacin je prevzem
    Pripravljeno --> Dostavljeno : nacin je dostava
    Zavrnjeno --> [*]
    Preklicano --> [*]
    Prevzeto --> [*]
    Dostavljeno --> [*]
```

### 8.5 Algoritem: dnevni cilj kalorij in makrohranil

Izračun uporablja Mifflin–St Jeorjevo enačbo za bazalno presnovo.

- **Vhod:** `tezaKg` (30–300 kg), `visinaCm` (120–230 cm), `starost` (celo število, 18–100), `spol` (`m` ali `z`), `aktivnost` (`nizka`, `zmerna`, `visoka`), `cilj` (`hujsanje`, `vzdrzevanje`, `pridobivanje`)
- **Izhod:** `ciljKcal` (celo število, kcal na dan), `ciljBeljakovine`, `ciljMascobe`, `ciljOh` (cela števila, g na dan)
- **Pravilo:**
  1. `BMR = 10 · tezaKg + 6,25 · visinaCm − 5 · starost + 5` za `m`, oziroma `− 161` za `z`
  2. faktor aktivnosti: `nizka` 1,2, `zmerna` 1,375, `visoka` 1,55
  3. prilagoditev cilja: `hujsanje` −500 kcal, `vzdrzevanje` 0, `pridobivanje` +300 kcal
  4. `ciljKcal = zaokroži(BMR · faktor + prilagoditev)`, vendar najmanj 1200
  5. `ciljBeljakovine = zaokroži(1,8 · tezaKg)`, `ciljMascobe = zaokroži(0,25 · ciljKcal / 9)`, `ciljOh = zaokroži((ciljKcal − 4 · ciljBeljakovine − 9 · ciljMascobe) / 4)`
  6. `zaokroži` je zaokrožitev na najbližje celo število, polovica navzgor
- **Robni primeri:** če je `ciljKcal` pod 1200, se nastavi na 1200 in prikaže opozorilo. Če je `ciljOh` negativen, se nastavi na 0. Vrednosti izven območij vhoda se zavrnejo pred izračunom.
- **Primer 1:** 80 kg, 180 cm, 22 let, `m`, `zmerna`, `hujsanje`. BMR = 800 + 1125 − 110 + 5 = 1820. 1820 · 1,375 = 2502,5. 2502,5 − 500 = 2002,5, zaokroženo 2003 kcal. Beljakovine 144 g, maščobe 56 g (0,25 · 2003 / 9 = 55,6), OH 231 g ((2003 − 576 − 504) / 4 = 230,75).
- **Primer 2:** 50 kg, 160 cm, 30 let, `z`, `nizka`, `hujsanje`. BMR = 500 + 1000 − 150 − 161 = 1189. 1189 · 1,2 = 1426,8. 1426,8 − 500 = 926,8, zaokroženo 927, kar je pod mejo, zato 1200 kcal z opozorilom. Beljakovine 90 g, maščobe 33 g, OH 136 g.

### 8.6 Algoritem: ujemanje nakupovalnega seznama s ponudbo

- **Vhod:** postavke seznama (`crtnaKoda`, `kosov` ≥ 1) in ponudba izbranega trgovca (`crtnaKoda`, `cenaCent`, `zaloga`, `aktivna`)
- **Izhod:** za vsako postavko naročena količina `narocenoKosov` in oznaka (»v ponudbi«, »Na voljo samo n«, »ni v ponudbi«), ter `skupajCent`
- **Pravilo:**
  1. postavko ujamemo s ponudbo z enako `crtnaKoda` in `aktivna = true`
  2. `narocenoKosov = min(kosov, zaloga)`
  3. če ponudbe ni ali je `narocenoKosov = 0`, je postavka »ni v ponudbi« in se ne naroči
  4. če je `narocenoKosov < kosov` in je večji od 0, je oznaka »Na voljo samo `zaloga`«
  5. `skupajCent` = vsota `narocenoKosov · cenaCent`
- **Robni primeri:** če ni nobene naročene postavke, je oddaja onemogočena (US-08). Cena in zaloga se ob oddaji ponovno preverita v transakciji (razdelek 8.2).
- **Primer:** seznam jogurt 4 kosi, mleko 1 kos, kosmiči 1 kos. Ponudba: jogurt 89 centov, zaloga 10, kosmiči 249 centov, zaloga 3, mleka ni. Jogurt: min(4, 10) = 4, 4 · 89 = 356. Kosmiči: min(1, 3) = 1, 249. Mleko: ni v ponudbi. `skupajCent = 356 + 249 = 605`, torej 6,05 €.

---

## 9. Sledljivost

| Zgodba | Prioriteta | Zasloni | Preverjanje | Stanje |
|---|---|---|---|---|
| US-01 | Must | Prijava in registracija | ročni test po scenarijih, demonstracija na zagovoru | implementirano |
| US-02 | Must | Profil | avtomatski test JUnit (primera iz 8.5), ročni test | implementirano |
| US-03 | Must | Skener, Nov izdelek, Dodaj zaužito | ročni test na fizični napravi, JUnit za validacijo | implementirano |
| US-04 | Should | Skener | ročni test (zavrnitev dovoljenja), JUnit za kontrolno številko | implementirano |
| US-05 | Must | Domov, Dodaj zaužito | avtomatski test JUnit za izračun vnosa, ročni test | implementirano |
| US-06 | Should | Zgodovina | ročni test z računoma brezplačna in premium | ni implementirano |
| US-07 | Must | Seznam | ročni test po scenarijih | implementirano |
| US-08 | Must | Seznam, Naročilo | JUnit za algoritem 8.6, ročni test z dvema računoma | implementirano |
| US-09 | Must | Trgovec: Ponudba | ročni test po scenarijih | implementirano |
| US-10 | Must | Trgovec: Naročila | ročni test z dvema računoma, demonstracija na zagovoru | implementirano |
| US-11 | Should | Moja naročila | ročni test z dvema napravama (čas posodobitve do 5 s) | delno implementirano (seznam brez preklica in brez sprotnega osveževanja) |
| US-12 | Should | Naročnina, Zgodovina | ročni test s karticama 4242 in 4000 | ni implementirano |
| US-13 | Should | Profil | ročni test in pregled zbirk v konzoli Firebase | ni implementirano |
| US-14 | Could | (brez zaslona) | ročni test po namestitvi razširitve | ni implementirano |

---

## 10. Zgodovina sprememb

| Različica | Datum | Spremembe |
|---|---|---|
| 0.1 | 2026-12-12 | Prva različica |
| 0.2 | 2026-12-14 | Stanje implementacije po zgodbah (razdelek 9), opomba o neimplementiranih zgodbah in zaslonih |
