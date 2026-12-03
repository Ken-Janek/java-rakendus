// Raamat määrab raamatu liigi ja laenutusaja.
import java.time.LocalDate; // Hoiab taastatud raamatu tagastustähtaega.

public class Raamat extends Teavik { // Pärib teaviku ühised andmed ja reeglid.
    public Raamat(int id, String pealkiri) { // Loob uue raamatu.
        super(id, pealkiri); // Annab tunnuse ja pealkirja ülemklassile.
    } // Lõpetab konstruktori.

    Raamat(int id, String pealkiri, LocalDate tahtaeg) { // Taastab raamatu koos tähtajaga.
        super(id, pealkiri, tahtaeg); // Annab kõik salvestatud andmed ülemklassile.
    } // Lõpetab taastava konstruktori.

    @Override // Märgib päritud meetodi ülekirjutuse.
    public int getLaenutusPaevad() { return 21; } // Annab raamatu laenutusaja päevades.

    @Override // Märgib päritud meetodi ülekirjutuse.
    public String getLiik() { return "raamat"; } // Annab raamatu liigi nime.
} // Lõpetab raamatu klassi.
