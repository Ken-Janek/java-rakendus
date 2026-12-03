<!-- See fail selgitab raamatukogurakenduse eesmärki, käivitamist ja ülesehitust. -->
# Raamatukogu

Java konsoolirakendus väikese raamatukogu kataloogi ja laenude haldamiseks. Algne rakendus otsis ja sortis pealkirju, näitas saadavust ning lubas teavikuid laenutada ja tagastada. Edasiarenduses saab kataloogi lisada uusi teavikuid, näha iga laenu tagastustähtaega ja leida tähtaja ületanud laenud. Kataloog ja aktiivsed laenud säilivad pärast sulgemist. [Algne projekt](https://github.com/Ken-Janek/Java-rakendus/tree/master)

## Käivitamine ja testid

Vaja on JDK 17 või uuemat. Kontrolli terminalis `java -version` ja `javac -version`. Ava projekti kaustas PowerShell ja käivita rakendus.

```powershell
.\kaivita.bat
```

Käivita kõik kaheksa automaattesti ühe käsuga.

```powershell
.\testi.bat
```

Skriptid kompileerivad koodi automaatselt. Testid kasutavad ajutisi andmefaile ja kuvavad iga eduka testi nime. Väliseid teeke ega ehitustööriistu pole vaja.

## Menüü

| Valik | Tegevus |
| --- | --- |
| `1` | Kuva kogu kataloog pealkirja järgi. |
| `2` | Otsi pealkirja osa järgi, sõltumata tähesuurusest. |
| `3` | Kuva saadaolevad teavikud. |
| `4` | Laenuta ID järgi ja kuva tagastustähtaeg. Raamatu laen kestab 21 ja ajakirja laen 7 päeva. |
| `5` | Tagasta teavik ID järgi. |
| `6` | Lisa positiivse täisarvulise ID ja pealkirjaga `raamat` või `ajakiri`. Korduva ID, tühja pealkirja või tundmatu liigi korral kuvatakse veateade. |
| `7` | Kuva tähtaja ületanud laenud vanimast tähtajast alates. Tänase tähtajaga laen jõuab loendisse järgmisel päeval. |
| `0` | Välju. |

[Kontrolljuhend](KONTROLL.md) sisaldab käivitusnäiteid. [Kaitsmisjuhendis](KAITSMINE.md) on koodi selgitused ja iseseisev muudatusharjutus.

## Andmete salvestamine

Vaikimisi on andmefail projekti kaustas `raamatukogu.tsv`. Puuduva failiga käivitades on kataloogis Kevade, Rehepapp ja Eesti Loodus. Esimene edukas lisamine, laenutus või tagastus loob faili. Soovi korral saab kasutada teist faili, näiteks `.\kaivita.bat out\kaitsmine.tsv`, kui kaust `out` on olemas.

Valisin UTF-8 TSV-faili, sest väike kataloog mahub tervikuna mällu, faili saab tekstiredaktoris vaadata ja andmebaasi seadistamist pole vaja. Real on tabulaatoriga eraldatud ID, liik, pealkiri ja tagastustähtaeg kujul `AAAA-KK-PP`. Tühi tähtaja väli tähistab saadaolevat teavikut.

Rakendus kirjutab uue seisu samasse kausta ajutisse faili ja asendab vana faili ühe toiminguga. Rikutud failist teatatakse enne menüü avamist. Andmed salvestatakse enne õnnestunud toimingu kinnitamist.

## Koodi ülesehitus

| Klass | Vastutus |
| --- | --- |
| [Peaklass](src/Peaklass.java) | Käivitab konsoolimenüü, loeb sisendi ja kuvab tulemused. |
| [Raamatukogu](src/Raamatukogu.java) | Hoiab teavikuid ID järgi `HashMap`-is, kontrollib korduvaid ID-sid ning otsib ja sordib teavikuid. |
| [Teavik](src/Teavik.java) | Hoiab ID-d, pealkirja ja tähtaega `private` väljadel. `laenuta()` ja `tagasta()` kontrollivad olekut enne muutmist. |
| [Raamat](src/Raamat.java) ja [Ajakiri](src/Ajakiri.java) | Rakendavad abstraktse `Teavik`-klassi liigipõhised meetodid. `getLaenutusPaevad()` annab raamatu puhul 21 ja ajakirja puhul 7 päeva. |
| [KataloogiFail](src/KataloogiFail.java) | Teisendab teavikud failiridadeks ja taastab neist õiget tüüpi objektid koos algse tähtajaga. |

`Teavik` annab raamatu ja ajakirja ühise abstraktsiooni. Laenutamisel kutsub `Teavik` meetodit `getLaenutusPaevad()`. Java valib tegeliku alamklassi meetodi, mis näitab polümorfismi. Tähtaja hoidmine ühes väljas võimaldab sellest tuletada ka saadavuse.

## Teadaolevad piirangud

- Üks fail on mõeldud ühele korraga töötavale rakendusele. Faili asendamine eeldab, et failisüsteem võimaldab aatomilist teisaldamist.
- Rakendus hoiab aktiivse laenu tähtaega. Lugejakontode ja tagastatud laenude ajalugu kataloogis puudub.
- Pealkiri peab mahtuma ühele reale ja olema tabulaatorita. Päevade arvestus lähtub arvuti kohalikust kuupäevast.
