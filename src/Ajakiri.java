// Ajakiri määrab ajakirja liigi ja laenutusaja.
import java.time.LocalDate; // Hoiab taastatud ajakirja tagastustähtaega.

public class Ajakiri extends Teavik { // Pärib teaviku ühised andmed ja reeglid.
    public Ajakiri(int id, String pealkiri) { // Loob uue ajakirja.
        super(id, pealkiri); // Annab tunnuse ja pealkirja ülemklassile.
    } // Lõpetab konstruktori.

    Ajakiri(int id, String pealkiri, LocalDate tahtaeg) { // Taastab ajakirja koos tähtajaga.
        super(id, pealkiri, tahtaeg); // Annab kõik salvestatud andmed ülemklassile.
    } // Lõpetab taastava konstruktori.

    @Override // Märgib päritud meetodi ülekirjutuse.
    public int getLaenutusPaevad() { return 7; } // Annab ajakirja laenutusaja päevades.

    @Override // Märgib päritud meetodi ülekirjutuse.
    public String getLiik() { return "ajakiri"; } // Annab ajakirja liigi nime.
} // Lõpetab ajakirja klassi.
