public class Predmet {
    //poradove cislo predmetu
    private final int poradoveCisloPredmetu;
    //hmotnost predmetu
    private final int W;
    //cena predmetu
    private final int C;
    //Konstruktor
    public Predmet(int cislo, int W, int C){
        this.W = W;
        this.C = C;
        poradoveCisloPredmetu = cislo;
    }
    //geter k vaze
    public int getW() {
        return W;
    }
    //getter k cene
    public int getC() {
        return C;
    }

    @Override
    public String toString() {
        return " poradove Cislo Predmetu = " + poradoveCisloPredmetu +
                ", hmotnost (W) = " + W +
                ", cena (C) = " + C;
    }
}
