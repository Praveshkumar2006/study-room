import java.util.ArrayList;

public class Shelf {
    static ArrayList<String> pdfs = new ArrayList<>();

    static void addPdf(String name) {
        pdfs.add(name);
    }

    static void listPdfs() {
        for (String p : pdfs) {
            System.out.println(p);
        }
    }

    static void searchPdf(String word) {
        for (String p : pdfs) {
            if (p.toLowerCase().contains(word.toLowerCase())) {
                System.out.println("Found: " + p);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("Study room started");
        addPdf("Organic.pdf");
        addPdf("Algebra.pdf");
        listPdfs();
        searchPdf("ORG");
    }
}