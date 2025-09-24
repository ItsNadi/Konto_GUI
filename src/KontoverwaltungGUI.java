import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class KontoverwaltungGUI extends JFrame {
    private ArrayList<Konto> konten = new ArrayList<>();

    // Eingabefelder
    private JTextField nameField, blzField, knField, betragField, zielKNField;
    private JComboBox<String> kontoArtBox;

    // Liste & Ausgabefeld
    private DefaultListModel<String> listModel = new DefaultListModel<>();
    private JList<String> kontoList = new JList<>(listModel);
    private JTextArea ausgabeArea = new JTextArea();

    public KontoverwaltungGUI() {
        setTitle("Kontoverwaltung GUI");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Linke Seite: Eingaben + Buttons ---
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(12, 2, 5, 5));

        inputPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("BLZ:"));
        blzField = new JTextField();
        inputPanel.add(blzField);

        inputPanel.add(new JLabel("Kontonummer:"));
        knField = new JTextField();
        inputPanel.add(knField);

        inputPanel.add(new JLabel("Kontoart:"));
        kontoArtBox = new JComboBox<>(new String[]{"Girokonto", "Sparkonto", "Kreditkonto"});
        inputPanel.add(kontoArtBox);

        inputPanel.add(new JLabel("Betrag:"));
        betragField = new JTextField();
        inputPanel.add(betragField);

        inputPanel.add(new JLabel("Ziel-Kontonummer (Überweisung):"));
        zielKNField = new JTextField();
        inputPanel.add(zielKNField);

        JButton addBtn = new JButton("Konto anlegen");
        JButton removeBtn = new JButton("Konto auflösen");
        JButton einzahlenBtn = new JButton("Einzahlen");
        JButton abhebenBtn = new JButton("Abheben");
        JButton ueberweisenBtn = new JButton("Überweisen");
        JButton auszugBtn = new JButton("Kontoauszug");

        inputPanel.add(addBtn);
        inputPanel.add(removeBtn);
        inputPanel.add(einzahlenBtn);
        inputPanel.add(abhebenBtn);
        inputPanel.add(ueberweisenBtn);
        inputPanel.add(auszugBtn);

        add(inputPanel, BorderLayout.WEST);

        // --- Rechte Seite: Konto-Liste + Kontoauszüge ---
        JPanel rightPanel = new JPanel(new BorderLayout());
        kontoList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(kontoList);
        listScroll.setPreferredSize(new Dimension(200, 500));
        rightPanel.add(listScroll, BorderLayout.WEST);

        ausgabeArea.setEditable(false);
        JScrollPane ausgabeScroll = new JScrollPane(ausgabeArea);
        rightPanel.add(ausgabeScroll, BorderLayout.CENTER);

        add(rightPanel, BorderLayout.CENTER);

        // --- Button Aktionen ---
        addBtn.addActionListener(e -> kontoAnlegen());
        removeBtn.addActionListener(e -> kontoAufloesen());
        einzahlenBtn.addActionListener(e -> einzahlen());
        abhebenBtn.addActionListener(e -> abheben());
        ueberweisenBtn.addActionListener(e -> ueberweisen());
        auszugBtn.addActionListener(e -> kontoauszug());

        // --- Doppelklick auf Konto in der Liste ---
        kontoList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int index = kontoList.locationToIndex(evt.getPoint());
                    if (index >= 0) {
                        ArrayList<Konto> sorted = new ArrayList<>(konten);
                        sorted.sort((k1, k2) -> k1.kontoart.compareToIgnoreCase(k2.kontoart));
                        Konto k = sorted.get(index);

                        // Textfelder füllen
                        nameField.setText(k.inhaber);
                        blzField.setText(k.blz);
                        knField.setText(k.kontonummer);
                        betragField.setText("");
                        zielKNField.setText("");
                        kontoArtBox.setSelectedItem(k.kontoart);
                    }
                }
            }
        });
    }

    private void updateKontoList() {
        listModel.clear();
        konten.stream()
                .sorted((k1, k2) -> k1.kontoart.compareToIgnoreCase(k2.kontoart))
                .forEach(k -> listModel.addElement(k.kontonummer + " (" + k.kontoart + ")"));
    }

    private Konto getSelectedKonto() {
        int index = kontoList.getSelectedIndex();
        if (index >= 0 && index < konten.size()) {
            ArrayList<Konto> sorted = new ArrayList<>(konten);
            sorted.sort((k1, k2) -> k1.kontoart.compareToIgnoreCase(k2.kontoart));
            return sorted.get(index);
        }
        ausgabeArea.append("Kein Konto ausgewählt.\n");
        return null;
    }

    private void kontoAnlegen() {
        String name = nameField.getText();
        String blz = blzField.getText();
        String kn = knField.getText();
        String art = kontoArtBox.getSelectedItem().toString().toLowerCase();

        Konto konto = switch (art) {
            case "girokonto" -> new Girokonto(name, blz, kn, 500, 5);
            case "sparkonto" -> new Sparkonto(name, blz, kn);
            case "kreditkonto" -> new Kreditkonto(name, blz, kn, 1000, 10);
            default -> null;
        };

        if (konto != null) {
            konten.add(konto);
            ausgabeArea.append("Konto " + kn + " angelegt.\n");
            updateKontoList();

            // Textfelder leeren
            nameField.setText("");
            blzField.setText("");
            knField.setText("");
            betragField.setText("");
            zielKNField.setText("");
            kontoArtBox.setSelectedIndex(0);
        } else {
            ausgabeArea.append("Ungültige Kontoart!\n");
        }
    }

    private void kontoAufloesen() {
        Konto k = getSelectedKonto();
        if (k != null) {
            konten.remove(k);
            ausgabeArea.append("Konto " + k.kontonummer + " aufgelöst.\n");
            updateKontoList();
        }
    }

    private void einzahlen() {
        Konto k = getSelectedKonto();
        if (k != null) {
            try {
                double betrag = Double.parseDouble(betragField.getText());
                k.einzahlen(betrag);
                ausgabeArea.append(betrag + "€ auf " + k.kontonummer + " eingezahlt.\n");
            } catch (NumberFormatException ex) {
                ausgabeArea.append("Ungültiger Betrag!\n");
            }
        }
    }

    private void abheben() {
        Konto k = getSelectedKonto();
        if (k != null) {
            try {
                double betrag = Double.parseDouble(betragField.getText());
                k.abheben(betrag);
                ausgabeArea.append(betrag + "€ von " + k.kontonummer + " abgehoben.\n");
            } catch (NumberFormatException ex) {
                ausgabeArea.append("Ungültiger Betrag!\n");
            }
        }
    }

    private void ueberweisen() {
        Konto k = getSelectedKonto();
        if (k != null) {
            String zielKN = zielKNField.getText();
            Konto ziel = konten.stream().filter(ka -> ka.kontonummer.equals(zielKN)).findFirst().orElse(null);
            if (ziel != null) {
                try {
                    double betrag = Double.parseDouble(betragField.getText());
                    k.ueberweisen(ziel, betrag);
                    ausgabeArea.append("Überweisung an " + zielKN + " durchgeführt.\n");
                } catch (NumberFormatException ex) {
                    ausgabeArea.append("Ungültiger Betrag!\n");
                }
            } else {
                ausgabeArea.append("Zielkonto nicht gefunden!\n");
            }
        }
    }

    private void kontoauszug() {
        Konto k = getSelectedKonto();
        if (k != null) {
            ausgabeArea.append("--- Kontoauszug ---\n");
            ausgabeArea.append("Inhaber: " + k.inhaber + "\n");
            ausgabeArea.append("Kontonummer: " + k.kontonummer + "\n");
            ausgabeArea.append("Kontoart: " + k.kontoart + "\n");
            ausgabeArea.append("Kontostand: " + k.kontostand + "€\n");
            ausgabeArea.append("------------------\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KontoverwaltungGUI().setVisible(true));
    }
}
