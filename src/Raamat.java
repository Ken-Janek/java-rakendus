// Raamat määrab raamatu liigi ja laenutusaja.
public class Raamat extends Teavik { // Pärib teaviku ühised andmed ja reeglid.
    public Raamat(int id, String pealkiri) { // Loob uue raamatu.
        super(id, pealkiri); // Annab tunnuse ja pealkirja ülemklassile.
    } // Lõpetab konstruktori.

    @Override // Märgib päritud meetodi ülekirjutuse.
    public int getLaenutusPaevad() { return 21; } // Annab raamatu laenutusaja päevades.

    @Override // Märgib päritud meetodi ülekirjutuse.
    public String getLiik() { return "raamat"; } // Annab raamatu liigi nime.
} // Lõpetab raamatu klassi.
