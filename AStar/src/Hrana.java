public class Hrana {
    String Vrchol;//nazev vrcholu do ktereho jde hrana
    double cenaCesty; //cena cesty mezi vrcholi
    //konstruktor
    public Hrana (String v, Double cena){
        Vrchol = v;
        cenaCesty = cena;
    }
    /**
     * Vrati cenu cesty
     * @return double - cena cesty
     */
    public double getCenaCesty() {
        return cenaCesty;
    }

    /**
     * Vrati nazev vrcholu
     * @return string vrchol
     */
    public String getVrchol() {
        return Vrchol;
    }
}
