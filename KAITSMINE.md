<!-- See fail aitab raamatukogurakenduse käitumist ja koodi kaitsmiseks harjutada. -->
# Kaitsmine

Ava projekt oma arvutis ja käivita `.\kaivita.bat` ning `.\testi.bat`. Püsivust saad näidata, kui lisad või laenutad teaviku, sulged rakenduse ja avad sama andmefaili uuesti. Eraldi proovifaili kasutamine on kirjeldatud [kontrolljuhendis](KONTROLL.md).

## Kuidas üks laenutus töötab?

1. `Peaklass` loeb menüüvaliku `4` ja muudab sisestatud ID `Integer.parseInt` abil täisarvuks.
2. `Raamatukogu.leiaIdJargi` otsib ID järgi teaviku. Tundmatu ID korral teatab menüü veast.
3. `Teavik.laenuta()` kontrollib olemasolevat tähtaega ja liidab tänasele kuupäevale alamklassi antud päevad.
4. `KataloogiFail.salvesta()` kirjutab kataloogi koos tähtajaga faili. Menüü kuvab tähtaja pärast edukat salvestust.
5. Järgmisel käivitamisel loeb rakendus sama tähtaja failist. Tagastus eemaldab tähtaja ja salvestab uue seisu.

## Küsimused harjutamiseks

| Küsimus | Koht, mille järgi oma vastus sõnastada |
| --- | --- |
| Kus on kapseldamine? | `Teavik` hoiab tagastustähtaega `private` väljal. Laenutuse ja tagastuse meetodid kontrollivad olekut enne muutmist. |
| Kus on abstraktsioon ja pärilus? | `Teavik` kirjeldab ühist olekut ja reegleid. `Raamat` ja `Ajakiri` pärivad need ning määravad oma liigi ja laenutusaja. |
| Mis on polümorfism? | `Teavik`-tüüpi viite kaudu kutsutud `getLaenutusPaevad()` kasutab raamatu puhul `Raamat`-klassi ja ajakirja puhul `Ajakiri`-klassi meetodit. |
| Miks `HashMap` ja `ArrayList`? | `HashMap` leiab teaviku ID järgi. `ArrayList` hoiab sorteeritud otsingutulemusi. |
| Millal läheb laen valiku `7` alla? | `isBefore(tana)` võrdleb tähtaega tänase kuupäevaga. Tähtajast hilisemal päeval jõuab laen vaatesse. |
| Miks salvestada tähtaeg? | Taastatud teavikul säilib sama tähtaeg ka siis, kui uute laenude päevade arv hiljem muutub. |
| Mis juhtub vigase salvestusfailiga? | `KataloogiFail.loe()` annab võimaluse korral reanumbriga veateate ja menüü ei avane. |
| Mille poolest erinevad `commit` ja `push`? | `commit` salvestab muudatuste etapi kohalikku ajalukku. `push` saadab commit'id GitHubi. |

## Iseseisev muudatusharjutus

Harjuta raamatu laenutusaja muutmist 21 päevalt 28 päevale. Leia, kus määratakse päevade arv, ja kontrolli, milline test ebaõnnestub. Uuenda raamatu uute laenude testi oodatud kuupäevi, käivita testid uuesti ning selgita, miks varem salvestatud tähtaeg säilib. Harjuta puhta proovifailiga.
