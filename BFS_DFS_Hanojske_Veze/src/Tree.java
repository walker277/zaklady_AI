import java.text.Format;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;
public class Tree {
    //koren stromu
    Uzel koren;
    //aktualni uzel, se kterym se pracuje
    Uzel uzel;
    //pradstavuje jake kotouce se na tyci nachazi 0 je nejvetsi 1 je stredni 2 je nejmensi, pokud true tak se kotouc nachazi, jinak false
    boolean[] A = new boolean[3];
    //pradstavuje jake kotouce se na tyci nachazi 0 je nejvetsi 1 je stredni 2 je nejmensi, pokud true tak se kotouc nachazi, jinak false
    boolean[] B = new boolean[3];
    //pradstavuje jake kotouce se na tyci nachazi 0 je nejvetsi 1 je stredni 2 je nejmensi pokud, true tak se kotouc nachazi, jinak false
    boolean[] C = new boolean[3];
    public Tree(){
        //inicializace stavu kotoucu
        for (int i = 0; i < A.length; i++){
            A[i] = true;
            B[i] = false;
            C[i] = false;
        }
        //vytvoreni koren pocatecniho stavu hry
        koren = new Uzel();
        boolean[][] stav = new boolean[3][];
        //ziskame stav hanojskych vezi z poli A,B,C ty ulozime do noveho pole a to nastavime jako data korenu
        stav = nakopirujStav();
        koren.data = stav;
        uzel = koren;
    }
    public void BFS(){
        //vytvorime frontu
        Queue<Uzel> fronta = new LinkedList<>();
        //pridame uzel do fronty
        fronta.add(uzel);
        //dokud fronta neni prazdna tak odebereme prvek z fronty a pridame do ni jeho potomky
        while(!fronta.isEmpty()){
            //ziskame uzel a odeberem ho z fronty
            uzel = fronta.remove();
            //pokud jsme dosli do konecneho stavu
            if(nastalKonecnyStav(uzel.data)){
                //zalozime zasobnik pro vypis
                Stack<String> zasobnik = new Stack<>();
                zasobnik.add(vypisStav(uzel.data));
                //dokud rodic existuje tak se ve strome posouvame az ke korenu
                while(uzel.rodic != null){
                    //posuneme se na rodice
                    uzel = uzel.rodic;
                    //jeho stav pridame do zasobniku
                    zasobnik.add(vypisStav(uzel.data));
                }
                //vypiseme jak jsme dosli k reseni
                while (!zasobnik.isEmpty()){
                    System.out.println(zasobnik.pop());
                }
                break;
            }
            //prenastavime stav tyci na stav tyci zpracovavaneho uzlu
            setTyce(uzel.data);
            //vytvorime potomka
            uzel.levyPotomek = new Uzel();
            //pridame odkaz na rodice
            uzel.levyPotomek.rodic = uzel;
            //vygenerujeme platny tah a ten ulozime do dat potomku
            uzel.levyPotomek.data = provedKrok(false);
            //pokud nelze tahnout at uz z duvodu nevalidnich tahu nebo bychom uz tah opakovali tak nastavime potomka na null
            if(uzel.levyPotomek.data == null){
                uzel.levyPotomek = null;
            }else{//pridame potomka do fronty
                fronta.add(uzel.levyPotomek);
            }
            //to same akorat pro praveho potomka
            setTyce(uzel.data);
            uzel.pravyPotomek = new Uzel();
            uzel.pravyPotomek.rodic = uzel;
            uzel.pravyPotomek.data = provedKrok(true);
            if(uzel.pravyPotomek.data == null){
                uzel.pravyPotomek = null;
            }else{
                fronta.add(uzel.pravyPotomek);
            }
        }
    }

    public void DFS(){
        //pouzijeme zasobnik
        Stack<Uzel> zasobnik = new Stack<>();
        //pridame uzel do zasobniku
        zasobnik.add(uzel);
        //dokud neni zasobnik prazdny popneme uzel ze zasobniku a vlozime do zasobniku jeho potomky
        while(!zasobnik.isEmpty()){
            uzel = zasobnik.pop();
            //pokud nastal konecny scenar tak vypiseme opet pomoci zasobniku jako u bfs
            if(nastalKonecnyStav(uzel.data)){
                Stack<String> zasobnik2 = new Stack<>();
                zasobnik2.add(vypisStav(uzel.data));
                while(uzel.rodic != null){
                    uzel = uzel.rodic;
                    zasobnik2.add(vypisStav(uzel.data));
                }
                while (!zasobnik2.isEmpty()){
                    System.out.println(zasobnik2.pop());
                }
                break;
            }
            //prenastavime stav tyci na stav tyci zpracovavaneho uzlu
            setTyce(uzel.data);
            //vytvorime potomka
            uzel.levyPotomek = new Uzel();
            //predame odkaz na rodice
            uzel.levyPotomek.rodic = uzel;
            //vygenerujeme platny tah a ten ulozime do dat potomku
            uzel.levyPotomek.data = provedKrok(false);
            //pokud nelze tahnout at uz z duvodu nevalidnich tahu nebo bychom uz tah opakovali tak nastavime potomka na null
            if(uzel.levyPotomek.data == null){
                uzel.levyPotomek = null;
            }else{
                zasobnik.add(uzel.levyPotomek);
            }
            //to same pro druheho potomka
            setTyce(uzel.data);
            uzel.pravyPotomek = new Uzel();
            uzel.pravyPotomek.rodic = uzel;
            uzel.pravyPotomek.data = provedKrok(true);
            if(uzel.pravyPotomek.data == null){
                uzel.pravyPotomek = null;
            }else{
                zasobnik.add(uzel.pravyPotomek);
            }

        }
    }
    /**
     * Metoda vrati stav hanojskych poli po provedeni tahu, pokud bychom tah opakovali vrati null.
     * @param levy - boolean rozlisujici jestli se jedna o leveho potomka. Slouzi k otestovani jestli jsme neudelali tah stejny jako v bratrovi
     * @return boolean[][] stavhry
     */
    public boolean[][] provedKrok(boolean levy){
            boolean[][] stav;
            //pomocne promene pro zjisteni jestli uz jsme s kotoucem tahli ale tah nebyl validni
            boolean maly = false;
            boolean stredni = false;
            boolean velky = false;
            //zkusime presunout kazdy kotouc
           for( int i = 0; i < A.length; i++){
               //vybereme index nejmensiho hratelneho kotouce
               int indexKotouce = vyberNejmensiHratelnyKotouc(maly, stredni, velky);
               //zjisitime na jake tyci se nachazi
               String zdrojovaTyc = ziskejTycKotouce(indexKotouce);
               //zjistime na jake tyce ho muze presunout
               String[] cilovaTyc = ziskejCiloveTyce(zdrojovaTyc);
               //s kazdym koutoucem muzeme udelat maximalne 2 tahy
               for(int j = 0; j < 2; j++){
                   //udelame presun v metode zajisti jestli kotouc vubec dokazeme presunout
                   String presun = udelejPresun(zdrojovaTyc, cilovaTyc[j], indexKotouce);
                   //presun je nevalidni a tak se posuneme nad dalsi tah
                   if(presun == null){
                       continue;
                   }
                   //stav hry ulozime do promene
                   stav = nakopirujStav();
                   //otestujeme jestli uz jsme krok neudelali drive
                   if (otestujJestliUzJsmeKrokUdelali(stav, /*stavPrvihoPotomka,*/ levy)) {
                       //krok jsme udelali drive a musime kotouc vratit na puvodni misto
                       udelejPresun(cilovaTyc[j], zdrojovaTyc, indexKotouce);
                       continue;
                   }
                   //udelali jsme validni presun a muzeme vratit stav hry
                   return stav;
               }
               //nastaveni pomocnych promenych pro vybrani dalsiho kotouce
               if(indexKotouce == 2){
                   maly = true;
               } else if (indexKotouce == 1) {
                   stredni = true;
               } else {
                   velky = true;
               }
           }
           return null;
    }

    /**
     * Metoda vybira postupne od nejmensiho po nejvetsi kotouc. Pro zkouseni tahu
     * @param maly - boolean zjistujici jestli uz jsme s kotoucem tahly (tahy vsak byli nevalidni)
     * @param stredni - boolean zjistujici jestli uz jsme s kotoucem tahly (tahy vsak byli nevalidni)
     * @param velky - boolean zjistujici jestli uz jsme s kotoucem tahly  (tahy vsak byli nevalidni)
     * @return int - index vybraneho kotouce
     */
    public int vyberNejmensiHratelnyKotouc(boolean maly, boolean stredni, boolean velky){
        boolean[][] pole = new boolean[3][];
        pole[0] = A;
        pole[1] = B;
        pole[2] = C;
        for (int i = pole.length-1; i >= 0; i--){
            for (int j = pole.length-1; j >= 0; j--) {
                if (!maly && j == 2 ){
                    if (pole[i][j]) {
                        return j;
                    }
                }else if(!stredni && j == 1){
                    if (pole[i][j]) {
                        return j;
                    }
                }else if(!velky && j == 0){
                    if (pole[i][j]) {
                        return j;
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Metoda ziska tyc na zaklade stringu
     * @param tyc - string oznacujici tyc
     * @return boolean[] - tyc
     */
    public boolean[] ziskejTyc(String tyc){
        if( tyc.equals("A")){
            return A;
        }else if(tyc.equals("B")){
            return B;
        }else{
            return C;
        }
    }

    /**
     * Metoda zkontroluje jestli je presun validni, pokud ano udela presun, pokud ne vrati null
     * @param zdrojova - string zdrojove tyce
     * @param cilova - string cilove tyce
     * @param indexKotouce - index presouvaneho kotouce
     * @return string/null - null oznacuje ze neni tah validni, jinak vrati vypis o presunu
     */
    public String udelejPresun(String zdrojova, String cilova, int indexKotouce){
        if(jePresunutiValidni(ziskejTyc(zdrojova), ziskejTyc(cilova), indexKotouce)){
            prenastavStavTyce(zdrojova, indexKotouce, false);
            prenastavStavTyce(cilova, indexKotouce, true);
        }else{
            return null;
        }
        return "přesun: " + ziskejJmenoKotouce(indexKotouce) + "disk z tyče " + zdrojova + "na tyč " + cilova;
    }

    /**
     * Metoda prenastavi u tyci booleanove promene urcujici vyskyt kotouce
     * @param tyc - upravovana tyc
     * @param indexKotouce int - index presouvaneho kotouce
     * @param stav - stav vyskytu kotouce, tru vyskytuje se na tyci, false neni na tyci
     */
    public void prenastavStavTyce(String tyc, int indexKotouce, boolean stav){
        if(tyc.equals("A")){
            A[indexKotouce] = stav;
        }else if(tyc.equals("B")){
            B[indexKotouce] = stav;
        }else{
            C[indexKotouce] = stav;
        }
    }

    /**
     * Metoda ziska jmeno kotouce pro informativni vypis
     * @param indexKotouce int - index presouvaneho kotouce
     * @return - nazev kotouce
     */
    public String ziskejJmenoKotouce(int indexKotouce){
        if(indexKotouce == 2){
            return "malý";
        }else if(indexKotouce == 1){
            return "střední";
        }else{
            return "velký";
        }
    }

    /**
     * Metoda ziska vsechny jmena kotoucu na tyci. Prvni kotouc se nachazi nejvice ve spodu
     * @param pole - tyc
     * @return string vypis kotoucu nachazejicich se na tyci
     */
    public String ziskejKotouce(boolean[] pole){
        StringBuilder kotouce = new StringBuilder();
        for(int i = 0; i < pole.length; i++){
            if(pole[i]){
                kotouce.append(" ").append(ziskejJmenoKotouce(i));
            }
        }
        return kotouce.toString();
    }

    /**
     * Metoda dela informativni vypis o stavu hry
     * @param tyce - tyc
     * @return string popisujici rozmisteni jednotlivych kotoucu na tycich
     */
    public String vypisStav(boolean[][] tyce){
        return "stav: tyč A:"+ ziskejKotouce(tyce[0]) + " B:" + ziskejKotouce(tyce[1]) + " C:"+ ziskejKotouce(tyce[2]);
    }

    /**
     * Metoda otestuje jestli jsme nahodou uz krok neudelali, pokud ano vrati true, jinak false
     * @param stav - aktualni stav hry
     * @param levy - boolean oznacujici jestli se jedna o leveho nebo praveho potomka
     * @return boolean
     */
    public boolean otestujJestliUzJsmeKrokUdelali(boolean[][] stav, boolean levy){
        //ulozime si aktualni zpracovavany uzel jelikoz pujdem ve stromu zpetne ke korenu
        Uzel aktualniUzel = uzel;
        //jdeme dokud mame rodice
        while(uzel != null){
            //otesutjeme stavy
            if(jsouStavyStejne(uzel.data, stav)){
                uzel = aktualniUzel;
                return true;
            }
            //otestujeme stav bratra
            if(levy){
                if(uzel.levyPotomek != null){
                    uzel = uzel.levyPotomek;
                    if(jsouStavyStejne(uzel.data, stav)){
                        uzel = aktualniUzel;
                        return true;
                    }
                    uzel = uzel.rodic;
                }
            }else{
                if(uzel.pravyPotomek != null){
                    uzel = uzel.pravyPotomek;
                    if(jsouStavyStejne(uzel.data, stav)){
                        uzel = aktualniUzel;
                        return true;
                    }
                    uzel = uzel.rodic;
                }
            }
            uzel = uzel.rodic;
        }

        uzel = aktualniUzel;
        return false;
    }

    /**
     * Metoda vrati true pokud jsou stavy stejne, jinak false
     * @param stavUzlu - stav hry v konkretnim uzlu
     * @param aktualniStav - aktualni stav hry
     * @return boolean
     */
    public static boolean jsouStavyStejne(boolean[][] stavUzlu, boolean[][] aktualniStav){
        for (int i = 0; i < stavUzlu.length; i++){
            for(int j = 0; j < stavUzlu[i].length; j++){
                if(stavUzlu[i][j] != aktualniStav[i][j]){
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Metoda vrati true pokud je presunuti validni. To znamena ze se vetsi kotouc nepresune na mensi
     * a ze nepresouvame kotouc ktery se nachazi pod jinym kotoucem
     * @param zdrojova - zdrojova tyc
     * @param cilova - cilova tyc
     * @param indexKotouce - index presouvaneho kotouce
     * @return boolean
     */
    public boolean jePresunutiValidni( boolean[] zdrojova, boolean[] cilova, int indexKotouce){
        for(int i = 0; i < zdrojova.length; i++){
            //otestujeme jestli disk ktery chceme presouvat neni pod nejakym jinym
            if(zdrojova[i] && i > indexKotouce){
                return false;
            }
            //otestujeme jestli na tyc na kterou budeme kotouc presouvat neni mensi kotouc
            if(cilova[i] && i > indexKotouce){
                return false;
            }
        }
        return true;
    }

    /**
     * Metoda ziska tyc kotouce
     * @param indexKotouce (int) - index kotouce
     * @return string - oznacujici tyc
     */
    public String ziskejTycKotouce(int indexKotouce){

        if(obsahujeTycKotouc(A, indexKotouce)){
            return "A";
        } else if (obsahujeTycKotouc(B, indexKotouce)) {
            return "B";
        }else{
            return "C";
        }
    }

    /**
     * Metoda zjisti jestli tyc obsahuje kotouc
     * @param tyc - boolean[] tyc
     * @param indexKotouce - index kotouce
     * @return true pokdu ano, jinak ne
     */
    public boolean obsahujeTycKotouc(boolean[] tyc, int indexKotouce){
        for(int i = 0; i < tyc.length; i++){
            if(tyc[i] && i == indexKotouce){
                return true;
            }
        }
        return false;
    }

    /**
     * Metoda ziska tyce na ktere by se mohl kotouc presunot a tyto tyce vrati
     * @param zdrojovaTyc - tyc na ktere se nachazi presouvany kotouc
     * @return String[] - nazvy cilovyhc tyci
     */
    public  String[] ziskejCiloveTyce(String zdrojovaTyc){
        String[] tyce = new String[2];
        if(zdrojovaTyc.equals("A")){
            tyce[0] = "B";
            tyce[1] = "C";
        } else if (zdrojovaTyc.equals("B")){
            tyce[0] = "A";
            tyce[1] = "C";
        }
        else{
            tyce[0] = "A";
            tyce[1] = "B";
        }
        return tyce;
    }

    /**
     * Metoda otestuje jestli nastal konecny stav. to znamena ze vsechny kotouce jsou na tyci C
     * @param stav - stav Hry
     * @return boolean true pokud ano, jinak ne
     */
    public boolean nastalKonecnyStav(boolean[][] stav){
        for (int i = 0; i < 3; i++){
            if(stav[2][i] == false){
                return false;
            }
        }
        return true;
    }

    /**
     * Metoda vytvori nove pole pro stav hry a nakopiruje do nej stav koutoucu na tycich v aktualnim stavu
     * @return stav hry
     */
    public boolean[][] nakopirujStav(){
        boolean[][] stavHry = new boolean[3][3];
        stavHry = zkopirujStavTyce(stavHry, A, 0);
        stavHry = zkopirujStavTyce(stavHry, B, 1);
        stavHry = zkopirujStavTyce(stavHry, C, 2);
        return stavHry;
    }

    /**
     * Metoda zkopiruje stav tyce do stavu hry a to vrati
     * @param stavHry - predany stav hry
     * @param tyc - predana tyc
     * @param IndexTyce index tyce v poli poli stavu hry
     * @return boolean - stavHry
     */
    public boolean[][] zkopirujStavTyce(boolean[][] stavHry, boolean[] tyc, int IndexTyce ){
        for(int j = 0; j < A.length; j++){
            stavHry[IndexTyce][j] = tyc[j];
        }
        return stavHry;
    }

    /**
     * Metoda nastavi aktualni stav hry stavem hry v konkretnim uzlu
     * @param stavHryVUzlu boolean[][] stav hry v uzlu
     */
    public void setTyce(boolean[][] stavHryVUzlu){
        for (int i = 0; i < stavHryVUzlu.length; i++){
            for (int j = 0; j< stavHryVUzlu[i].length; j++){
                if(i == 0){
                    A[j] = stavHryVUzlu[i][j];
                } else if (i == 1) {
                    B[j] = stavHryVUzlu[i][j];
                }else{
                    C[j] = stavHryVUzlu[i][j];
                }
            }
        }
    }


}
