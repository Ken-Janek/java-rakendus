// Teavik hoiab raamatute ja ajakirjade ühiseid andmeid ning laenutamise reegleid.
import java.time.LocalDate; // Kasutab kellajata kalendrikuupäeva.
import java.util.Objects; // Kontrollib meetodi kohustuslikku kuupäeva.

public abstract class Teavik { // Kirjeldab mõlema teavikuliigi ühist alust.
    private final int id; // Hoiab teaviku muutumatut tunnust.
    private final String pealkiri; // Hoiab teaviku muutumatut pealkirja.
    private LocalDate tagastusTahtaeg; // Tühi väärtus tähendab, et teavik on saadaval.

    protected Teavik(int id, String pealkiri) { // Loob saadaval oleva teaviku.
        this(id, pealkiri, null); // Annab algväärtuseks puuduva tagastustähtaja.
    } // Lõpetab uue teaviku konstruktori.

    protected Teavik(int id, String pealkiri, LocalDate tahtaeg) { // Loob teaviku koos võimaliku laenutähtajaga.
        if (id <= 0 || pealkiri == null || pealkiri.isBlank()) { // Kontrollib tunnust ja pealkirja.
            throw new IllegalArgumentException("ID peab olema positiivne ja pealkiri täidetud."); // Selgitab sisendiviga.
        } // Lõpetab andmete kontrolli.
        if (pealkiri.contains("\t") || pealkiri.contains("\r") || pealkiri.contains("\n")) { // Nõuab ühe väljaga pealkirja.
            throw new IllegalArgumentException("Pealkiri peab olema ühel real ja tabulaatorita."); // Selgitab tekstipiirangut.
        } // Lõpetab pealkirja vormingu kontrolli.
        this.id = id; // Jätab tunnuse meelde.
        this.pealkiri = pealkiri.trim(); // Eemaldab pealkirja äärtest liigsed tühikud.
        this.tagastusTahtaeg = tahtaeg; // Taastab vajaduse korral olemasoleva tähtaja.
    } // Lõpetab konstruktori.

    public static Teavik loo(String liik, int id, String pealkiri) { // Loob kasutaja valitud liigiga teaviku.
        return loo(liik, id, pealkiri, null); // Uuel teavikul puudub aktiivne laen.
    } // Lõpetab uue teaviku loomise.

    static Teavik loo(String liik, int id, String pealkiri, LocalDate tahtaeg) { // Loob ka failist taastatud teaviku.
        return switch (liik) { // Valib konkreetse klassi liigi nime järgi.
            case "raamat" -> new Raamat(id, pealkiri, tahtaeg); // Loob raamatu.
            case "ajakiri" -> new Ajakiri(id, pealkiri, tahtaeg); // Loob ajakirja.
            default -> throw new IllegalArgumentException("Liik peab olema raamat või ajakiri."); // Selgitab tundmatut liiki.
        }; // Lõpetab liigi valiku.
    } // Lõpetab teaviku loomise.

    public int getId() { return id; } // Tagastab tunnuse.
    public String getPealkiri() { return pealkiri; } // Tagastab pealkirja.
    public boolean isLaenutatud() { return tagastusTahtaeg != null; } // Tuletab laenu oleku tähtajast.
    public LocalDate getTagastusTahtaeg() { return tagastusTahtaeg; } // Tagastab aktiivse laenu tähtaja.

    public void laenuta() { // Laenutab teaviku alates tänasest.
        laenuta(LocalDate.now()); // Kasutab sama reeglit kui kuupäevaga ülekoormus.
    } // Lõpetab tänase laenutuse meetodi.

    public void laenuta(LocalDate laenutusKuupaev) { // Laenutab antud kalendrikuupäevast.
        if (isLaenutatud()) { // Kontrollib, kas aktiivne laen on juba olemas.
            throw new IllegalStateException("See teavik on juba laenutatud."); // Keelab korduva laenutamise.
        } // Lõpetab laenu oleku kontrolli.
        tagastusTahtaeg = Objects.requireNonNull(laenutusKuupaev).plusDays(getLaenutusPaevad()); // Liidab liigi laenutusaja.
    } // Lõpetab laenutamise.

    public void tagasta() { // Tagastab aktiivse laenuga eksemplari.
        if (!isLaenutatud()) { // Kontrollib, kas laenu üldse on.
            throw new IllegalStateException("See teavik ei ole laenutatud."); // Keelab korduva tagastamise.
        } // Lõpetab tagastuse oleku kontrolli.
        tagastusTahtaeg = null; // Teeb teaviku uuesti saadavaks.
    } // Lõpetab tagastamise.

    public abstract int getLaenutusPaevad(); // Jätab päevade arvu määramise alamklassile.
    public abstract String getLiik(); // Jätab liigi nime määramise alamklassile.

    @Override // Märgib päritud kuvamismeetodi ülekirjutuse.
    public String toString() { // Koostab teaviku menüüs kuvatava rea.
        String olek = isLaenutatud() ? "laenutatud, tähtaeg " + tagastusTahtaeg : "saadaval"; // Lisab aktiivse tähtaja.
        return id + " | " + pealkiri + " | " + getLiik() + " | " // Kuvab tunnuse, pealkirja ja liigi.
                + getLaenutusPaevad() + " päeva | " + olek; // Lisab laenutusaja ja oleku.
    } // Lõpetab kuvamismeetodi.
} // Lõpetab teaviku klassi.
