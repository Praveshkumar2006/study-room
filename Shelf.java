import java.util.ArrayList;

public class Shelf {
    static ArrayList<String> pdfs = new ArrayList<>();   // list of PDF names

    static void addPdf(String name) {
        pdfs.add(name);
    }

    static void listPdfs() {
        for (String p : pdfs) {
            System.out.println(p);
        }
    }

    static void searchPdf(String word) {
        boolean found = false;               // NEW: nothing found yet
        for (String p : pdfs) {
            if (p.toLowerCase().contains(word.toLowerCase())) {
                System.out.println("Found: " + p);
                found = true;                // NEW: we found one
            }
        }
        if (found == false) {                // NEW: still nothing?
            System.out.println("Not found");
        }
    }

    public static void main(String[] args) {     // program starts here
        System.out.println("Study room started");
        addPdf("Organic.pdf");
        addPdf("Algebra.pdf");
        listPdfs();
        java.util.Scanner input = new java.util.Scanner(System.in);
        while (true) {
    System.out.print("Search (or exit): ");
    String word = input.nextLine();
    if (word.equalsIgnoreCase("exit")) {
        break;
    }
    searchPdf(word);
}
    }
}