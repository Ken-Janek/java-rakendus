// Raamatukogu hoiab teavikuid ning koostab otsingu ja filtrite tulemused.
import java.time.LocalDate; // Võrdleb laenutähtaegu valitud kalendripäevaga.
import java.util.ArrayList; // Hoiab järjestatavaid otsingutulemusi.
import java.util.Comparator; // Määrab tulemuste järjestuse.
import java.util.HashMap; // Seob teaviku tunnuse objektiga.
import java.util.Locale; // Teisendab otsingu teksti väiketähtedeks.

public class Raamatukogu { // Hoiab kataloogi reeglid menüüst eraldi.
    private final HashMap<Integer, Teavik> teavikud = new HashMap<>(); // Hoiab teavikuid unikaalse ID järgi.

    public void lisa(Teavik teavik) { // Lisab raamatu või ajakirja kataloogi.
        if (teavik == null) { // Kontrollib, kas teavik anti meetodile.
            throw new IllegalArgumentException("Teavik puudub."); // Selgitab puuduvat väärtust.
        } // Lõpetab puuduva teaviku kontrolli.
        if (teavikud.putIfAbsent(teavik.getId(), teavik) != null) { // Lisab ainult vaba tunnuse korral.
            throw new IllegalArgumentException("Sellise ID-ga teavik on juba olemas."); // Selgitab korduva tunnuse viga.
        } // Lõpetab korduva tunnuse kontrolli.
    } // Lõpetab teaviku lisamise.

    public Teavik leiaIdJargi(int id) { // Leiab ühe teaviku tunnuse järgi.
        Teavik teavik = teavikud.get(id); // Küsib tunnusele vastava objekti.
        if (teavik == null) { // Kontrollib, kas tunnus kuulub mõnele teavikule.
            throw new IllegalArgumentException("Sellise ID-ga teavikut ei leitud."); // Selgitab tundmatut tunnust.
        } // Lõpetab tundmatu tunnuse kontrolli.
        return teavik; // Tagastab kataloogis oleva teaviku.
    } // Lõpetab tunnuse järgi otsimise.

    public ArrayList<Teavik> otsi(String otsing, boolean ainultSaadaval) { // Otsib pealkirja osa ja saadavuse järgi.
        ArrayList<Teavik> tulemused = new ArrayList<>(); // Loob kataloogist eraldi tulemuste loendi.
        String otsitav = otsing.toLowerCase(Locale.ROOT); // Muudab otsingu tähesuurusest sõltumatuks.
        for (Teavik teavik : teavikud.values()) { // Vaatab läbi kõik kataloogi teavikud.
            boolean pealkiriSobib = teavik.getPealkiri().toLowerCase(Locale.ROOT).contains(otsitav); // Otsib pealkirjast tekstiosa.
            boolean olekSobib = !ainultSaadaval || !teavik.isLaenutatud(); // Rakendab soovi korral saadavuse filtrit.
            if (pealkiriSobib && olekSobib) { // Nõuab mõlema tingimuse täitmist.
                tulemused.add(teavik); // Lisab sobiva teaviku tulemuste hulka.
            } // Lõpetab ühe tulemuse kontrolli.
        } // Lõpetab kataloogi läbimise.
        tulemused.sort(Comparator.comparing(Teavik::getPealkiri, String.CASE_INSENSITIVE_ORDER) // Järjestab pealkirja järgi.
                .thenComparingInt(Teavik::getId)); // Kasutab võrdse pealkirja puhul tunnust.
        return tulemused; // Tagastab sorditud tulemused.
    } // Lõpetab pealkirjaotsingu.

    public ArrayList<Teavik> leiaUletatudTahtajaga(LocalDate tana) { // Leiab valitud päevaks hilinenud laenud.
        ArrayList<Teavik> tulemused = otsi("", false); // Alustab pealkirja järgi järjestatud kataloogist.
        tulemused.removeIf(teavik -> !teavik.isLaenutatud() // Jätab välja saadaval teavikud.
                || !teavik.getTagastusTahtaeg().isBefore(tana)); // Jätab välja tänase ja tulevase tähtajaga laenud.
        tulemused.sort(Comparator.comparing(Teavik::getTagastusTahtaeg)); // Näitab vanimat tähtaega esimesena.
        return tulemused; // Tagastab hilinenud laenude loendi.
    } // Lõpetab hilinenud laenude otsingu.
} // Lõpetab raamatukogu klassi.
