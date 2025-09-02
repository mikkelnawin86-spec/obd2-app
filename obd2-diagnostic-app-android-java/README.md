# OBD2 Diagnostic (Android, Java)

En simpel, sikker OBD-II app der kan:
- Forbinde til en ELM327 Bluetooth-adapter (SPP)
- Læse og vise standard live data (Mode 01): RPM, hastighed, kølevæske, gasklap, MAP, MAF
- Læse fejlkoder (Mode 03) og vise dem som Pxxxx/Cxxxx/Bxxxx/Uxxxx
- Slette fejlkoder (Mode 04) – **brug kun efter reparation**
- Sende rå kommandoer i **Mode 01 og 09** (af sikkerhedshensyn)

## Installér & kør
1. Åbn projektet i Android Studio (Hedgehog eller nyere).
2. Vent til Gradle sync er færdig.
3. Vælg en enhed med Android 7.0 (API 24) eller nyere.
4. Kør appen.

## Brug
1. Par din ELM327-adapter i Androids Bluetooth-indstillinger (typisk PIN 1234 eller 0000).
2. Vælg den parrede enhed i appens dropdown, tryk **Forbind**.
3. Tryk **Start live data** for at streame PIDs.
4. Tryk **Læs fejl (DTC)** for at hente koder, **Slet fejl** for at sende Mode 04.
5. Brug rå kommandoer (kun 01/09) som `010C`, `0902` (VIN, afhænger af bil).

## Kendte begrænsninger
- Virker med klassisk Bluetooth-ELM327 (SPP). Wi‑Fi/USB er ikke inkluderet.
- Ikke alle biler understøtter alle PIDs.
- ECU-justering/kodning er **ikke** inkluderet; det kræver fabriks-/mærkespecifik protokol og kan være ulovligt/farligt.

## Lov & sikkerhed
- Sletning af fejlkoder uden reparation kan skjule problemer og kan være ulovligt i nogle jurisdiktioner.
- Appen blokerer for kommandotyper, der kan aktivere aktuatorer eller ændre kalibrering (Mode 08, 2F osv.).
- Brug på eget ansvar. Sørg for ventilation og at bilen står sikkert.


## Nyheder i denne version
- **Wi‑Fi (TCP) ELM327**: forbind via IP/port (typisk 192.168.0.10:35000).
- **Freeze Frame (Mode 02)**: viser snapshot fra fejltidspunktet.
- **I/M Readiness (0101)**: MIL-status og monitorer.
- **O2 tests (Mode 05) & Mode 06**: rå resultater (enkelt, men brugbart).
- **Køretøjsinfo (Mode 09)**: VIN, CALID, CVN (rå visning).
- **CSV‑logning** til *Android/data*/appens mappe og **grafer** (RPM/hastighed).
- **Audi A6 1.8T (2000)** er understøttet via standard OBD‑II (ELM327 auto‑protocol, ISO 9141‑2/KWP). Mærkespecifik service‑reset kræver VAG‑protokoller (ikke inkluderet).


## VAG-read-only modul & Sim-ECU
- **VAG-read-only**: Udvidede DTC-tekster (lille tabel), forklaringer til I/M Readiness, simple dekodere for Mode 05/06.
- **Sim-ECU**: Virtuel ECU til demo/test uden bil. Understøtter RPM, hastighed, ECT, TPS, MAP, MAF, 0101 readiness, 03/04 DTC, og 09 VIN/CALID/CVN.
- **Brug**: Tryk **Forbind (Sim-ECU)** for at starte demoen. Alle skærme/knapper virker herefter med simulerede svar.


## v4 forbedringer
- **Større VAG DTC-ordbog** (flere snese typiske VAG/generiske koder).
- **Mode 05/06**: automatisk udtræk af målte værdier, min/max og **PASS/FAIL**-indikator.
- Pænere tekstformat for resultater i appen.
- Klar til APK-build via Android Studio (Build > Build Bundle(s)/APK(s) > Build APK(s)).


## v5 – "Tekst-dækning"
- **DtcDecoder**: giver tekstlig forklaring til *alle* DTC’er (regeldrevet) + merger med en **dtc_extra.json** database med kuraterede beskrivelser (kan udvides).
- **Labels**: PID/Mode 09 får menneskelige titler i UI og på rå-kommando-svar.
- **Ingen skrive/aktuator funktioner** (fortsat read-only).
- Klar til APK-build i Android Studio.
