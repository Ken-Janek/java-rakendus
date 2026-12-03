// Peaklass kuvab raamatukogu menüü ja töötleb kasutaja sisendit.
import java.io.IOException; // Käsitleb kataloogifaili lugemis- ja kirjutamisvigu.
import java.nio.charset.StandardCharsets; // Kasutab täpitähtedega sisendi jaoks UTF-8 kodeeringut.
import java.nio.file.InvalidPathException; // Tuvastab sobimatu failitee.
import java.nio.file.NoSuchFileException; // Tuvastab esimese käivituse ilma andmefailita.
import java.nio.file.Path; // Valib kataloogifaili asukoha.
import java.time.LocalDate; // Leiab tänase päeva hilinenud laenude vaatamiseks.
import java.util.ArrayList; // Lubab kuvada teavikute nimekirja.
import java.util.Locale; // Teisendab teaviku liigi väiketähtedeks.
import java.util.NoSuchElementException; // Tuvastab suletud sisendvoo.
import java.util.Scanner; // Loeb kasutaja kirjutatud ridu.

public class Peaklass { // Sisaldab programmi käivituspunkti.
    public static void main(String[] args) { // Käivitab raamatukogu salvestatud kataloogiga.
        try (Scanner sisend = new Scanner(System.in, StandardCharsets.UTF_8)) { // Avab klaviatuurisisendi.
            KataloogiFail fail = new KataloogiFail(Path.of(args.length == 0 ? "raamatukogu.tsv" : args[0])); // Valib andmefaili.
            kaivitaMenuu(avaKogu(fail), fail, sisend); // Avab kataloogi ja töötleb menüüvalikuid.
        } catch (NoSuchElementException e) { // Lubab väljuda ka sisendvoo sulgemisel.
            System.out.println(); // Lõpetab pooleli jäänud küsimuse rea.
        } catch (IOException | InvalidPathException e) { // Peatab töö vigase või ligipääsmatu andmefaili korral.
            System.err.println("Kataloogifaili viga: " + e.getMessage()); // Kuvab faili vea põhjuse.
            System.exit(1); // Väljub enne salvestamata muudatuse kinnitamist.
        } // Sulgeb sisendi.
        System.out.println("Head aega!"); // Kinnitab, et programm lõpetab.
    } // Lõpetab käivitusmeetodi.

    private static Raamatukogu avaKogu(KataloogiFail fail) throws IOException { // Avab faili või alustab näidiskataloogiga.
        try { // Proovib lugeda varasemat seisu.
            return fail.loe(); // Kasutab salvestatud kataloogi.
        } catch (NoSuchFileException e) { // Puuduva faili korral alustab näidistega.
            Raamatukogu kogu = new Raamatukogu(); // Loob uue kataloogi.
            kogu.lisa(new Raamat(1, "Kevade")); // Lisab esimese näidisraamatu.
            kogu.lisa(new Raamat(2, "Rehepapp")); // Lisab teise näidisraamatu.
            kogu.lisa(new Ajakiri(3, "Eesti Loodus")); // Lisab näidisajakirja.
            return kogu; // Annab näidiskataloogi menüüle.
        } // Lõpetab faili olemasolu käsitlemise.
    } // Lõpetab kataloogi avamise.

    private static void kaivitaMenuu(Raamatukogu kogu, KataloogiFail fail, Scanner sisend) throws IOException { // Kordab menüüd.
        while (true) { // Töötleb iga kasutaja tegevuse eraldi.
            System.out.println("\nRAAMATUKOGU\n1 - Kõik teavikud\n2 - Otsi pealkirja järgi" // Kuvab kataloogi vaated.
                    + "\n3 - Saadaval teavikud\n4 - Laenuta\n5 - Tagasta\n6 - Lisa teavik" // Kuvab laenu ja lisamise valikud.
                    + "\n7 - Tähtaja ületanud laenud\n0 - Välju"); // Kuvab hilinenud laenude vaate ja väljumise.
            String valik = kusiRida(sisend, "Valik: ").strip(); // Loeb menüüvaliku tekstina.
            try { // Hoiab vigase sisendi korral menüü avatuna.
                switch (valik) { // Valib numbri järgi tegevuse.
                    case "1" -> kuva(kogu.otsi("", false)); // Kuvab kogu kataloogi.
                    case "2" -> kuva(kogu.otsi(kusiRida(sisend, "Pealkiri või selle osa: ").strip(), false)); // Otsib pealkirjast.
                    case "3" -> kuva(kogu.otsi("", true)); // Kuvab ainult saadaval teavikud.
                    case "4", "5" -> muudaLaenu(kogu, fail, sisend, valik.equals("4")); // Laenutab või tagastab.
                    case "6" -> lisaTeavik(kogu, fail, sisend); // Registreerib uue teaviku.
                    case "7" -> kuva(kogu.leiaUletatudTahtajaga(LocalDate.now())); // Kuvab tänaseks hilinenud laenud.
                    case "0" -> { return; } // Lõpetab menüü.
                    default -> System.out.println("Vali menüüst number 0–7."); // Selgitab lubatud valikuid.
                } // Lõpetab menüüvaliku töötlemise.
            } catch (NumberFormatException e) { // Püüab mittetäisarvulise või liiga suure ID.
                System.out.println("ID peab olema täisarv."); // Selgitab oodatud arvuvormingut.
            } catch (IllegalArgumentException | IllegalStateException e) { // Püüab kataloogi ja laenu reeglite rikkumise.
                System.out.println("Viga: " + e.getMessage()); // Kuvab vea põhjuse.
            } // Lõpetab sisendivea töötlemise.
        } // Läheb tagasi järgmise menüüvaliku juurde.
    } // Lõpetab menüümeetodi.

    private static void lisaTeavik(Raamatukogu kogu, KataloogiFail fail, Scanner sisend) throws IOException { // Registreerib teaviku.
        int id = kusiId(sisend); // Loeb uuele teavikule antud tunnuse.
        String liik = kusiRida(sisend, "Liik (raamat/ajakiri): ").strip().toLowerCase(Locale.ROOT); // Ühtlustab liigi nime.
        String pealkiri = kusiRida(sisend, "Pealkiri: "); // Loeb uue teaviku pealkirja.
        Teavik teavik = Teavik.loo(liik, id, pealkiri); // Loob ja kontrollib teaviku.
        kogu.lisa(teavik); // Lisab kataloogi, kui ID on vaba.
        fail.salvesta(kogu); // Salvestab uue teaviku enne kinnitust.
        System.out.println("Lisatud: " + teavik.getPealkiri()); // Kinnitab lisamist.
    } // Lõpetab lisamise.

    private static void muudaLaenu(Raamatukogu kogu, KataloogiFail fail, Scanner sisend, boolean laenutamine) throws IOException { // Muudab laenu.
        Teavik teavik = kogu.leiaIdJargi(kusiId(sisend)); // Leiab sisestatud tunnusega teaviku.
        String teade; // Hoiab pärast salvestamist kuvatavat kinnitust.
        if (laenutamine) { // Valib laenutuse korral uue tähtaja arvutamise.
            teavik.laenuta(); // Avab aktiivse laenu.
            teade = "Laenutatud: " + teavik.getPealkiri() // Lisab teatesse laenutatud teaviku nime.
                    + ". Laenutusaeg: " + teavik.getLaenutusPaevad() + " päeva." // Lisab laenu pikkuse.
                    + " Tagastustähtaeg: " + teavik.getTagastusTahtaeg() + "."; // Lisab arvutatud kuupäeva.
        } else { // Tagastuse puhul vabastab teaviku.
            teavik.tagasta(); // Sulgeb aktiivse laenu.
            teade = "Tagastatud: " + teavik.getPealkiri(); // Koostab tagastuse kinnituse.
        } // Lõpetab tegevuse valiku.
        fail.salvesta(kogu); // Salvestab uue laenuoleku enne kinnitamist.
        System.out.println(teade); // Kinnitab salvestatud tegevuse.
    } // Lõpetab laenu muutmise.

    private static int kusiId(Scanner sisend) { // Küsib teaviku numbrilist tunnust.
        return Integer.parseInt(kusiRida(sisend, "Teaviku ID: ").strip()); // Teisendab sisendi täisarvuks.
    } // Lõpetab tunnuse küsimise.

    private static String kusiRida(Scanner sisend, String kusimus) { // Küsib kasutajalt ühe rea.
        System.out.print(kusimus); // Kuvab küsimuse enne sisendi lugemist.
        return sisend.nextLine(); // Loeb kogu rea koos sisestatud tühikutega.
    } // Lõpetab rea küsimise.

    private static void kuva(ArrayList<Teavik> teavikud) { // Kuvab kataloogi või otsingu tulemused.
        if (teavikud.isEmpty()) { // Katab olukorra, kus tulemusi pole.
            System.out.println("Ühtegi sobivat teavikut ei leitud."); // Teatab tühjast tulemusest.
        } // Lõpetab tühja nimekirja kontrolli.
        for (Teavik teavik : teavikud) { // Vaatab tulemused järjekorras läbi.
            System.out.println(teavik); // Kuvab teaviku tekstirea.
        } // Lõpetab tulemuste läbimise.
    } // Lõpetab kuvamismeetodi.
} // Lõpetab peaklassi.
