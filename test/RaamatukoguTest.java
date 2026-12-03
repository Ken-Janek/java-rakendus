// RaamatukoguTest kontrollib kataloogi, laenutamist ja failipüsivust ilma väliste teekideta.
import java.io.IOException; // Lubab failitestidel teatada I/O-vigadest.
import java.nio.charset.StandardCharsets; // Loeb ja kirjutab testifaile UTF-8 kodeeringus.
import java.nio.file.Files; // Loob ja eemaldab ajutisi andmefaile.
import java.nio.file.Path; // Hoiab ajutise faili asukohta.
import java.nio.file.StandardOpenOption; // Lubab vigase rea faili lõppu lisada.
import java.time.LocalDate; // Määrab süsteemikuupäevast sõltumatud testikuupäevad.
import java.util.List; // Võrdleb oodatud ja tegelikku teavikute järjestust.
import java.util.Objects; // Võrdleb ka tühja väärtusega tulemusi.

public class RaamatukoguTest { // Koondab ühe käsuga käivitatavad testid.
    public static void main(String[] args) throws IOException { // Käivitab kõik kontrollid järjest.
        testi("Pealkirjaotsing ja sortimine", RaamatukoguTest::testiOtsingut); // Kontrollib olemasolevat otsingut.
        testi("Saadaval teavikute filter", RaamatukoguTest::testiSaadavust); // Kontrollib saadavust laenamise ajal.
        testi("Raamatu ja ajakirja tähtajad", RaamatukoguTest::testiTahtaegu); // Kontrollib mõlema liigi tähtaja arvutust.
        testi("Hilinenud laenude piir ja järjestus", RaamatukoguTest::testiHilinenudLaene); // Kontrollib kuupäeva piirjuhtu.
        testi("Laenutamine, tagastamine ja olekuvead", RaamatukoguTest::testiLaenuOlekut); // Kontrollib olekumuutusi.
        testi("Registreerimine ja vigane sisend", RaamatukoguTest::testiRegistreerimist); // Kontrollib lisamise reegleid.
        testi("Kataloogi ja laenu taastamine failist", RaamatukoguTest::testiPusivust); // Kontrollib kahte salvestust.
        testi("Katkise andmerea veateade", RaamatukoguTest::testiVigastFaili); // Kontrollib lugemise veajuhtu.
        System.out.println("Kõik testid läbisid."); // Kuvab kokkuvõtte pärast viimast edukat testi.
    } // Lõpetab testide käivitamise.

    private static void testiOtsingut() { // Kontrollib osalist otsingut ja järjestust.
        Raamatukogu kogu = new Raamatukogu(); // Alustab tühja kataloogiga.
        kogu.lisa(new Raamat(1, "Kevade teine osa")); // Lisab hiljem sorteeruva pealkirja.
        kogu.lisa(new Raamat(2, "Kevade")); // Lisab varem sorteeruva pealkirja.
        kogu.lisa(new Ajakiri(3, "Eesti Loodus")); // Lisab pealkirja, mis otsingusse ei sobi.
        kontrolli(List.of(2, 1), idLoend(kogu.otsi("KEV", false))); // Otsib tähesuurusest sõltumata.
        kontrolli(List.of(), idLoend(kogu.otsi("puuduv", false))); // Kontrollib tühja tulemust.
    } // Lõpetab otsingutesti.

    private static void testiSaadavust() { // Kontrollib saadavust enne ja pärast tagastamist.
        Raamatukogu kogu = new Raamatukogu(); // Alustab tühja kataloogiga.
        Teavik laen = new Raamat(1, "Kevade"); // Loob laenutatava raamatu.
        laen.laenuta(LocalDate.of(2026, 1, 1)); // Märgib raamatu laenutatuks.
        kogu.lisa(laen); // Lisab laenutatud raamatu kataloogi.
        kogu.lisa(new Raamat(2, "Rehepapp")); // Lisab saadaval raamatu.
        kontrolli(List.of(2), idLoend(kogu.otsi("", true))); // Näeb ainult vaba raamatut.
        laen.tagasta(); // Vabastab laenutatud raamatu.
        kontrolli(List.of(1, 2), idLoend(kogu.otsi("", true))); // Näeb pärast tagastust mõlemat.
    } // Lõpetab saadavuse testi.

    private static void testiTahtaegu() { // Kontrollib liigist sõltuvat tähtaja arvutust.
        LocalDate algus = LocalDate.of(2024, 2, 25); // Valib liigaasta veebruari lõpu.
        Teavik raamat = new Raamat(1, "Kevade"); // Loob raamatu ühise teaviku tüübi kaudu.
        Teavik ajakiri = new Ajakiri(2, "Eesti Loodus"); // Loob ajakirja ühise teaviku tüübi kaudu.
        raamat.laenuta(algus); // Rakendab raamatu 21-päevast laenutust.
        ajakiri.laenuta(algus); // Rakendab ajakirja 7-päevast laenutust.
        kontrolli(LocalDate.of(2024, 3, 17), raamat.getTagastusTahtaeg()); // Kontrollib raamatu tähtaega pärast kuuvahetust.
        kontrolli(LocalDate.of(2024, 3, 3), ajakiri.getTagastusTahtaeg()); // Kontrollib ajakirja tähtaega pärast kuuvahetust.
    } // Lõpetab tähtaegade testi.

    private static void testiHilinenudLaene() { // Kontrollib tähtaja piiri ja sortimist.
        Raamatukogu kogu = new Raamatukogu(); // Alustab tühja kataloogiga.
        LocalDate tana = LocalDate.of(2026, 1, 25); // Valib kindla võrdluskuupäeva.
        kogu.lisa(Teavik.loo("raamat", 1, "Anna", tana.minusDays(1))); // Lisab eile hilinenud laenu.
        kogu.lisa(Teavik.loo("ajakiri", 2, "Zebra", tana.minusDays(2))); // Lisab kõige vanema tähtaja.
        kogu.lisa(Teavik.loo("raamat", 3, "Kevade", tana)); // Lisab täna tagastatava laenu.
        kogu.lisa(Teavik.loo("raamat", 4, "Sügis", tana.plusDays(1))); // Lisab homme tagastatava laenu.
        kogu.lisa(new Ajakiri(5, "Täheke")); // Lisab saadaval teaviku.
        kontrolli(List.of(2, 1), idLoend(kogu.leiaUletatudTahtajaga(tana))); // Ootab ainult hilinenud laene vanuse järgi.
    } // Lõpetab hilinenud laenude testi.

    private static void testiLaenuOlekut() { // Kontrollib lubatud tegevuste järjekorda.
        Teavik teavik = new Raamat(1, "Kevade"); // Loob saadaval raamatu.
        LocalDate algus = LocalDate.of(2026, 1, 1); // Valib kindla laenutuspäeva.
        ootaErandit(IllegalStateException.class, teavik::tagasta); // Keelab laenuta raamatu tagastuse.
        teavik.laenuta(algus); // Avab laenu.
        ootaErandit(IllegalStateException.class, () -> teavik.laenuta(algus.plusDays(1))); // Keelab teise aktiivse laenu.
        kontrolli(algus.plusDays(21), teavik.getTagastusTahtaeg()); // Kontrollib, et korduskatse tähtaega ei muutnud.
        teavik.tagasta(); // Sulgeb laenu.
        kontrolli(null, teavik.getTagastusTahtaeg()); // Kontrollib tähtaja eemaldamist.
        teavik.laenuta(algus.plusDays(2)); // Avab pärast tagastust uue laenu.
        kontrolli(algus.plusDays(23), teavik.getTagastusTahtaeg()); // Kontrollib uue laenu tähtaega.
    } // Lõpetab laenu oleku testi.

    private static void testiRegistreerimist() { // Kontrollib lisamist ja vigaseid andmeid.
        Raamatukogu kogu = new Raamatukogu(); // Alustab tühja kataloogiga.
        kogu.lisa(Teavik.loo("ajakiri", 8, "  Täheke  ")); // Lisab kehtiva ajakirja.
        ootaErandit(IllegalArgumentException.class, () -> kogu.lisa(new Raamat(8, "Teine"))); // Keelab korduva tunnuse.
        ootaErandit(IllegalArgumentException.class, () -> Teavik.loo("dvd", 9, "Film")); // Keelab tundmatu liigi.
        ootaErandit(IllegalArgumentException.class, () -> new Raamat(0, "Raamat")); // Keelab nullist algava tunnuse.
        ootaErandit(IllegalArgumentException.class, () -> new Raamat(9, " ")); // Keelab tühja pealkirja.
        ootaErandit(IllegalArgumentException.class, () -> new Raamat(9, "Peal\tkiri")); // Keelab failivälja eraldaja pealkirjas.
        ootaErandit(IllegalArgumentException.class, () -> kogu.leiaIdJargi(9)); // Kontrollib tundmatut tunnust.
        kontrolli("Täheke", kogu.leiaIdJargi(8).getPealkiri()); // Kinnitab, et pealkiri puhastati ja säilis.
    } // Lõpetab registreerimistesti.

    private static void testiPusivust() throws IOException { // Kontrollib uue kataloogi avamist failist.
        Path tee = Files.createTempFile("raamatukogu-test-", ".tsv"); // Loob isoleeritud andmefaili.
        try { // Hoiab ajutise faili koristuse testitulemusest sõltumatuna.
            KataloogiFail fail = new KataloogiFail(tee); // Seob salvestaja testifailiga.
            Raamatukogu algne = new Raamatukogu(); // Koostab esimese kataloogi.
            Teavik ajakiri = new Ajakiri(4, "Õhtuleht"); // Loob täpitähega pealkirja.
            ajakiri.laenuta(LocalDate.of(2026, 1, 1)); // Laenutab enne salvestamist.
            algne.lisa(ajakiri); // Lisab aktiivse laenuga ajakirja.
            algne.lisa(new Raamat(5, "Kevade")); // Lisab saadaval raamatu.
            fail.salvesta(algne); // Kirjutab esimese seisu faili.
            Raamatukogu taastatud = new KataloogiFail(tee).loe(); // Laeb seisu uude kataloogi.
            Teavik laen = taastatud.leiaIdJargi(4); // Leiab taastatud ajakirja.
            kontrolli("Õhtuleht", laen.getPealkiri()); // Kontrollib täpitähtede säilimist.
            kontrolli(Ajakiri.class, laen.getClass()); // Kontrollib ajakirja tüübi säilimist.
            kontrolli(LocalDate.of(2026, 1, 8), laen.getTagastusTahtaeg()); // Kontrollib algse tähtaja säilimist.
            kontrolli(Raamat.class, taastatud.leiaIdJargi(5).getClass()); // Kontrollib raamatu tüübi säilimist.
            kontrolli(List.of(5), idLoend(taastatud.otsi("", true))); // Kontrollib taastatud saadavust.
            laen.tagasta(); // Tagastab taastatud laenu.
            fail.salvesta(taastatud); // Salvestab tagastuse sama faili peale.
            kontrolli(false, fail.loe().leiaIdJargi(4).isLaenutatud()); // Kontrollib, et tagastus kehtib ka uuel avamisel.
        } finally { // Koristab testifaili ka vea puhul.
            Files.deleteIfExists(tee); // Eemaldab ajutise kataloogifaili.
        } // Lõpetab testifaili kasutamise.
    } // Lõpetab püsivustesti.

    private static void testiVigastFaili() throws IOException { // Kontrollib vigase kuupäevaga kataloogifaili.
        Path tee = Files.createTempFile("raamatukogu-viga-", ".tsv"); // Loob eraldi failinäite.
        try { // Tagab ajutise faili koristamise.
            KataloogiFail fail = new KataloogiFail(tee); // Seob lugeja testifailiga.
            fail.salvesta(new Raamatukogu()); // Kirjutab faili kehtiva päise.
            String viganeRida = "4\traamat\tKevade\t2026-02-29\n"; // Valib kuupäeva, mida kalendris ei ole.
            Files.writeString(tee, viganeRida, StandardCharsets.UTF_8, StandardOpenOption.APPEND); // Lisab vigase rea.
            IOException viga = ootaErandit(IOException.class, fail::loe); // Nõuab lugemisel failiviga.
            kontrolli(true, viga.getMessage().contains("rida 2")); // Kontrollib reanumbrit veateates.
            kontrolli(true, Files.readString(tee, StandardCharsets.UTF_8).endsWith(viganeRida)); // Kontrollib algse faili säilimist.
        } finally { // Koristab testifaili sõltumata lugemistulemusest.
            Files.deleteIfExists(tee); // Eemaldab vigase testifaili.
        } // Lõpetab vigase faili kasutamise.
    } // Lõpetab vigase faili testi.

    private static List<Integer> idLoend(List<Teavik> teavikud) { // Teisendab teavikud kontrollitavateks ID-deks.
        return teavikud.stream().map(Teavik::getId).toList(); // Säilitab algse tulemuste järjekorra.
    } // Lõpetab tunnuste kogumise.

    private static void kontrolli(Object oodatud, Object tegelik) { // Võrdleb oodatud ja tegelikku tulemust.
        if (!Objects.equals(oodatud, tegelik)) { // Tuvastab erinevuse, sealhulgas puuduva väärtuse.
            throw new AssertionError("Oodati " + oodatud + ", saadi " + tegelik); // Peatab testi koos erinevusega.
        } // Lõpetab tulemuse võrdlemise.
    } // Lõpetab väärtuse kontrolli.

    private static <T extends Exception> T ootaErandit(Class<T> liik, Katse katse) { // Kontrollib oodatud erandit.
        try { // Proovib tegevust, mis peab ebaõnnestuma.
            katse.kaivita(); // Käivitab kontrollitava tegevuse.
        } catch (Exception e) { // Vaatab tekkinud erandi tüüpi.
            if (liik.isInstance(e)) { // Kontrollib, kas erand sobib oodatud tüübiga.
                return liik.cast(e); // Tagastab erandi, et saaks kontrollida ka veateadet.
            } // Lõpetab eranditüübi võrdluse.
            throw new AssertionError("Oodati erandit " + liik.getSimpleName(), e); // Näitab ootamatut erandit.
        } // Lõpetab tegevuse erandi käsitlemise.
        throw new AssertionError("Puudub oodatud erand " + liik.getSimpleName()); // Märgib, kui erand jäi tekkimata.
    } // Lõpetab erandi kontrolli.

    private static void testi(String nimi, Katse katse) throws IOException { // Käivitab ühe nimetatud testi.
        katse.kaivita(); // Käivitab testi kontrollid.
        System.out.println("OK – " + nimi); // Kuvab eduka testi nime.
    } // Lõpetab ühe testi käivitamise.

    private interface Katse { // Kirjeldab testis käivitatavat tegevust.
        void kaivita() throws IOException; // Lubab teha ka failioperatsioone.
    } // Lõpetab testitegevuse liidese.
} // Lõpetab testiklassi.
