// Teavik hoiab raamatute ja ajakirjade ühiseid andmeid ning laenutamise reegleid.
import java.time.LocalDate; // Kasutab kellajata kalendrikuupäeva.
import java.util.Objects; // Kontrollib meetodi kohustuslikku kuupäeva.

public abstract class Teavik { // Kirjeldab mõlema teavikuliigi ühist alust.
    private final int id; // Hoiab teaviku muutumatut tunnust.
    private final String pealkiri; // Hoiab teaviku muutumatut pealkirja.
    private LocalDate tagastusTahtaeg; // Tühi väärtus tähendab, et teavik on saadaval.

    protected Teavik(int id, String pealkiri) { // Loob saadaval oleva teaviku.
        if (id <= 0 || pealkiri == null || pealkiri.isBlank()) { // Kontrollib tunnust ja pealkirja.
            throw new IllegalArgumentException("ID peab olema positiivne ja pealkiri täidetud."); // Selgitab sisendiviga.
        } // Lõpetab andmete kontrolli.
        this.id = id; // Jätab tunnuse meelde.
        this.pealkiri = pealkiri.trim(); // Eemaldab pealkirja äärtest liigsed tühikud.
    } // Lõpetab konstruktori.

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

    @Override // Märgib päritud kuvamismeetodi ülekirjutuse.
    public String toString() { // Koostab teaviku menüüs kuvatava rea.
        String olek = isLaenutatud() ? "laenutatud, tähtaeg " + tagastusTahtaeg : "saadaval"; // Lisab aktiivse tähtaja.
        return id + " | " + pealkiri + " | " + getLaenutusPaevad() + " päeva | " + olek; // Ühendab kuvatavad andmed.
    } // Lõpetab kuvamismeetodi.
} // Lõpetab teaviku klassi.
