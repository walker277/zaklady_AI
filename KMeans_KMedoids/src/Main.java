import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class Main {
    //list uchovavajici jednotlive body ve 2D prostoru
    public static ArrayList<Bod> body = new ArrayList<>();
    //list uchovavajici body ktere predstavuji v k-means centroidy a v k-medoids medoidy
    public static ArrayList<Bod> centroidy = new ArrayList<>();

    public static void main(String[] args) throws IOException {
    //nacteme data ze souboru
    nactiDataZeSouboru();
    //provedKMeans();
    provedKMedoids();
    //vyborazi bodovy graf
    zobrazGraf();
    }
    /**
     * Metdoa provede k-means algoritmus. Nejdrive si ulozi stav aktualnich centroidu. Dale prida body do shluku.
     * Nasledne prenastavi souradnice centroidu pomoci prumeru. To vse opakuje dokud se centroidy posouvaji.
     */
    public static void provedKMeans(){
        ArrayList<Bod> predchoziCentroidy;
        //dokud se centroidy posouvaji
        do {
            //ulozime si stav aktualnich centroidu
            predchoziCentroidy = ulozPredchoziCentroidy();
            //pridame body do shluku
            pridejBodyDoShluku();
            //prenastavime souradnice shluku pomoci prumeru
            prenastavSouradniceVsechCentroidu();
        } while (bylNejakyCentroidPosunut(predchoziCentroidy));
    }
    /**
     * Metoda provede k-medoids algoritmus. Nejdrive vypocte celkovou sumu (suma vzdalenosti z kazdeho bodu k nejblizsimu medoidu).
     * Nasledne nahodne vymeni medoid s nahodne vybranym a pokud je celkova suma mensi nez ta predchozi tak vyber ponecha, pokud ne,
     * tak vymenu medoidu zpetne vrati. To cele opakuje dokud se medoidy meni
     */
    public static void provedKMedoids(){
        //inicializujeme vstupni medoidy ze souboru do listu centroidy
        inicializujMedoidy();
        //pridame body do shluku
        pridejBodyDoShluku();
        //vypocitame celkovou sumu (suma vzdalenosti z kazdeho bodu k nejblizsimu medoidu)
        double suma = vypocitejSumuMinVzdalenostiOdMedoidu();

        for (int j = 0; j < 100; j++) {
            //jdeme pres vsechny centroidy
            for (int i = 0; i < centroidy.size(); i++) {
                //ulozime si index bodu v listu bodu, ktery je medoidem a ktery budeme vymenovat
                int indexMedoidu = centroidy.get(i).getIndexMedoidu();
                //vybereme nahodne novy medoid a ziskame celkovou sumu
                double sumaSNovymMedoidem = vyberMedoidy(i);
                if (sumaSNovymMedoidem < suma) { //pokud je nova suma mensi, tak novy medoid je lepsi aktualizujeme sumu
                    //aktualizace sumy
                    suma = sumaSNovymMedoidem;
                } else {//zrusime prohoznei medoidu. Pokud je nova cena vyssi, nastavime puvodni stav
                    vratVyberMedoidu(i, indexMedoidu);
                }
            }

        }
    }
    /**
     * Metoda vrati vymenu medoidu, jelikoz celkova suma noveho medoidu byla vetsi.
     * @param index index pod kterym se v listu centroidu nachazi aktualni medoid
     * @param puvodniIndexMedoidu - index pod kterym se v listu bodu nachazi predchozi medoid
     */
    public static void vratVyberMedoidu(int index, int puvodniIndexMedoidu){
        //aktualni bod uz nenin medoid
        centroidy.get(index).setIndexMedoidu(-1);
        //vratime vyber na puvodni medoid
        centroidy.set(index, body.get(puvodniIndexMedoidu));
        //nastavime ze je medoidem
        body.get(puvodniIndexMedoidu).setIndexMedoidu(puvodniIndexMedoidu);
        // Priradime body do shluku
        pridejBodyDoShluku();
    }
    /**
     * Metoda na zaklade dat ze souboru najde body jakozto inicializacni medoidy a vlozi je do listu centroidu.
     */
    public static void inicializujMedoidy(){
        for (int j = 0; j < centroidy.size(); j++) {
            for (int i = 0; i < body.size(); i++) {
                if(body.get(i).getX() == centroidy.get(j).getX() && body.get(i).getY() == centroidy.get(j).getY() ){
                    centroidy.set(j, body.get(i));
                    centroidy.get(j).setIndexMedoidu(i);
                }
            }
        }
    }
    /**
     * Metoda vybere a nastavi novy medoid a vrati celkovou sumu. Nejdrive vybere random bod z listu bodu, ktery neni medoidem.
     * Tento bod vymeni s medoidem ,ktery se nachazi na indexZahozeneho v listu centroidy (list medoidu v pripade k-means).
     * @param indexZahozeneho index na kterem se v listu centroidu (list medoidu v pripade k-means) nachazi vymenovany medoid
     * @return double - celkova suma (suma vzdalenosti z kazdeho bodu k nejblizsimu medoidu)
     */
    public static double vyberMedoidy(int indexZahozeneho){
        //vygenerujeme index od 0 až do body.size-1
        Random indexNovehoMedoidu = new Random();
        int indexNoveho = indexNovehoMedoidu.nextInt(body.size());
        //pokud jsme vybrali jako novy medoid bod ktery uz medoidem je tak vygenerujeme dalsi
        while(body.get(indexNoveho).getIndexMedoidu() != -1){
            indexNoveho = indexNovehoMedoidu.nextInt(body.size());
        }
        //nastavime ze bod uz neni medoidem
        centroidy.get(indexZahozeneho).setIndexMedoidu(-1);
        //nastavime ze bod predstavujici novy nadchazejici medoid je medoidem
        body.get(indexNoveho).setIndexMedoidu(indexNoveho);
        //prenastavime medoid v listu
        centroidy.set(indexZahozeneho, body.get(indexNoveho));
        //aktualizujeme body k jakym medoidum do shluku patri
        pridejBodyDoShluku();
        //vratime sumu s indexem noveho bodu
        return vypocitejSumuMinVzdalenostiOdMedoidu();
    }
    /**
     * Metoda vypocita celkovou sumu, ktera se rovna souctu vzdalenosti z kazdeho bodu k nejblizsimu medoidu.
     * @return double - celkova suma
     */
    public static double vypocitejSumuMinVzdalenostiOdMedoidu(){
        //incializace pomocnych promenych
        double suma = 0;
        double vzdalenost_x = 0;
        double vzdalenost_y = 0;
        double vzdalenost = 0;
        //jdeme pres vsechny body
        for(Bod b: body){
            //jdeme pres vsechny medoidy
            for(int i = 0; i <= centroidy.size(); i++){
                //pokud je bod ve shluku s danym medoidem
                if(b.getIndexCentroidu() == i){
                    //spocteme euklidovskou metriku mezi medoidem a bodem
                    vzdalenost_x = b.getX() - centroidy.get(i).getX();
                    vzdalenost_y = b.getY() - centroidy.get(i).getY();
                    vzdalenost = Math.sqrt((vzdalenost_x*vzdalenost_x) + (vzdalenost_y*vzdalenost_y));
                    //updatujeme sumu
                    suma = suma + vzdalenost;
                }
            }
        }
        return suma;
    }
    /**
     * Metoda vrati true pokud nejaky centroid zmenil svoji pozici od predchoziho pruchodu
     * @return boolean - true pokud byl nejaky posunut, jinak false
     */
    public static boolean bylNejakyCentroidPosunut(ArrayList<Bod> predchoziCentroidy){
        //jdeme pres vsechny centroidy
        for(int i = 0; i < centroidy.size(); i++){
            //pokud se zmenila souradnice nejakeho centroidu tak vratime true, jinak false
            if(centroidy.get(i).getX() != predchoziCentroidy.get(i).getX() ||
               centroidy.get(i).getY() != predchoziCentroidy.get(i).getY()  ){
                return true;
            }
        }
        return false;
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
     * Metoda prida vsechny body do shluku pomoci metody pridejBodDoShluku.
     */
    public static void pridejBodyDoShluku(){
        //jdeme pres vsechny body
        for (Bod bod : body) {
            pridejBodDoShluku(bod);
        }
    }
    /**
     * Metoda priradi bod b do shluku, tak ze si spocte vzdalenost k jednotlivim centroidum (u k-medoids k medoidum).
     * a vybere ten s nejkratsi vzdalenosti. Pro rozeznani se nastavi bodu atribut indexCentroidu na index pozadovaneho
     * centroidu (medoidu) v listu centroidu.
     * @param b predany bod, ktery priradime do shluku
     */
    public static void pridejBodDoShluku(Bod b){
        //inicializace pomocnych promenych
        double vzdalenostMin= Double.POSITIVE_INFINITY;
        double vzdalenost_x;
        double vzdalenost_y;
        double vzdalenost;
        //jdeme postupne pres vsechny centroidy (medoidy)
        for(int i = 0; i < centroidy.size(); i++){
            //dle euklidovo metriky zjistime vzdalenost
            vzdalenost_x = b.getX() - centroidy.get(i).getX();
            vzdalenost_y = b.getY() - centroidy.get(i).getY();
            vzdalenost = Math.sqrt((vzdalenost_x*vzdalenost_x) + (vzdalenost_y*vzdalenost_y));
            //aktualizace nejmensi vzdalenosti
            if(vzdalenostMin>vzdalenost){
                vzdalenostMin = vzdalenost;
                //nastavime bodu index centroidu predastavujic shluk
                b.setIndexCentroidu(i);
            }
        }
    }
    /**
     * Metoda nacte data ze souboru
     * @throws IOException
     */
    public static void nactiDataZeSouboru() throws IOException {
        BufferedReader bf = new BufferedReader(new FileReader("cv7_vstup.txt"));
        String radka = bf.readLine();
        while(radka != null){
            //pomocne promene
            Bod b;
            String[] rozdeleCasti;
            //pokud se maji nacitat body
            if(radka.equals("x;y")){
                radka = bf.readLine();
                while (!radka.equals("init.x;init.y")){
                    //rozdelime podle ;
                    rozdeleCasti = radka.split(";");
                    //vytvorime bod
                    b = new Bod(Double.parseDouble(rozdeleCasti[0]), Double.parseDouble(rozdeleCasti[1]));
                    //vlozime ho do listu
                    body.add(b);
                    radka = bf.readLine();
                }
            }
            radka = bf.readLine();
            while (radka!=null){
                rozdeleCasti = radka.split(";");
                //vytvorime bod
                b = new Bod(Double.parseDouble(rozdeleCasti[0]), Double.parseDouble(rozdeleCasti[1]));
                centroidy.add(b);
                radka = bf.readLine();
            }
        }
    }
    /**
     * Metoda ulozi predchozi centroidy, tak ze vytvori novy list s novymi body, ktere se pozdeji budou porovnavat
     * @return ArrayList<Bod> - list obsahujici stav predeslych centroidu
     */
    public static ArrayList<Bod> ulozPredchoziCentroidy(){
        Bod b;
        ArrayList<Bod> predesleCentroidy = new ArrayList<>();
        for(Bod centroid: centroidy){
           b = new Bod(centroid.getX(), centroid.getY());
           predesleCentroidy.add(b);
        }
        return predesleCentroidy;
    }
    /**
     * Metoda zobrazi bodovy graf. Kde zobrazi body predstavujici centroidy (medoidy) a
     * nasledne body obarvene podle toho do jakeho shluku patri.
     */
    public static void zobrazGraf(){
        // vytvoreni datasetu
        XYSeriesCollection dataset = new XYSeriesCollection();

        // vytvoreni serie pro centroidy (medoidy)
        XYSeries centroidySeries = new XYSeries("Centroidy (pokud k-medoids -> Medoidy)");
        for (Bod bod : centroidy) {
            centroidySeries.add(bod.getX(), bod.getY());
        }
        //pridame serie centroidu do datasetu
        dataset.addSeries(centroidySeries);

        // Vytvoreni serie pro kazdy shluk bodu
        List<XYSeries> shlukySeries = new ArrayList<>();
        //jdeme pres vsechny centroidy (medoidy)
        for (int i = 0; i < centroidy.size(); i++) {
            XYSeries shlukSeries = new XYSeries("Shluk " + i);
            shlukySeries.add(shlukSeries);
            dataset.addSeries(shlukSeries);
        }

        //pridame body do shluku na zaklade atributu indexCentroidu (medoidu)
        for (Bod bod : body) {
            int indexShluku = bod.getIndexCentroidu();
            double x = bod.getX();
            double y = bod.getY();
            shlukySeries.get(indexShluku).add(x, y);
        }

        //vytvorime bodovy graf
        JFreeChart chart = ChartFactory.createScatterPlot(
                "Bodový graf",
                "X",
                "Y",
                dataset
        );

        // Nastavime rozsah os v grafu, tak ze vybereme maximalni bod a zvetsime ho o jedna
        chart.getXYPlot().getDomainAxis().setRange(0, getMaxX() + 1);
        chart.getXYPlot().getRangeAxis().setRange(0, getMaxY() + 1);

        //vytvorime panel grafu
        ChartPanel chartPanel = new ChartPanel(chart);

        // vytvorime okno pro vyobrazeni grafu
        JFrame frame = new JFrame("Bodový graf");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(chartPanel, BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);
    }
    /**
     * Metoda ziska maximalni x-ovou soradnici z listu bodu a centroidu (medoidu)
     * @return double maximalni x-ova souradnice
     */
    public static double getMaxX() {
        double maxX = Double.NEGATIVE_INFINITY;
        //projdeme vsechny body
        for (Bod bod : body) {
            //vybereme max z maxX a x-ove souradnice aktualniho bodu
            maxX = Math.max(maxX, bod.getX());
        }
        for (Bod bod : centroidy) {
            //vybereme max z maxX a x-ove souradnice aktualniho bodu
            maxX = Math.max(maxX, bod.getX());
        }
        return maxX;
    }
    /**
     * Metoda ziska maximalni y-ovou soradnici z listu bodu a centroidu (medoidu)
     * @return double maximalni y-ova souradnice
     */
    public static double getMaxY() {
        double maxY = Double.NEGATIVE_INFINITY;
        //projdeme vsechny body
        for (Bod bod : body) {
            //vybereme max z maxY a y-ove souradnice aktualniho bodu
            maxY = Math.max(maxY, bod.getY());
        }
        for (Bod bod : centroidy) {
            maxY = Math.max(maxY, bod.getY());
        }
        return maxY;
    }
}