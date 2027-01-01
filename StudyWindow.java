import java.awt.BorderLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import javax.swing.*;

public class StudyWindow {
    static Path file = Path.of("window_list.txt");      // saved list
    static ArrayList<String> pdfs = new ArrayList<>();  // list in memory
    static JTextArea area = new JTextArea(10, 30);      // shows the PDF names

    // write the list to the file
    static void save() {
        try {
            Files.write(file, pdfs);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not save");
        }
    }

    // read the old list from the file
    static void load() {
        try {
            if (Files.exists(file)) {
                pdfs.addAll(Files.readAllLines(file));
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not load");
        }
    }

    // redraw the whole list on screen
    static void showAll() {
        area.setText("");
        for (String p : pdfs) {
            area.append(p + "\n");
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Study Room");
        JTextField box = new JTextField(20);
        JButton addButton = new JButton("Add");
        JButton searchButton = new JButton("Search");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        area.setEditable(false);

        JPanel top = new JPanel();
        top.add(box);
        top.add(addButton);
        top.add(searchButton);
        top.add(deleteButton);
        top.add(clearButton);
        frame.add(top, BorderLayout.NORTH);
        frame.add(new JScrollPane(area), BorderLayout.CENTER);

        addButton.addActionListener(e -> {
            String name = box.getText().trim();
            if (!name.isEmpty()) {
                pdfs.add(name);
                save();
                showAll();
                box.setText("");
            }
        });

        searchButton.addActionListener(e -> {
            String word = box.getText().trim().toLowerCase();
            area.setText("");
            for (String p : pdfs) {
                if (p.toLowerCase().contains(word)) {
                    area.append(p + "\n");
                }
            }
            if (area.getText().isEmpty()) {
                area.setText("Not found\n");
            }
        });

        deleteButton.addActionListener(e -> {
            String name = box.getText().trim();
            if (pdfs.remove(name)) {
                save();
                showAll();
                box.setText("");
            } else {
                JOptionPane.showMessageDialog(frame, "Not found");
            }
        });

        clearButton.addActionListener(e -> {
            pdfs.clear();
            save();
            showAll();
        });

        load();
        showAll();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }
}