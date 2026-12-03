<!-- See fail kirjeldab rakenduse automaatset ja käsitsi kontrollimist. -->
# Kontrollimine

Käivita PowerShellis `.\testi.bat`. Testid kontrollivad otsingut, saadavust, tähtaegu, hilinenud laene, laenu olekut, registreerimist, taaskäivitamisel andmete taastamist ja vigase faili lugemist.

## Käsitsi kontrollimine

Kasuta eraldi andmefaili. Käivita järgmised käsud projekti kaustas. Muuda failinime, kui sama proovifail on varasemast olemas.

```powershell
New-Item -ItemType Directory -Force out
.\kaivita.bat out\kaitsmine.tsv
```

| Tegevus | Oodatav tulemus |
| --- | --- |
| `1` | Eesti Loodus, Kevade ja Rehepapp on pealkirja järjekorras. |
| `2`, siis `KEV` | Otsing leiab Kevade. |
| `2`, siis `puuduv` | Kuvatakse teade tühja tulemuse kohta. |
| `4`, siis `1` | Kevade laenutatakse 21 päevaks ja kuvatakse tagastustähtaeg. |
| `4`, siis `1` uuesti | Kuvatakse teade, et teavik on juba laenutatud. |
| `3` | Kevadet saadaval teavikute hulgas ei kuvata. |
| `6`, siis `4`, `ajakiri` ja `Täheke` | Kataloogi lisatakse ajakiri Täheke. |
| `6`, siis `4`, `raamat` ja `Uus` | Kuvatakse korduva ID veateade. |
| `4`, siis `abc` või `999999999999` | Kuvatakse täisarvu veateade ja menüü jätkub. |
| `4`, siis `99` | Kuvatakse puuduva teaviku veateade ja menüü jätkub. |
| `0`, seejärel käivita sama failiga uuesti | Kevade on endiselt laenutatud ja Täheke on kataloogis. |
| `5`, siis `1` | Kevade tagastatakse. Uuel käivitamisel on ta jälle saadaval. |

### Hilinenud laenude piirjuht

Laenuta proovifailis Täheke, välju ja ava `out/kaitsmine.tsv` tekstiredaktoris. Pane Tähekese rea viimasesse välja eilne kuupäev kujul `AAAA-KK-PP`, jättes väljade vahelised tabulaatorid alles. Käivita sama failiga uuesti ja vali `7`. Kuvatakse Täheke. Korda tänase kuupäevaga, et kontrollida, et Täheke ilmub hilinenud laenude hulka alles järgmisel päeval.
