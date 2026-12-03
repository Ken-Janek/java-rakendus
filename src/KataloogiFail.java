// KataloogiFail loeb ja salvestab raamatukogu andmeid UTF-8 tekstifailis.
import java.io.IOException; // Edastab lugemis-, kirjutamis- ja vorminguvead.
import java.nio.charset.StandardCharsets; // Kasutab täpitähtede säilitamiseks UTF-8 kodeeringut.
import java.nio.file.Files; // Loeb ja kirjutab failisüsteemis.
import java.nio.file.Path; // Hoiab kataloogifaili asukohta.
import java.nio.file.StandardCopyOption; // Lubab olemasoleva faili tervikuna asendada.
import java.time.LocalDate; // Loeb salvestatud tähtaja kuupäevana.
import java.time.format.DateTimeParseException; // Tuvastab valesti kirjutatud kuupäeva.
import java.util.ArrayList; // Kogub salvestatavad read.
import java.util.List; // Hoiab failist loetud ridu.

public class KataloogiFail { // Hoiab failivormingu menüüst ja kataloogist eraldi.
    private static final String PAIS = "# Raamatukogu kataloog v1: ID, liik, pealkiri, tagastustähtaeg"; // Tuvastab vormingu.
    private final Path tee; // Määrab kataloogifaili asukoha.

    public KataloogiFail(Path tee) { // Võtab vastu valitud failitee.
        this.tee = tee.toAbsolutePath(); // Leiab samas kaustas paikneva ajutise faili jaoks täistee.
    } // Lõpetab faili seadistamise.

    public Raamatukogu loe() throws IOException { // Taastab kataloogi olemasolevast failist.
        List<String> read = Files.readAllLines(tee, StandardCharsets.UTF_8); // Loeb kogu faili ridade kaupa.
        if (read.isEmpty() || !PAIS.equals(read.get(0))) { // Kontrollib, kas fail on oodatud vormingus.
            throw new IOException("Kataloogifaili päis puudub või vorming on tundmatu."); // Kirjeldab päise viga.
        } // Lõpetab päise kontrolli.
        Raamatukogu kogu = new Raamatukogu(); // Loob andmete taastamiseks tühja kataloogi.
        for (int i = 1; i < read.size(); i++) { // Loeb andmeread alates päisele järgnevast reast.
            try { // Kontrollib iga rida eraldi.
                String[] valjad = read.get(i).split("\t", -1); // Jagab rea ja säilitab tühja tähtaja välja.
                if (valjad.length != 4) { // Nõuab igalt realt nelja välja.
                    throw new IllegalArgumentException("Oodati nelja tabulaatoriga eraldatud välja."); // Selgitab väljade arvu viga.
                } // Lõpetab väljade arvu kontrolli.
                int id = Integer.parseInt(valjad[0]); // Loeb tunnuse täisarvuna.
                LocalDate tahtaeg = valjad[3].isEmpty() ? null : LocalDate.parse(valjad[3]); // Taastab võimaliku tähtaja.
                kogu.lisa(Teavik.loo(valjad[1], id, valjad[2], tahtaeg)); // Taastab õige alamklassi ja kontrollib tunnust.
            } catch (IllegalArgumentException | DateTimeParseException e) { // Püüab andmerea vormingu- ja reeglivead.
                throw new IOException("Kataloogifaili rida " + (i + 1) + ": " + e.getMessage(), e); // Lisab täpse reanumbri.
            } // Lõpetab andmerea kontrolli.
        } // Lõpetab failiridade läbimise.
        return kogu; // Tagastab täielikult taastatud kataloogi.
    } // Lõpetab kataloogifaili lugemise.

    public void salvesta(Raamatukogu kogu) throws IOException { // Kirjutab kataloogi viimase seisu.
        List<String> read = new ArrayList<>(); // Valmistab ette failis olevad read.
        read.add(PAIS); // Kirjutab algusesse vormingu tähise.
        for (Teavik teavik : kogu.otsi("", false)) { // Võtab kõik teavikud kindlas järjekorras.
            String tahtaeg = teavik.isLaenutatud() ? teavik.getTagastusTahtaeg().toString() : ""; // Jätab vaba teaviku tähtaja lahtri tühjaks.
            read.add(String.join("\t", Integer.toString(teavik.getId()), teavik.getLiik(), // Lisab rea algusesse tunnuse ja liigi.
                    teavik.getPealkiri(), tahtaeg)); // Lisab samale reale pealkirja ja tähtaja.
        } // Lõpetab salvestatavate ridade koostamise.
        Path ajutine = Files.createTempFile(tee.getParent(), "raamatukogu-", ".tmp"); // Loob ajutise faili samas kaustas.
        try { // Kaitseb kataloogi kirjutamisvea eest.
            Files.write(ajutine, read, StandardCharsets.UTF_8); // Kirjutab kõigepealt terve uue faili.
            Files.move(ajutine, tee, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); // Asendab vana faili tervikuna.
        } finally { // Koristab ka ebaõnnestunud kirjutamise järel.
            Files.deleteIfExists(ajutine); // Eemaldab alles jäänud ajutise faili.
        } // Lõpetab faili asendamise.
    } // Lõpetab kataloogi salvestamise.
} // Lõpetab kataloogifaili klassi.
