public class Bod {
    //x-ova souradnice bodu
    private double x;
    //y-ova souradnice bodu
    private double y;
    //index Centroidu do ktereho bod patri
    private int indexCentroidu;
    //atribut znaci jestli je bod medoidem, pokud ne tak -1, jinak index tohoto bodu v listu bodu
    private int indexMedoidu = -1;
    //Konstruktor
    public Bod(double x, double y){
        this.x = x;
        this.y = y;
        indexCentroidu = -1;
    }
    //geter k x
    public double getX() {
        return x;
    }
    //geter k y
    public double getY() {
        return y;
    }
    //seter k indexCentroidu
    public void setIndexCentroidu(int index){
        this.indexCentroidu = index;
    }
    //geter k indexCentroidu
    public int getIndexCentroidu() {
        return indexCentroidu;
    }
    //seter k x
    public void setX(double x) {
        this.x = x;
    }
    //seter k y
    public void setY(double y) {
        this.y = y;
    }
    //geter k indexMedoidu
    public int getIndexMedoidu() {
        return indexMedoidu;
    }
    //seter k indexMedoidu
    public void setIndexMedoidu(int indexMedoidu) {
        this.indexMedoidu = indexMedoidu;
    }
}
