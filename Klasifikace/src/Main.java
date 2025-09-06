import org.jfree.chart.*;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.title.LegendTitle;
import org.jfree.data.xy.DefaultXYDataset;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class Main {
    //list uchovavajici jednotlive body ve 2D prostoru
    public static ArrayList<Bod> body = new ArrayList<>();
    //list uchovavajici body ktere predstavuji pozici centroidu s nastavenim dane tridy
    public static ArrayList<Bod> centroidy = new ArrayList<>();
    public static void main(String[] args) throws IOException {
        //nacteme data ze souboru
        nactiDataZeSouboru();
        //nastavime trenovacim bodu indexy centroidu podle trid
        nastavTrenovaciBodyDoTrid();
        //pranastavime souradnice vsech centroidu tak ze zprumerujeme souradnice bodu
        prenastavSouradniceVsechCentroidu();
        //pridame nove body do trid podle nejblizsiho centroidu
        //nearestCentroid();
        //pridame body podle k nejblizsich sousedu
        kNearestNeighbour(1);

        zobrazGraf();
    }
    /**
     * Metoda priradi body do tridy dle k nejblizsich sousedu
     * @param k pocet nejblizsich sousedu
     */
    public static void kNearestNeighbour(int k){
        //pres vsechny body
        for(Bod bod: body){
            //pokud jde o testovaci bod
            if(bod.getTrida() == null){
                //list nejblizsich bodu k vkladanemu bodu
                ArrayList<Bod> listNejblizsichBodu  = najdiNejblizsihoSouseda(bod, k);
                //priradime bod do tridy podle nejvetsiho poctu bodu v jedne tride
                priradDoTridyDleMajoritnihoHlasovani(bod, listNejblizsichBodu);
            }
        }
    }
    /**
     * Meotda priradi vkladany bod do tridy dle nejvetsiho poctu bodu v dane tride v listu
     * @param bod vkladany bod
     * @param listNejblizsichBodu list obsahujici nejblizsi sousedy
     */
    public static void priradDoTridyDleMajoritnihoHlasovani(Bod bod, ArrayList<Bod> listNejblizsichBodu){
        //pomocne promene
        int pocet = 0;
        int pocetMax = 0;
        Bod aktualniSoused = null;
        Bod soused = null;
        //postupne projdeme vsechny tridy a napocitame jejich hlasy
        for(int i = 0; i < centroidy.size(); i++){
            //jdeme pres vsechny sousedy
            for(Bod b: listNejblizsichBodu){
                //pokud se shoduji tridy pridame pocet
                if(centroidy.get(i).getTrida().equals(b.getTrida())){
                    pocet++;
                    aktualniSoused = b;
                }
            }
            //zkontrolujeme a aktualizujeme maximalni pocet
            if(pocet > pocetMax){
                pocetMax = pocet;
                soused = aktualniSoused;
            }
            //nastavime pocet na nula pro dalsi smycku
            pocet = 0;
        }
        //pokud jsme vybrali tridu
        if(soused != null){
            //nastavime mu tridu
            bod.setTrida(soused.getTrida());
            //nastavime mu prislusny centroid
            bod.setIndexCentroidu(soused.getIndexCentroidu());
        }
    }
    /**
     * Metoda najde nejblizsi sousedy k vkladanemu bodu dle euklidovy metriky a
     * tyto body vlozi do listu a vrati ho
     * @param vkladany vkladany bod
     * @param pocetNejblizsich k pocet nejblizsich sousedu
     * @return list nejblizsich sousedu
     */
    public static ArrayList<Bod> najdiNejblizsihoSouseda(Bod vkladany, int pocetNejblizsich){
        //inicializace nejmensi vzdalenosti na infinity
        double nejmensiVzdalenost = Double.POSITIVE_INFINITY;
        ArrayList<Bod> listNejblizsichBodu = new ArrayList<>();
        Bod nejblizsiSoused = null;
        //nacteme do listu k nejblizsich bodu
        for(int i = 0; i < pocetNejblizsich; i++){
            //jde se pres vsechny body
            for(Bod b: body){
                //zkontrolujme jestli uz jsme bod vybrali
                if(!BylUzBodVybran(b, listNejblizsichBodu)){
                    //preskocime body ktere jeste nebyli prirazeny do trid
                    if(b.getTrida() != null){
                        //spocitame vzdalenost mezi body
                        double vzdalenost = spocitejVzdalenost(vkladany, b);
                        //pokud je vzdalenost mensi nez dosud nejmensi nalezena vzdalenost
                        if (vzdalenost < nejmensiVzdalenost){
                            //aktualizace
                            nejmensiVzdalenost = vzdalenost;
                            nejblizsiSoused = b;
                        }
                    }
                }
            }
            //aktualizace promene pro dalsi smycku
            nejmensiVzdalenost = Double.POSITIVE_INFINITY;
            //pridame bod do listu
            listNejblizsichBodu.add(nejblizsiSoused);
        }
        //vratime list
        return listNejblizsichBodu;
    }
    /**
     * Metoda zkontroluje jestli uz bod byl vybran do listu
     * @param bod predany bod
     * @param listNejblizsichBodu list obsahujici nejblizsi body
     * @return true pokud uz byl bod vybran, jinak false
     */
    public static boolean BylUzBodVybran(Bod bod, ArrayList<Bod> listNejblizsichBodu){
        if(listNejblizsichBodu != null){
            for(Bod b: listNejblizsichBodu){
                if(b.getX() == bod.getX() && b.getY() == bod.getY()){
                    return true;
                }
            }
        }
        return false;
    }
    /**
     * Metoda spocita euklidovskou vzdalenost mezi body
     * @param vkladany vkladany bod
     * @param cil -cilovy bod
     * @return double vzdalenost mezi body
     */
    public static double spocitejVzdalenost(Bod vkladany, Bod cil){
        double xSouradnice = vkladany.getX()-cil.getX();
        double ySouradnice = vkladany.getY()-cil.getY();
        //vratime vzdalenost
        return Math.sqrt((xSouradnice*xSouradnice) + (ySouradnice*ySouradnice));
    }
    /**
     * Metoda prida body do tridy dle nejblizsich centroidu
     */
    public static void nearestCentroid(){
        //pridame nove body do trid
        pridejBodyDoTridy();
    }
    /**
     * Metoda prida vsechny body ktere nejsou ve tridach pridane do trid.
     */
    public static void pridejBodyDoTridy(){
        //jdeme pres vsechny body
        for (Bod bod : body) {
            //pokud se nejedna o trenovaci bod nebo jeste nebyl prirazen
            if(bod.getTrida() == null){
                //pridame bod do tridy
                pridejBodDoTridy(bod);
                //znovu prenastavime souradnice centroidu pro pridani dalsich bodu

                //prenastavSouradniceVsechCentroidu();
            }
        }
    }
    /**
     * Metoda priradi bod b do tridy, tak ze si spocte vzdalenost k jednotlivim centroidum.
     * a vybere ten s nejkratsi vzdalenosti. Pro rozeznani se nastavi bodu atribut indexCentroidu na index pozadovaneho
     * centroidu v listu centroidu.
     * @param b predany bod, ktery priradime do shluku
     */
    public static void pridejBodDoTridy(Bod b){
        //inicializace pomocnych promenych
        double vzdalenostMin= Double.POSITIVE_INFINITY;
        double vzdalenost_x;
        double vzdalenost_y;
        double vzdalenost;
        //jdeme postupne pres vsechny centroidy
        for(int i = 0; i < centroidy.size(); i++){
            //dle euklidovo metriky zjistime vzdalenost
            vzdalenost_x = b.getX() - centroidy.get(i).getX();
            vzdalenost_y = b.getY() - centroidy.get(i).getY();
            vzdalenost = Math.sqrt((vzdalenost_x*vzdalenost_x) + (vzdalenost_y*vzdalenost_y));
            //aktualizace nejmensi vzdalenosti
            if(vzdalenostMin>vzdalenost){
                vzdalenostMin = vzdalenost;
                //nastavime bodu index centroidu
                b.setIndexCentroidu(i);
                //nastavime mu tridu
                b.setTrida(centroidy.get(i).getTrida());
            }
        }
    }
    /**
     * Metoda aktualizuje souradnice centroidu pomoci metody prenastavsouradniceCentroidu
     */
    public static void prenastavSouradniceVsechCentroidu(){
        //pro vsechny centroidy spocitame prumer a posuneme je
        for(int i = 0; i < centroidy.size(); i++){
            prenastavSouradniceCentroidu(centroidy.get(i), i);
        }
    }
    /**
     * Metoda prumerem aktualizuje pozici centroidu
     * @param c - centroid
     * @param index - index centroidu v listu
     */
    public static void prenastavSouradniceCentroidu(Bod c, int index){
        double soucetBoduX = 0;
        double soucetBoduY = 0;
        double pocetBoduVeShluku = 0;
        //jdeme pres vsechny body
        for (Bod bod : body) {
            //jestlize se bod nachazi ve shluku
            if(bod.getIndexCentroidu() == index){
                //pricteme x-ovou souradnici k celkovemu souctu
                soucetBoduX = soucetBoduX + bod.getX();
                //pricteme y-ovou souradnici k celkovemu souctu
                soucetBoduY = soucetBoduY + bod.getY();
                //zvysime pocet bodu
                pocetBoduVeShluku++;
            }
        }
        //vypocteme prumery
        double prumerX = soucetBoduX/pocetBoduVeShluku;
        double prumerY = soucetBoduY/pocetBoduVeShluku;
        //prenastavime souradnice centroidu
        c.setX(prumerX);
        c.setY(prumerY);
    }
    /**
     * Metoda zjisti pri nacitani souboru jestli se jedna o novou tridu ktera jeste nebyla zaznamenana
     * @param trida retezec udavajici popisek tridy
     * @return true pokud je trida nova, jinak false
     */
    public static boolean jeNovaTrida(String trida){
        //projdeme vsechny body v listu s centroidy
        for(Bod b: centroidy){
            //pokud uz trida existuje pak vratime false
            if (b.getTrida().equals(trida)){
                return false;
            }
        }
        return true;
    }
    /**
     * Metoda natavi jednotlivim trenovacim bodum index Centroidu (index v listu array list)
     */
    public static void nastavTrenovaciBodyDoTrid(){
        //jdeme pres vsechny body
        for(Bod b: body){
            //jdeme pres vsechny centroidy
            for(int i = 0; i < centroidy.size(); i++){
                //pokud se jedna o trenovaci bod
                if(b.getTrida()!= null){
                    //jestli se tridy bodu a centroidu rovnaji pak je priradime do stejneho shluku
                    if(centroidy.get(i).getTrida().equals(b.getTrida())){
                        //nastavime bodu index centroidu v listu centroidu
                        b.setIndexCentroidu(i);
                    }
                }

            }
        }
    }

    /**
     * Metoda nacte data ze souboru
     * @throws IOException
     */
    public static void nactiDataZeSouboru() throws IOException {
        BufferedReader bf = new BufferedReader(new FileReader("cv8_vstup.txt"));
        String radka = bf.readLine();
        while(radka != null){
            //pomocne promene
            Bod b;
            String[] rozdeleCasti;
            //pokud se maji nacitat body
            if(radka.equals("x;y;trida")){
                radka = bf.readLine();
                while (!radka.equals("test.x;test.y")){
                    //rozdelime podle ;
                    rozdeleCasti = radka.split(";");
                    //vytvorime bod ktery bude inicializacnim centroidem
                    b = new Bod(Double.parseDouble(rozdeleCasti[0]), Double.parseDouble(rozdeleCasti[1]));
                    b.setTrida(rozdeleCasti[2]);
                    if(jeNovaTrida(rozdeleCasti[2])){
                        //vybere bod jako centroid
                        centroidy.add(b);
                    }
                    //vlozime ho do listu
                    //vytvorime bod
                    b = new Bod(Double.parseDouble(rozdeleCasti[0]), Double.parseDouble(rozdeleCasti[1]));
                    b.setTrida(rozdeleCasti[2]);
                    body.add(b);
                    radka = bf.readLine();
                }
            }
            radka = bf.readLine();
            while (radka!=null){
                rozdeleCasti = radka.split(";");
                //vytvorime bod
                b = new Bod(Double.parseDouble(rozdeleCasti[0]), Double.parseDouble(rozdeleCasti[1]));
                body.add(b);
                radka = bf.readLine();
            }
        }
    }
    /**
     * Metoda zobrazi graf
     */
    public static void zobrazGraf(){
        JFrame win = new JFrame();
        win.setTitle("cv8 Filip Valtr, A22B0107P");

        ChartPanel panel = new ChartPanel(
                vytvorBodovyGraf(body, centroidy)
        );
        win.add(panel);

        win.pack();
        win.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        win.setLocationRelativeTo(null);
        win.setVisible(true);
    }

    /**
     * Metoda pripravy a vrati bodovy graf
     * @param body list bodu
     * @param centtroidy list centroidu
     * @return chart, bodovy graf
     */
    public static JFreeChart vytvorBodovyGraf(ArrayList<Bod> body, ArrayList<Bod> centtroidy){
        //jiz naimplementovany default category dataset
        DefaultXYDataset dataset = new DefaultXYDataset();
        //pomocny index pro vklad souradnic do pole XYseries
        int i = 0;
        //pole obsahujici retezce vsech trid
        String[] poleTrid = new String[centtroidy.size()];
        for(int k = 0; k < centtroidy.size(); k++){
           poleTrid[k] = centtroidy.get(k).getTrida();
        }
        //pomocna promena
        String pomSeries;
        //jdeme pres vsechny tridy
        for(int j = 0; j < poleTrid.length; j++){
            //pro tridu zalozime pole
            double[][] XYseries = new double[2][centtroidy.size()+body.size()];
            //definujeme klic ktery bude odpovidat tride
            pomSeries = poleTrid[j];
            //jdeme pres vsechny body
            for(Bod b: body){
                //pokud se tridy rovanji pak priradime do pole a zvysime index
                if(b.getTrida().equals(poleTrid[j])){
                    XYseries[0][i] = b.getX();
                    XYseries[1][i] = b.getY();
                    i++;
                }
            }
            //zkratime pole o prvky ktere odpovidali bodu ktere nepatrili do prislusne tridy
            double[][] XYseriesZkraceny = new double[2][i];
            for(int k = 0; k < i; k++){
                XYseriesZkraceny[0][k] = XYseries[0][k];
                XYseriesZkraceny[1][k] = XYseries[1][k];
            }
            //vlozime pole do datasetu pod klicem tridy
            dataset.addSeries(pomSeries, XYseriesZkraceny);
            //nastavime index 0 pro dalsi smycku
            i = 0;
        }
        //pripravime a naplnime pole pro zobrazeni pozic centroidu
        double[][] XYseriesCentorid = new double[2][centtroidy.size()];
        for(Bod b: centtroidy){
                XYseriesCentorid[0][i] = b.getX();
                XYseriesCentorid[1][i] = b.getY();
                i++;
        }
        dataset.addSeries("centroidy", XYseriesCentorid);

        //vyber bodoveho grafu
        JFreeChart chart = ChartFactory.createScatterPlot("Rozdělení bodů do tříd",
                                                                          "X",
                                                                          "Y",
                                                                              dataset);
        // ziskani plotu grafu
        XYPlot plot = (XYPlot) chart.getPlot();

        // Mapa pro ukladani barev pro jednotlive tridy
        Map<String, Color> colors = new HashMap<>();
        colors.put("a", Color.CYAN);
        colors.put("b", Color.GREEN);
        colors.put("c", Color.YELLOW);
        colors.put("centroidy", Color.RED);

        // Nastaveni barev bodu podel jednotlivych trid
        //jdeme pres vsechny serie
        for (int series = 0; series < dataset.getSeriesCount(); series++) {
            //promena urcujici klic v mape colors
            String trida;
            if(series == dataset.getSeriesCount()-1){
                trida = "centroidy";
            }else{
                trida = poleTrid[series];
            }
            //ziskani barvy
            Color barva = colors.get(trida);
            //nastaveni barvy pro dannou serii
            plot.getRenderer().setSeriesPaint(series, barva);
        }
    //vratime graf
    return chart;
    }
}