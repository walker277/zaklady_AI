import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Random;
import java.util.Stack;
public class Main {
    //uchovava maximalni moznou kapacitu batohu
    public static int kapacitaBatohu;
    //atribut potrebny v rekurzi pro umisteni chromozomu do pole prvni generaci populace
    public static int volnyIndex;
    //pocet predmetu
    public static int pocetPredmetu;
    //urcuje index ve vektoruStavuBatohu na kterem se bude nachazet vysledek fitness funkce chromozomu
    public static int indexOhodnoceniChromozomu;
    //uchovava nejlepsi chromozom skrz vsechny generace
    public static int[] nejlepsi = null;
    //pole obsahujici vsechny predmety
    public static Predmet[] predmety;
     /**
     * Metoda nejdrive nacte data ze souboru. Vygeneruje prvni populaci. Nasledne vytvori krizenim rodicu a mutacemi potomku dalsich
     * 1000 novych populcaci. Pri tom si drzi odkaz na nejlepsiho potomka zkrz vsechny generace a toho nasledne vypise.
     * @param args - parametry prikazove radky
     * @throws IOException - vyjimka
     */
    public static void main(String[] args) throws IOException {
        //nacteme data ze souboru
        nactiDataZeSouboru();
        //pripravime pole pro prvni populaci
        int[][] populace;
        //pripravime chromozomy
        //vygenerujVsechnyChromozomi(populace, vektorStavuBatohu, 0);
        populace = vygenerujNahodnouPopulaci(10,pocetPredmetu);
        //vytvorime 1000 dalsich generaci a budeme sledovat toho nejlepsiho jedince coz urcuje fitness funkce
        int[] nejlepsiJedinec;
        for (int i = 0; i < 1000; i++){
            //vytvorime novou populaci
            populace = vytvorNovouPopulaci(populace);
            //vybereme z populace nejlepsiho jedince
            nejlepsiJedinec = vyberNejlepsihoJedince(populace);
            //porovname nejlepsiho jedince z aktualni genereace s tim nejlepsim predchozim
            if (nejlepsi == null || (nejlepsiJedinec != null && nejlepsi[indexOhodnoceniChromozomu] < nejlepsiJedinec[indexOhodnoceniChromozomu])) {
                // aktualizujeme nejlepsiho jedince
                nejlepsi = nejlepsiJedinec;
            }
        }
        //vypis
        vypisJedince(nejlepsi);
    }
    /**
     * Metoda rekurzivne vygeneruje vsechny chromozomi.
     * @param populace - pole kam se ukladaji vektory
     * @param vektorStavuBatohu - vektor s fitness funkci (1 predmet se nachazi v batohu, 0 nenachazi)
     * @param index - index daneho predmetu pod kterym je ulozen v poli predmety
     */
    public static void vygenerujVsechnyChromozomi(int[][] populace, int[] vektorStavuBatohu, int index) {
        //uz jsme prosli vsecny predmety a tim padem muzeme vypocitat fitness funkci a ulozit chromozom do populace
        if (index == pocetPredmetu) {
                //vypocitame fitness funkci a ulozime na prislusne misto v poli
                vektorStavuBatohu[indexOhodnoceniChromozomu] = vypocitejCenu(vektorStavuBatohu);
                populace[volnyIndex] = vektorStavuBatohu.clone();
                //navysime index pro ulozeni do pole
                volnyIndex++;
            return;
        }
        //nastavime na 1
        vektorStavuBatohu[index] = 1;
        //rekurzivne spustime algoritmus
        vygenerujVsechnyChromozomi(populace, vektorStavuBatohu, index + 1);
        //pak nastavime na 0
        vektorStavuBatohu[index] = 0;
        //rekurzivne spustime algoritmus
        vygenerujVsechnyChromozomi(populace, vektorStavuBatohu, index + 1);
    }
    /**
     * Vytvorime novou populaci z predchozi, tak ze vybereme rodice zkrizime je a potomky zmutujeme.
     * @param populace - predchozi populace (z teto populace vybirame rodice)
     * @return novaPopulace (nova populace)
     */
    public static int[][] vytvorNovouPopulaci(int[][] populace) {
        // pole pro novou populaci
        int[][] novaPopulace = new int[populace.length][];
        // pole pro potomky
        int[][] potomci;
        //jdeme pres dva rodice ktere nahradime 2 potomky
        for (int i = 0; i < populace.length; i += 2) {
            // vybereme rodice
            int indexRodice1 = vyberRodice(populace);
            int indexRodice2 = vyberRodice(populace);
            // zkrizime rodice a vytvorime 2 potomky
            potomci = zkrizRodice(populace[indexRodice1], populace[indexRodice2]);
            int[] potomek1 = potomci[0];
            int[] potomek2 = potomci[1];
            //zmutujeme potomky
            potomek1 = zmutuj(potomek1);
            potomek2 = zmutuj(potomek2);
            //pridame potomky do populace
            novaPopulace[i] = potomek1;
            novaPopulace[i + 1] = potomek2;
        }
        //vratime populaci
        return novaPopulace;
    }

    /**
     * Metoda zmutuje potomka tak ze v chromozomu nahodne zvoli gen kteremu prevrati hodnotu
     * @param chromozom - vektor stavu batohu
     * @return chromozom - upraveny vektor
     */
    public static int[] zmutuj(int[] chromozom){
        //vybereme random slozku genu kterou budeme mutovat
        Random random = new Random();
        //generujeme cislo od 0 do 5 (indexi vektoru, kde se nachazi predmety)
        int indexMutace = random.nextInt((pocetPredmetu-1) + 1);
        //zmutujeme
        chromozom[indexMutace] = (chromozom[indexMutace] == 0) ? 1 : 0;
        //vypocitame fitness fci
        chromozom[indexOhodnoceniChromozomu] = vypocitejCenu(chromozom);
        //vratime chromozom
        return chromozom;
    }
    /**
     * Metoda vybirajici rodice. K vybrani rodicu je pouzit algoritmus ruleta
     * @return index vybraneho rodice
     */
    public static int vyberRodice(int[][] populace){
        //spocteme sumu vsech finess funkci
        int suma = 0;
        for (int[] chromozom: populace){
           suma = suma + chromozom[indexOhodnoceniChromozomu];
        }
        //generace nahodneho cisla od 0 az S
        Random random = new Random();
        int r = random.nextInt(suma + 1);
        //projdeme znova populaci a pokud bude soucet fci mensi nez r vratime chromozom
        suma = 0;
        for (int i = 0; i < populace.length; i++){
            suma = suma + populace[i][indexOhodnoceniChromozomu];
            if(suma > r){ //pokud suma mensi nez r vratime index rodice
                return i;
            }
        }
        //pokud r neni mensi nez suma vratime uplne nahodneho rodice
        return random.nextInt(populace.length);
    }
    /**
     * Metoda zkrizi potomky, tak ze nejprve vybereme nahodne misto od ktereho budeme jednobodove krizit
     * @param rodic1 - prvni rodic
     * @param rodic2 - druhy rodic
     * @return potomci (pole obsahujici vektory predstavujici potomky)
     */
    public static int[][] zkrizRodice(int[] rodic1, int[] rodic2){
        int[] potomek1 = rodic1.clone();
        int[] potomek2 = rodic2.clone();
        int[][] potomci = new int[2][];
        Random random = new Random();
        //index od ktereho budeme krizit
        //generujeme cislo od 0 do 5 (indexi vektoru, kde se nachazi predmety)
        int indexKrizeni = random.nextInt((pocetPredmetu-1) + 1);
        //prekrizime, neboli od bodu krizeni dostane geny z druheho rodice
        for(int i = indexKrizeni; i < pocetPredmetu; i++){
            potomek1[i] = rodic2[i];
            potomek2[i] = rodic1[i];
        }
        //spocteme fitness fci
        potomek1[indexOhodnoceniChromozomu] = vypocitejCenu(potomek1);
        potomek2[indexOhodnoceniChromozomu] = vypocitejCenu(potomek2);
        potomci[0] = potomek1;
        potomci[1] = potomek2;
        //vratime potomky
        return potomci;
    }
    /**
     * Metoda reprezentuje fitness funkci
     * @param vektorStavuBatohu - reprezentuje predmety nachazejici se v batohu (1 nachazi, 0 nenachazi)
     */
    public static int vypocitejCenu(int[] vektorStavuBatohu){
        //pomocna pro cenu
        int cena = 0;
        //jestli splnujeme vahu batohu
        if(uneseBatohPredmety(vektorStavuBatohu) <= kapacitaBatohu){
            //jdeme pres vsechny predmety
            for(int i = 0; i < pocetPredmetu; i++){
                if(vektorStavuBatohu[i] == 1){//pokud 1 tak pricteme k celkove cene
                    cena = cena + predmety[i].getC();
                }
            }
        }
        //vratime cenu
        return cena;
    }
    /**
     * Metoda nacte data ze souboru
     * @throws IOException
     */
    public static void nactiDataZeSouboru() throws IOException {
        BufferedReader bf = new BufferedReader(new FileReader("cv6_vstup.txt"));
        String radka = bf.readLine();
        while(radka != null){
            //pokud se jedna o kpapacitu batohu
            if(radka.equals("kapacita batohu")){
                radka = bf.readLine();
                //nastavime kapaciut
                kapacitaBatohu = Integer.parseInt(radka);
                radka = bf.readLine();
            }
            //pokud se jedna o vlastnosti predmetu
            if(radka.equals("predmet;hmotnost;cena")){
                radka = bf.readLine();
                //pomocna promena pro ukladani predmetu do pole predmetu
                int pocet = 0;
                //vytvorime si zasobnik abychom soubor nemuseli prochazet dvakrat
                Stack<Predmet> s = new Stack<>();
                //jdeme pres vsechny predmety
                while(radka != null){
                    //oddelime podle ; a ulozime do pole stringu
                    String[] oddeleneCasti = radka.split(";");
                    //yytvorime predmet a vlozime ho do zasobniku
                    s.add(new Predmet(Integer.parseInt(oddeleneCasti[0]), Integer.parseInt(oddeleneCasti[1]), Integer.parseInt(oddeleneCasti[2])));
                    //navysime pocet
                    pocet++;
                    radka = bf.readLine();
                }
                //nastavime pocet predmetu
                pocetPredmetu = pocet;
                //spocitame si index na kterem se ve vektouru stavu batohu bude nachazet hodnota fitness fce
                indexOhodnoceniChromozomu = pocet;
                //vytvorime pole predmetu abychom na ne meli odkazy
                predmety = new Predmet[pocetPredmetu];
                //dokud zasobnik neni prazcny
                while (!s.isEmpty()){
                    pocet--;
                    //vlozime predmet do pole
                    predmety[pocet] = s.pop();
                }
            }
        }
    }
    /**
     * Metoda vrati vahu batohu.
     * @param vektorStavuBatohu - vektor urcujici predmety v batohu
     * @return vaha - celkova vaha predmetu
     */
    public static int uneseBatohPredmety(int[] vektorStavuBatohu){
        //pomocna pro hmotnost
        int vaha = 0;
        //jdeme pres vsechny pedmety
        for(int i = 0; i < pocetPredmetu; i++){
            //pokud se predmet v batohu vyskytuje tak pripocteme k celkove hmotnosti
            if(vektorStavuBatohu[i] == 1){
                vaha = vaha + predmety[i].getW();
            }
        }
        return vaha;
    }
    /**
     * Metoda vybere nejlepsiho jedince z predane populace
     * @param populace - predana populace
     * @return nejlepsi (int[]) - vektro stavu batohu s nejlepsi fitness funkci
     */
    public static int[] vyberNejlepsihoJedince(int[][] populace){
        //inicializace maximalni ceny
        int maxCena = 0;
        int[] nejlepsi = null;
        for (int[] chromozom: populace){
            //pokud batoh unese predmety
            //paklize max cena je mensi nez cena aktualniho jedince tak prenastavime max cenu a jedince
            if(maxCena < chromozom[indexOhodnoceniChromozomu]){
                maxCena = chromozom[indexOhodnoceniChromozomu];
                nejlepsi = chromozom;
            }

        }
        //vratime nejlepsiho
        return nejlepsi;
    }
    /**
     * Metoda udela kontrolni vypis jedince
     * @param nejlepsiJedinec
     */
    public static void vypisJedince(int[] nejlepsiJedinec){
        System.out.println("Do batohu byli vloženy předměty: ");
        for(int i = 0; i < nejlepsiJedinec.length; i++){
            if (nejlepsiJedinec[i] == 1){
                System.out.println(predmety[i].toString());
            }else if( i == indexOhodnoceniChromozomu ){
                System.out.println("Celkové ohodnocení je " + nejlepsiJedinec[i]);
                System.out.println("Celková váha baťohu je " + uneseBatohPredmety(nejlepsiJedinec));
            }
        }
    }

    /**
     * Metoda rekurzivne vygeneruje vsechny chromozomi.
     * @param velikostPopulace - velikost prvni populace
     * @param pocetGenu - neboli pocet predmetu
     * @return populace - int[] populace s vektory
     */
    public static int[][] vygenerujNahodnouPopulaci(int velikostPopulace, int pocetGenu) {
        int[][] populace = new int[velikostPopulace][pocetGenu];
        //pujdeme dokud nezaplnime populaci, vektory (chromozomi)
        for (int i = 0; i < velikostPopulace; i++) {
            //vytvorime chromozom a nahodne ho naplnime
            int[] chromozom = new int[pocetGenu+1];
            Random random = new Random();
            for (int j = 0; j < pocetGenu; j++) {
                // nahodne 0 nebo 1
                chromozom[j] = random.nextInt(2);
            }
            // Přidáme chromozom do populace
            populace[i] = chromozom;
        }
        return populace;
    }

}