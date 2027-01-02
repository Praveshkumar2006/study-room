
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class StudyRoom {

    static LinkedHashMap<String, ArrayList<String>> shelves =
            new LinkedHashMap<>();

    static LinkedHashSet<String> favourites =
            new LinkedHashSet<>();

    static ArrayList<String> recent = new ArrayList<>();

    static final String DATA_FILE = "pdfs.txt";

    static JFrame frame;
    static JPanel cardsPanel;
    static JLabel countLabel;
    static JLabel detailsLabel;
    static JTextField searchBox;
    static JList<String> subjectList;

    static String currentView = "Home";
    static String selectedSubject = null;
    static String selectedPath = null;

    // DARK THEME COLORS
    static final Color BG = new Color(24, 29, 40);
    static final Color SIDE = new Color(31, 38, 52);
    static final Color CARD = new Color(42, 51, 68);
    static final Color ACCENT = new Color(92, 145, 255);
    static final Color WHITE = new Color(235, 240, 250);
    static final Color MUTED = new Color(160, 172, 192);

    public static void main(String[] args) {

        loadData();
        loadFavourites();
        loadRecent();

        if (shelves.isEmpty()) {
            shelves.put("General", new ArrayList<>());
        }

        SwingUtilities.invokeLater(() -> createGUI());
    }

    // MAIN WINDOW
    static void createGUI() {

        frame = new JFrame("Study Room 5.0 | Your Study Space");
        frame.setSize(1150, 720);
        frame.setMinimumSize(new Dimension(850, 550));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(BG);

        // HEADER
        JPanel header = new JPanel(new BorderLayout(15, 10));
        header.setBackground(BG);
        header.setBorder(
                BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("STUDY ROOM");
        title.setForeground(WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel version = new JLabel("VERSION 5.0");
        version.setForeground(ACCENT);
        version.setFont(new Font("Arial", Font.BOLD, 11));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(BG);
        titlePanel.add(title);
        titlePanel.add(version);

        searchBox = new JTextField(18);
        searchBox.setBackground(CARD);
        searchBox.setForeground(WHITE);
        searchBox.setCaretColor(WHITE);
        searchBox.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton searchButton = makeButton("Search");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setBackground(BG);
        searchPanel.add(searchBox);
        searchPanel.add(searchButton);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.EAST);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDE);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(20, 12, 15, 12));

        sidebar.add(sectionLabel("LIBRARY"));
        sidebar.add(Box.createVerticalStrut(12));

        String[] menu = {
                "Home", "All PDFs", "Recent", "Favourites"
        };

        for (String item : menu) {

            JButton button = makeSideButton(item);

            button.addActionListener(e -> {

                currentView = item;
                selectedSubject = null;
                selectedPath = null;

                subjectList.clearSelection();
                refreshCards();
            });

            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(5));
        }

        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(sectionLabel("MY SUBJECTS"));
        sidebar.add(Box.createVerticalStrut(10));

        JButton addSubjectButton = makeSideButton("+ Add Subject");

        addSubjectButton.addActionListener(e -> addSubject());

        sidebar.add(addSubjectButton);

        subjectList = new JList<>();
        subjectList.setBackground(SIDE);
        subjectList.setForeground(WHITE);
        subjectList.setSelectionBackground(ACCENT);
        subjectList.setSelectionForeground(Color.WHITE);
        subjectList.setFixedCellHeight(32);

        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(new JScrollPane(subjectList));

        subjectList.addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                String subject = subjectList.getSelectedValue();

                if (subject != null) {
                    currentView = "Subject";
                    selectedSubject = subject;
                    selectedPath = null;
                    refreshCards();
                }
            }
        });

        // MAIN CONTENT
        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.setBackground(BG);
        content.setBorder(
                BorderFactory.createEmptyBorder(22, 20, 18, 20));

        JLabel heading = new JLabel("Welcome to your Study Space");
        heading.setForeground(WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 23));

        countLabel = new JLabel();
        countLabel.setForeground(MUTED);

        JPanel headingPanel = new JPanel();
        headingPanel.setBackground(BG);
        headingPanel.setLayout(
                new BoxLayout(headingPanel, BoxLayout.Y_AXIS));

        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(8));
        headingPanel.add(countLabel);

        // ACTION BUTTONS
        JButton addPDF = makeButton("+ Add PDF");
        JButton deletePDF = makeButton("Delete");
        JButton clearShelf = makeButton("Clear Shelf");

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(BG);
        toolbar.add(addPDF);
        toolbar.add(deletePDF);
        toolbar.add(clearShelf);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BG);
        top.add(headingPanel, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.SOUTH);

        // COMPACT PDF CARD GRID
        cardsPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 14, 14));

        cardsPanel.setBackground(BG);

        JScrollPane scroll = new JScrollPane(cardsPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        content.add(top, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);

        // FILE DETAILS PANEL
        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setBackground(SIDE);
        detailsPanel.setPreferredSize(new Dimension(205, 0));
        detailsPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 13, 15, 13));

        JLabel detailsTitle = sectionLabel("FILE DETAILS");

        detailsLabel = new JLabel(
                "<html><font color='#A0ACC0'>"
                + "Select a PDF card to see details."
                + "</font></html>");

        detailsLabel.setVerticalAlignment(SwingConstants.TOP);

        detailsPanel.add(detailsTitle, BorderLayout.NORTH);
        detailsPanel.add(detailsLabel, BorderLayout.CENTER);

        // ADD ALL PANELS
        frame.add(header, BorderLayout.NORTH);
        frame.add(sidebar, BorderLayout.WEST);
        frame.add(content, BorderLayout.CENTER);
        frame.add(detailsPanel, BorderLayout.EAST);

        // BUTTON ACTIONS
        searchButton.addActionListener(e -> refreshCards());

        searchBox.addActionListener(e -> refreshCards());

        addPDF.addActionListener(e -> browsePDF());

        deletePDF.addActionListener(e -> deletePDF());

        clearShelf.addActionListener(e -> clearShelf());

        refreshNavigation();
        refreshCards();

        frame.setVisible(true);
    }

    // NORMAL BUTTON
    static JButton makeButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(CARD);
        button.setForeground(WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(
                10, 14, 10, 14));

        return button;
    }

    // SIDEBAR BUTTON
    static JButton makeSideButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(SIDE);
        button.setForeground(WHITE);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(
                10, 10, 10, 5));

        button.setMaximumSize(new Dimension(180, 38));

        return button;
    }

    // SECTION TITLE
    static JLabel sectionLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(new Font("Arial", Font.BOLD, 12));

        return label;
    }

    // UPDATE SUBJECT LIST
    static void refreshNavigation() {

        DefaultListModel<String> model =
                new DefaultListModel<>();

        for (String subject : shelves.keySet()) {
            model.addElement(subject);
        }

        subjectList.setModel(model);
    }

    // REFRESH PDF CARDS
    static void refreshCards() {

        cardsPanel.removeAll();

        ArrayList<String> paths = new ArrayList<>();

        if (currentView.equals("Subject")) {

            if (selectedSubject != null
                    && shelves.containsKey(selectedSubject)) {

                paths.addAll(shelves.get(selectedSubject));
            }

        } else if (currentView.equals("Recent")) {

            paths.addAll(recent);

        } else if (currentView.equals("Favourites")) {

            paths.addAll(favourites);

        } else {

            for (ArrayList<String> list : shelves.values()) {
                paths.addAll(list);
            }
        }

        String search = searchBox.getText()
                .trim().toLowerCase();

        int shown = 0;

        for (String path : paths) {

            File file = new File(path);

            if (file.getName().toLowerCase().contains(search)) {

                cardsPanel.add(createPDFCard(file));
                shown++;
            }
        }

        if (shown == 0) {

            JLabel empty = new JLabel(
                    "<html><center>"
                    + "<font color='#A0ACC0'>"
                    + "No PDFs found.<br><br>"
                    + "Click Add PDF to add a document."
                    + "</font></center></html>");

            empty.setFont(new Font("Arial", Font.PLAIN, 15));
            cardsPanel.add(empty);
        }

        int total = 0;

        for (ArrayList<String> list : shelves.values()) {
            total += list.size();
        }

        countLabel.setText(
                "Subjects: " + shelves.size()
                + "   |   Total PDFs: " + total
                + "   |   Showing: " + shown);

        cardsPanel.revalidate();
        cardsPanel.repaint();

        if (selectedPath != null) {
            showDetails(selectedPath);
        }
    }

    // PDF CARD
    static JPanel createPDFCard(File file) {

        String path = file.getAbsolutePath();

        JPanel card = new JPanel(new BorderLayout(5, 10));

        card.setPreferredSize(new Dimension(220, 150));
        card.setBackground(CARD);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(70, 84, 108)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JLabel icon = new JLabel("PDF");
        icon.setForeground(new Color(255, 125, 125));
        icon.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel name = new JLabel(file.getName());
        name.setForeground(WHITE);
        name.setFont(new Font("Arial", Font.BOLD, 13));

        name.setToolTipText(file.getAbsolutePath());

        JLabel subject = new JLabel(findSubject(path));
        subject.setForeground(MUTED);
        subject.setFont(new Font("Arial", Font.PLAIN, 11));

        JButton star = new JButton(
                favourites.contains(path) ? "★" : "☆");

        star.setForeground(new Color(255, 205, 80));
        star.setBackground(CARD);
        star.setBorder(null);
        star.setFocusPainted(false);

        star.addActionListener(e -> {

            if (favourites.contains(path)) {
                favourites.remove(path);
            } else {
                favourites.add(path);
            }

            saveFavourites();
            refreshCards();
        });

        JPanel cardTop = new JPanel(new BorderLayout());
        cardTop.setBackground(CARD);
        cardTop.add(icon, BorderLayout.WEST);
        cardTop.add(star, BorderLayout.EAST);

        JPanel info = new JPanel();
        info.setBackground(CARD);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        info.add(name);
        info.add(Box.createVerticalStrut(7));
        info.add(subject);

        card.add(cardTop, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);

        MouseAdapter mouse = new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {

                selectedPath = path;
                showDetails(path);

                if (e.getClickCount() == 2) {
                    openPDF(file);
                }
            }

            public void mousePressed(MouseEvent e) {
                popup(e);
            }

            public void mouseReleased(MouseEvent e) {
                popup(e);
            }

            void popup(MouseEvent e) {

                if (!e.isPopupTrigger()) return;

                selectedPath = path;
                showDetails(path);

                JPopupMenu menu = new JPopupMenu();

                JMenuItem open = new JMenuItem("Open PDF");
                JMenuItem favourite = new JMenuItem(
                        favourites.contains(path)
                        ? "Remove Favourite"
                        : "Add to Favourites");

                JMenuItem details = new JMenuItem("File Details");
                JMenuItem delete = new JMenuItem("Delete");

                open.addActionListener(a -> openPDF(file));

                favourite.addActionListener(a -> {

                    if (favourites.contains(path)) {
                        favourites.remove(path);
                    } else {
                        favourites.add(path);
                    }

                    saveFavourites();
                    refreshCards();
                });

                details.addActionListener(a -> showDetails(path));

                delete.addActionListener(a -> deletePDF());

                menu.add(open);
                menu.add(favourite);
                menu.add(details);
                menu.add(delete);

                menu.show(e.getComponent(), e.getX(), e.getY());
            }
        };

        card.addMouseListener(mouse);
        cardTop.addMouseListener(mouse);
        icon.addMouseListener(mouse);
        name.addMouseListener(mouse);
        subject.addMouseListener(mouse);
        info.addMouseListener(mouse);

        return card;
    }

    // FIND SUBJECT
    static String findSubject(String path) {

        for (String subject : shelves.keySet()) {

            if (shelves.get(subject).contains(path)) {
                return subject;
            }
        }

        return "Unknown";
    }

    // SHOW FILE DETAILS
    static void showDetails(String path) {

        File file = new File(path);

        String size = file.exists()
                ? String.format("%.2f MB",
                file.length() / (1024.0 * 1024.0))
                : "File unavailable";

        detailsLabel.setText(
                "<html><font color='#A0ACC0'>"
                + "<b>Name</b><br>"
                + file.getName()
                + "<br><br><b>Subject</b><br>"
                + findSubject(path)
                + "<br><br><b>Size</b><br>"
                + size
                + "<br><br><b>Location</b><br>"
                + file.getAbsolutePath()
                + "</font></html>");
    }

    // ADD SUBJECT
    static void addSubject() {

        String name = JOptionPane.showInputDialog(
                frame, "Enter subject name:");

        if (name == null) return;

        name = name.trim();

        if (name.isEmpty()) return;

        if (shelves.containsKey(name)) {

            JOptionPane.showMessageDialog(frame,
                    "Subject already exists!");
            return;
        }

        shelves.put(name, new ArrayList<>());

        saveData();
        refreshNavigation();

        currentView = "Subject";
        selectedSubject = name;

        refreshCards();
    }

    // BROWSE PDF
    static void browsePDF() {

        String subject = selectedSubject;

        if (!currentView.equals("Subject")
                || subject == null
                || !shelves.containsKey(subject)) {

            subject = chooseSubject();

            if (subject == null) return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Choose PDF");

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "PDF Documents", "pdf"));

        if (chooser.showOpenDialog(frame)
                == JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            if (!file.getName().toLowerCase().endsWith(".pdf")) {

                JOptionPane.showMessageDialog(frame,
                        "Please select a PDF!");
                return;
            }

            String path = file.getAbsolutePath();

            if (!shelves.get(subject).contains(path)) {

                shelves.get(subject).add(path);

                saveData();

                currentView = "Subject";
                selectedSubject = subject;

                refreshCards();

            } else {

                JOptionPane.showMessageDialog(frame,
                        "PDF already exists in this subject!");
            }
        }
    }

    // CHOOSE SUBJECT
    static String chooseSubject() {

        Object[] options = shelves.keySet().toArray();

        if (options.length == 0) return null;

        Object selected = JOptionPane.showInputDialog(
                frame,
                "Choose a subject:",
                "Select Subject",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        return selected == null ? null : selected.toString();
    }

    // OPEN PDF
    static void openPDF(File file) {

        if (!file.isFile()) {

            JOptionPane.showMessageDialog(frame,
                    "PDF file not found!");
            return;
        }

        try {

            if (!Desktop.isDesktopSupported()) {

                JOptionPane.showMessageDialog(frame,
                        "Desktop opening not supported!");
                return;
            }

            Desktop.getDesktop().open(file);

            String path = file.getAbsolutePath();

            recent.remove(path);
            recent.add(0, path);

            while (recent.size() > 10) {
                recent.remove(recent.size() - 1);
            }

            saveRecent();
            refreshCards();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(frame,
                    "Unable to open PDF!");
        }
    }

    // DELETE PDF FROM LIBRARY
    static void deletePDF() {

        if (selectedPath == null) {

            JOptionPane.showMessageDialog(frame,
                    "Select a PDF card first!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                frame,
                "Remove this PDF from Study Room?\n"
                + "The original file will not be deleted.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) return;

        for (ArrayList<String> list : shelves.values()) {
            list.remove(selectedPath);
        }

        favourites.remove(selectedPath);
        recent.remove(selectedPath);

        selectedPath = null;

        saveData();
        saveFavourites();
        saveRecent();

        refreshCards();

        detailsLabel.setText(
                "<html><font color='#A0ACC0'>"
                + "Select a PDF card to see details."
                + "</font></html>");
    }

    // CLEAR SUBJECT
    static void clearShelf() {

        if (!currentView.equals("Subject")
                || selectedSubject == null) {

            JOptionPane.showMessageDialog(frame,
                    "Select a subject first!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                frame,
                "Remove all PDFs from " + selectedSubject + "?",
                "Clear Shelf",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            ArrayList<String> paths = shelves.get(selectedSubject);

            favourites.removeAll(paths);
            recent.removeAll(paths);

            paths.clear();
            selectedPath = null;

            saveData();
            saveFavourites();
            saveRecent();

            refreshCards();
        }
    }

    // SAVE SUBJECTS AND PDF PATHS
    static void saveData() {

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(DATA_FILE))) {

            for (String subject : shelves.keySet()) {

                String encodedSubject = Base64.getEncoder()
                        .encodeToString(subject.getBytes("UTF-8"));

                if (shelves.get(subject).isEmpty()) {

                    writer.write(encodedSubject + "\t");
                    writer.newLine();
                }

                for (String path : shelves.get(subject)) {

                    String encodedPath = Base64.getEncoder()
                            .encodeToString(path.getBytes("UTF-8"));

                    writer.write(encodedSubject + "\t" + encodedPath);
                    writer.newLine();
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame,
                    "Error saving PDF data!");
        }
    }

    // LOAD SUBJECTS AND PDF PATHS
    static void loadData() {

        try (BufferedReader reader =
                new BufferedReader(new FileReader(DATA_FILE))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\t", -1);

                if (parts.length == 2) {

                    String subject = new String(
                            Base64.getDecoder().decode(parts[0]),
                            "UTF-8");

                    shelves.putIfAbsent(subject, new ArrayList<>());

                    if (!parts[1].isEmpty()) {

                        String path = new String(
                                Base64.getDecoder().decode(parts[1]),
                                "UTF-8");

                        shelves.get(subject).add(path);
                    }

                } else if (!line.isEmpty()) {

                    shelves.putIfAbsent("General", new ArrayList<>());
                    shelves.get("General").add(line);
                }
            }

        } catch (FileNotFoundException e) {
            // First launch

        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Error loading PDF data!");
        }
    }

    // SAVE FAVOURITES
    static void saveFavourites() {
        savePathList("favourites.txt", favourites);
    }

    static void loadFavourites() {
        favourites.addAll(readPathList("favourites.txt"));
    }

    // SAVE RECENT
    static void saveRecent() {
        savePathList("recent.txt", recent);
    }

    static void loadRecent() {
        recent.addAll(readPathList("recent.txt"));
    }

    // SAVE PATH LIST
    static void savePathList(
            String filename, Collection<String> paths) {

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(filename))) {

            for (String path : paths) {

                String encoded = Base64.getEncoder()
                        .encodeToString(path.getBytes("UTF-8"));

                writer.write(encoded);
                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving " + filename);
        }
    }

    // READ PATH LIST
    static ArrayList<String> readPathList(String filename) {

        ArrayList<String> result = new ArrayList<>();

        try (BufferedReader reader =
                new BufferedReader(new FileReader(filename))) {

            String line;

            while ((line = reader.readLine()) != null) {

                try {

                    String path = new String(
                            Base64.getDecoder().decode(line),
                            "UTF-8");

                    result.add(path);

                } catch (IllegalArgumentException e) {
                    // Ignore invalid entries
                }
            }

        } catch (IOException e) {
            // File may not exist yet
        }

        return result;
    }
}
