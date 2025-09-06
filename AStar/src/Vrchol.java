public class Vrchol implements Comparable<Object> {
    public String vrchol;//nazev Vrcholu
    public Double g; //g predstavuje hodnotu funkce g = f + h , kdy h je heuristicka cena a f je aktualni vzdalenost do vrcholu
    //Konstruktor
    public Vrchol(String vrchol){
        this.vrchol = vrchol;
    }
    /**
     * Seter pro nastaveni hodnoty funkce g
     * @param vzdalenost - realna vzdalenost do vrcholu
     * @param heuristickaCena - heuristicka cena do vrcholu
     */
    public void setG(Double vzdalenost, Double heuristickaCena){
        this.g = vzdalenost + heuristickaCena;
    }
    /**
     * Vrati hodnotu funkce g
     * @return double g
     */
    public Double getG() {
        return g;
    }
    /**
     * Vrati nazev vrcholu
     * @return string vrchol
     */
    public String getVrchol() {
        return vrchol;
    }
    /**
     * Compare to metoda pro porovnavani v prioritni fronte. Pokud je g mensi pak ma prvke vetsi prioritu
     * @param o Object
     * @return mensi nez 0 je mensi, rovno nule je vetsi, vetsi jak nula je vetsi
     */
    @Override
    public int compareTo(Object o) {
        Vrchol v = ((Vrchol)o);
        if( (getG()-v.getG()) < 0 ){
            return -1;
        }else if((getG()-v.getG()) > 0 ) {
            return 1;
        } else{
            return 0;
        }
    }
}
