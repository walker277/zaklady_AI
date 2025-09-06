import java.util.*;
public class Graph {
    //odkaz na pocatecni vrchol
    private String zacatek;
    //odkaz na cilovy vrchol
    private String konec;
    private Map<String, Double> heuristickCena; // mapa Klic predstavuje vrchol a hodnotou je double predstavujici heuristickou cenu
    private Map<String, LinkedList<Hrana>> seznamSousednosti; //mapa sousednosti klic představuje vrchol a LinkedList seznam jeho sousedu
    // Konstruktor
    Graph() {
        seznamSousednosti = new HashMap<>();
        heuristickCena = new HashMap<>();
    }
    /**
     * Pomocna metoda k metode pridejHranu -> prida vrchol do grafu tim ze vlozi do hashmapy dvojci klic (vrchol) a pripravy seznam sousednosti (vrcholy, ktere s vrcholem sousedi)
     * @param vrchol - pridavany vrchol do grafu
     */
    private void pridejVrchol(String vrchol){
        if(!seznamSousednosti.containsKey(vrchol)){
            seznamSousednosti.put(vrchol, new LinkedList<>());
        }
    }
    /**
     * Metoda priradi k vrcholu heuristickou cenu
     * @param vrchol - pridavany vrchol do grafu (klic)
     * @param cena - heuristicka cena (hodnota)
     */
    public void pridejHeuristickouCenu(String vrchol, Double cena){
        if(!heuristickCena.containsKey(vrchol)){
            heuristickCena.put(vrchol, cena);
        }
    }
    /**
     * Prida hranu mezi dvouma vrcholy hranu do grafu, tak ze pod klic (vrchol), ktery je spojen s listem sousednosti priradi hranu obsahujici sousedici vrchol a cenu mezi vrcholi.
     * @param vrcholZ - prvniVrchol
     * @param vrcholDo - druhyVrchol
     * @param cena - cena mezi vrcholem a sousedem
     */
    public void pridejHranu(String vrcholZ, String vrcholDo, Double cena) {
        if(!seznamSousednosti.containsKey(vrcholZ)) { //pokud vrchol jeste v hashmape nemame jako klic (neboli neni v grafu), tak ho pridame
            pridejVrchol(vrcholZ);
        }
        if(!seznamSousednosti.containsKey(vrcholDo)){ //pokud vrchol jeste v hashmape nemame jako klic (neboli neni v grafu), tak ho pridame
            pridejVrchol(vrcholDo);
        }
        seznamSousednosti.get(vrcholDo).add( new Hrana(vrcholZ, cena));//pridame vrchol a cenu ze ktereho de hrana do listu sousedu k vrcholu do ktereho jde hrana
    }
    /**
     * Metoda nastavi cilovi vrchol a jeho heuristickou cenu
     * @param vrchol - klic udavajici vrchol
     * @param cena - heuristicka cena vrcholu
     */
    public void setCil(String vrchol, Double cena){
        konec = vrchol;
        heuristickCena.put(vrchol, cena);
    }
    /**
     * Metadata nastavi pocatecni vrchol a jeho heuristickou cenu
     * @param vrchol - klic udavajici vrchol
     * @param cena - heuristicka cena vrcholu
     */
    public void setPocatecniStav(String vrchol, Double cena){
        zacatek = vrchol;
        heuristickCena.put(vrchol, cena);
    }
    /**
     * Metoda vrati nazev (klic) pocatecniho vrcholu
     * @return string pocatecni vrchol
     */
    public String getPocatecniStav(){
        return this.zacatek;
    }
    /**
     * Metoda vrati nazev (klic) koncoveho vrcholu
     * @return
     */
    public String getCil(){
        return this.konec;
    }
    /**
     * Metoda vrati seznamSousednosti
     * @return seznamSousednosti (hasMapa) - klic (vrchol) hodnota(seznam sousednich vrcholu s cenou hrany)
     */
    public Map<String, LinkedList<Hrana>> getSeznamSousednosti() {
        return seznamSousednosti;
    }
    /**
     * Metoda vrati heuristickou cenu vrcholu
     * @return heuristickCena (hashMapa) - klic (vrchol) hodnota (heuristicka cena)
     */
    public Map<String, Double> getHeuristickCena() {
        return heuristickCena;
    }
    /**
     * Metoda projde graf Astar algoritmem a vypise Cestu a jeji cenu. Vyuzivat 2 hashMap a prioritni Fronty.
     * Principialne funguje metoda tak ze z fornty pollne prvek s nejnizsi ohodnocenim podle g fce. Dale proveri jestli
     * k sousedum pres aktualni vrchol nevede kratsi cesta, pokud ano tak souseda priradi do fronty pokud se tam jeste nenachazi.
     */
    public void Astar(){
        PriorityQueue<Vrchol> prioritniFronta = new PriorityQueue<>(); // prioritní fronta ktera se sortuje podle compareTo ve tride Vrchol
        Map<String, Double> cenaCestyKVrcholu = new HashMap<>(); //Klicem je Vrchol kteremu je prirazena hodnota, coz je aktualni cena cesty k vrcholu
        Map<String, Vrchol> odkudJsmePrisli = new HashMap<>(); // Klicem je vrchol a hodnotou je Vrchol pres ktery jsme k vrcholu dosli -> slouzi pro zpetne sestaveni cest

        //Vytvorime pocatecni vrchol (vrchol, a jeho Astar cena)
        Vrchol pocatecniStav = new Vrchol(getPocatecniStav());
        pocatecniStav.setG((double) 0, getHeuristickCena().get(getPocatecniStav()));
        //pridame do fronty
        prioritniFronta.add(pocatecniStav);
        //pridame realnou cenu cesty do vrcholu
        cenaCestyKVrcholu.put(getPocatecniStav(), (double) 0);
        //promena drzici aktualni vrchol s kterym se pracuje
        Vrchol aktualni;
        while(!prioritniFronta.isEmpty()){//dokud fronta neni prazdna
            aktualni = prioritniFronta.poll();//vybere prvek s nejnižším g a odebereme ho z fronty
            System.out.println("Aktualní: " + aktualni.getVrchol());
            //test jestli jsme dosli do ciloveho stavu
            if(aktualni.getVrchol().equals(getCil())){
                //zalozime list pro vypis
                LinkedList<String> cesta = new LinkedList<>();
                double cena = cenaCestyKVrcholu.get(getCil());
                while (aktualni!=null){
                    cesta.add(aktualni.getVrchol()); //pridame do listu nazev vrcholu
                    aktualni = odkudJsmePrisli.getOrDefault(aktualni.getVrchol(),null); //presuneme se na vrchol od ktereho jsme prisli
                }
                System.out.println("Cesta: ");
                for (int i = cesta.size()-1; i>= 0; i--){//zpetne vypiseme vrcholi a tim dostaneme cestu
                    System.out.println(cesta.get(i));
                }
                System.out.println("celková cena je: "+cena);
                return;
            }
            //jdeme pres vsechny sousedy aktualniho vrcholu
            for(int i = 0; i < getSeznamSousednosti().get(aktualni.getVrchol()).size(); i++){
                //zjistime cenu cesty k aktualnimu vrcholu, pokud jeste vrchol v tabulce neni tak nastavime nekonecno
                double cenaCestyKAktualnimuVrcholu = cenaCestyKVrcholu.getOrDefault(aktualni.getVrchol(), Double.MAX_VALUE);
                //cena cesty z aktulniho vrcholu do souseda
                double cenaAktualniSoused = getSeznamSousednosti().get(aktualni.getVrchol()).get(i).getCenaCesty();
                //secteme cenu cesty k aktualnimu vrcholu plus cenu cesty do souseda
                double cenaCestykSousedoviAktualnihoVrcholu = cenaCestyKAktualnimuVrcholu + cenaAktualniSoused;
                //ziskame nazev sousedniho vrcholu (klic)
                String sousedniVrchol = getSeznamSousednosti().get(aktualni.getVrchol()).get(i).getVrchol();
                //zjistime cenu cesty k sousednimu vrcholu, pokud jeste vrchol v tabulce neni tak nastavime nekonecno
                double cenaCestyKSousednimuVrcholu = cenaCestyKVrcholu.getOrDefault(sousedniVrchol, Double.MAX_VALUE);
                //jestlize nove vypocitana cena cesty z pocatecniho pres aktualni az do sousedniho je mensi nez aktualni cena cesty v mape k sousednimu tak musíme aktualizovat
                if(cenaCestykSousedoviAktualnihoVrcholu < cenaCestyKSousednimuVrcholu){
                    //aktualizujeme cenu
                    cenaCestyKVrcholu.put(sousedniVrchol, cenaCestykSousedoviAktualnihoVrcholu);
                    //aktualizujeme odkud jsme prisli pro vypsani zpetne cesty az narazime na cil
                    odkudJsmePrisli.put(sousedniVrchol, aktualni);
                    //vytvorime sousedni Vrchol aktualniho vrcholu
                    Vrchol soused = new Vrchol(sousedniVrchol);
                    //spocitame hodnotu funkce g
                    soused.setG(cenaCestykSousedoviAktualnihoVrcholu, getHeuristickCena().get(sousedniVrchol));
                    //pridame souseda do fronty
                    if(!prioritniFronta.contains(soused)){
                        prioritniFronta.add(soused);
                    }
                }

            }
        }

    }

}
