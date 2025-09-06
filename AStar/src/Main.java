import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Main {
    //uchova pocataceni vrchol
    public static String zacatek;
    //uchova koncovy vrchol
    public static String konec;

    public static boolean heur0 = false;
    public static void main(String[] args) throws IOException {
        //zalozime graf
        Graph g = new Graph();
        Graph g2 = new Graph();
        //nacteme soubor a naplnime graf
        prectiSoubor(g);
        //spustime A* algoritmus
        g.Astar();
        heur0 = true;
        prectiSoubor(g2);
        g2.Astar();
    }
    /**
     * Metoda precte soubor. Nacte vrcholy do grafu.
     * @param g - graph
     * @throws IOException
     */
    public static void prectiSoubor(Graph g) throws IOException {
        //definujeme soubor pro cteni
        FileReader fileReader = new FileReader("cv4_vstup_test.txt");
        BufferedReader bf = new BufferedReader(fileReader);
        //precteme radku
        String radka = bf.readLine();
        while(radka!= null){//dokud mame co cist
            if(radka.contains("start:")){//definujeme pocatecni vrchol
                radka = bf.readLine();
                zacatek = radka;
            }else if(radka.contains("cil:")){//definujeme cilovy vrchol
                radka = bf.readLine();
                konec = radka;
            }else if(radka.contains("seznam sousednosti:")){
                radka = bf.readLine();
                String vrcholZ;//vrchol s kterym sousedi ostatni
                while(!radka.contains("vzdusna vzdalenost od cile:")){
                    String[] oddeleneCasti = radka.split(";");//rozdelime radku podle ;
                    vrcholZ = oddeleneCasti[0];
                    for (int i = 1; i < oddeleneCasti.length; i++){//jdeme pres rozdelene casti krome vrcholu s ktery sousedi ostatni vrcholy
                        String[] sousedCena = oddeleneCasti[i].split("=");//rozdelime radku podle =
                        g.pridejHranu(vrcholZ,sousedCena[0], Double.parseDouble(sousedCena[1]));//pridame hranu (vrchol,cena)
                    }
                    radka = bf.readLine();
                }
                radka = bf.readLine();
                while(radka != null){
                    String[] vrcholHeuristickaCena = radka.split("=");//rozdelime radku podle =
                    if(vrcholHeuristickaCena[0].equals(zacatek)){//pokud mame pocatecni vrchol tak nastavime pocatecni stav v grafu
                        if(heur0){//pro graf s heuristickou cenou nula
                            g.setPocatecniStav(vrcholHeuristickaCena[0], (double) 0);
                        }else{//pro graf s heuristickou cenou jinou nez nula
                            g.setPocatecniStav(vrcholHeuristickaCena[0], Double.parseDouble(vrcholHeuristickaCena[1]));
                        }
                    }else{
                        if(heur0){//pro graf s heuristickou cenou nula
                            g.pridejHeuristickouCenu(vrcholHeuristickaCena[0], (double) 0);//pridame heuristickou cenu k vrcholu
                        }else{//pro graf s heuristickou cenou jinou nez nula
                            g.pridejHeuristickouCenu(vrcholHeuristickaCena[0], Double.parseDouble(vrcholHeuristickaCena[1]));//pridame heuristickou cenu k vrcholu
                        }
                    }
                    radka = bf.readLine();
                }
            }
            radka = bf.readLine();
        }
        g.setCil(konec, (double) 0);//nastavime cilovy stav v grafu
        bf.close();//zavreme cteni
    }
}