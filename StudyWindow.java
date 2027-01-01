import java.awt.BorderLayout;
import javax.swing.*;
import java.util.ArrayList;

public class StudyWindow {
    public static void main(String[] args) {
        ArrayList<String> pdfs = new ArrayList<>();
        JFrame frame = new JFrame("Study Room");   // the window
        JTextField box = new JTextField(20);       // where you type
        JButton addButton = new JButton("Add");    // the button
        JTextArea area = new JTextArea(10, 30);    // shows the PDF names
        area.setEditable(false);

        JPanel top = new JPanel();                 // holds box and button
        top.add(box);
        top.add(addButton);
        frame.add(top, BorderLayout.NORTH);
        frame.add(new JScrollPane(area), BorderLayout.CENTER);

        addButton.addActionListener(e -> {         // runs on each click
            String name = box.getText().trim();
            if (!name.isEmpty()) {
                area.append(name + "\n");
                pdfs.add(name);
                box.setText("");
            }
        });
JButton searchButton = new JButton("Search");
top.add(searchButton);

searchButton.addActionListener(e -> {
    String word = box.getText().trim().toLowerCase();
    area.setText("");                          // empty the screen
    for (String p : pdfs) {
        if (p.toLowerCase().contains(word)) {
            area.append(p + "\n");             // show each match
        }
    }
    if (area.getText().isEmpty()) {
        area.setText("Not found\n");
    }
});
JButton clearButton = new JButton("Clear");
top.add(clearButton);

clearButton.addActionListener(e -> {
    pdfs.clear();          // empty the list in memory
    area.setText("");      // empty the screen
});
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }
}