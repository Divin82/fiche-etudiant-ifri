// Auteur : AGOSSOU Jesugnon Divin - IFRI - Projet de fin de cours
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

public class FicheEtudiantIFRI extends JFrame {

    private static final String AUTEUR = "AGOSSOU Jesugnon Divin";
    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    // ---------- Champs du formulaire ----------
    private final JTextField tfMatricule = new JTextField(18);
    private final JTextField tfNom = new JTextField(18);
    private final JTextField tfPrenoms = new JTextField(18);
    private final JRadioButton rbMasculin = new JRadioButton("Masculin");
    private final JRadioButton rbFeminin = new JRadioButton("Féminin");
    private final ButtonGroup groupeSexe = new ButtonGroup();
    private final JTextField tfDateNaissance = new JTextField(18);
    private final JTextField tfLieuNaissance = new JTextField(18);
    private final JTextField tfNationalite = new JTextField("Béninoise", 18);
    private final JTextField tfEmail = new JTextField(18);
    private final JTextField tfTelephone = new JTextField(18);
    private final JTextField tfAdresse = new JTextField(18);
    private final JComboBox<String> cbFiliere = new JComboBox<>(new String[]{
            "Génie Logiciel", "Sécurité Informatique", "Intelligence Artificielle",
            "Systèmes Embarqués et IoT", "Internet et Multimédia", "Sciences de Données"});
    private final JComboBox<String> cbNiveau = new JComboBox<>(new String[]{
            "Licence 1", "Licence 2", "Licence 3", "Master 1", "Master 2"});
    private final JTextField tfAnneeAcad = new JTextField("2026-2027", 18);
    private final JTextField tfUrgenceNom = new JTextField(18);
    private final JTextField tfUrgenceTel = new JTextField(18);
    private final JCheckBox[] interets = {
            new JCheckBox("Programmation"), new JCheckBox("Cybersécurité"),
            new JCheckBox("Design"), new JCheckBox("Sport"),
            new JCheckBox("Musique"), new JCheckBox("Lecture")};
    private final JTextArea taObservations = new JTextArea(3, 18);

    // ---------- Photo ----------
    private BufferedImage photoChoisie;
    private final JLabel lbNomPhoto = new JLabel("Aucune photo");
    private final JLabel lbPhoto = new JLabel("Pas de photo", SwingConstants.CENTER);

    // ---------- Zone d'affichage (droite) ----------
    private final JTextArea taAffichage = new JTextArea();

    public FicheEtudiantIFRI() {
        super("IFRI - Fiche d'information étudiant - " + AUTEUR);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmerQuitter();
            }
        });

        groupeSexe.add(rbMasculin);
        groupeSexe.add(rbFeminin);
        tfDateNaissance.setToolTipText("Format : jj/mm/aaaa (ex : 15/03/2005)");

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                creerPanneauGauche(), creerPanneauDroit());
        split.setResizeWeight(0.5);
        split.setDividerLocation(480);
        add(split, BorderLayout.CENTER);

        setSize(1000, 720);
        setMinimumSize(new Dimension(850, 600));
        setLocationRelativeTo(null);
    }

    // ================= PANNEAU GAUCHE : formulaire =================
    private JComponent creerPanneauGauche() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        int y = 0;
        ajouterLigne(form, "Matricule *", tfMatricule, y++);
        ajouterLigne(form, "Nom *", tfNom, y++);
        ajouterLigne(form, "Prénoms *", tfPrenoms, y++);

        JPanel pSexe = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pSexe.add(rbMasculin);
        pSexe.add(rbFeminin);
        ajouterLigne(form, "Sexe *", pSexe, y++);

        ajouterLigne(form, "Naissance * (jj/mm/aaaa)", tfDateNaissance, y++);
        ajouterLigne(form, "Lieu de naissance", tfLieuNaissance, y++);
        ajouterLigne(form, "Nationalité", tfNationalite, y++);
        ajouterLigne(form, "Email", tfEmail, y++);
        ajouterLigne(form, "Téléphone", tfTelephone, y++);
        ajouterLigne(form, "Adresse", tfAdresse, y++);
        ajouterLigne(form, "Filière *", cbFiliere, y++);
        ajouterLigne(form, "Niveau *", cbNiveau, y++);
        ajouterLigne(form, "Année académique", tfAnneeAcad, y++);
        ajouterLigne(form, "Contact urgence (nom)", tfUrgenceNom, y++);
        ajouterLigne(form, "Contact urgence (tél)", tfUrgenceTel, y++);

        JButton btnPhoto = new JButton("Choisir une photo...");
        btnPhoto.addActionListener(e -> choisirPhoto());
        JPanel pPhoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pPhoto.add(btnPhoto);
        pPhoto.add(lbNomPhoto);
        ajouterLigne(form, "Photo", pPhoto, y++);

        JPanel pInterets = new JPanel(new GridLayout(2, 3));
        for (JCheckBox cb : interets) pInterets.add(cb);
        ajouterLigne(form, "Centres d'intérêt", pInterets, y++);

        taObservations.setLineWrap(true);
        taObservations.setWrapStyleWord(true);
        ajouterLigne(form, "Observations", new JScrollPane(taObservations), y++);

        JButton btnEnregistrer = new JButton("Enregistrer");
        JButton btnEffacer = new JButton("Effacer");
        JButton btnReinit = new JButton("Réinitialiser");
        JButton btnQuitter = new JButton("Quitter");

        btnEnregistrer.addActionListener(e -> enregistrer());
        btnEffacer.addActionListener(e -> effacerAffichage());
        btnReinit.addActionListener(e -> reinitialiserFormulaire());
        btnQuitter.addActionListener(e -> confirmerQuitter());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        boutons.add(btnEnregistrer);
        boutons.add(btnEffacer);
        boutons.add(btnReinit);
        boutons.add(btnQuitter);

        JPanel conteneur = new JPanel(new BorderLayout());
        conteneur.setBorder(new TitledBorder("Saisie des informations (* = obligatoire)"));
        conteneur.add(new JScrollPane(form), BorderLayout.CENTER);
        conteneur.add(boutons, BorderLayout.SOUTH);
        return conteneur;
    }

    private void ajouterLigne(JPanel p, String label, JComponent champ, int y) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = y;
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        g.weightx = 0;
        p.add(new JLabel(label), g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(champ, g);
    }

    // ================= PANNEAU DROIT : photo + affichage =================
    private JComponent creerPanneauDroit() {
        taAffichage.setEditable(false);
        taAffichage.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        taAffichage.setLineWrap(true);
        taAffichage.setWrapStyleWord(true);
        taAffichage.setMargin(new Insets(8, 8, 8, 8));

        lbPhoto.setPreferredSize(new Dimension(150, 190));
        lbPhoto.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        haut.add(lbPhoto);

        JPanel droite = new JPanel(new BorderLayout());
        droite.setBorder(new TitledBorder("Informations enregistrées"));
        droite.add(haut, BorderLayout.NORTH);
        droite.add(new JScrollPane(taAffichage), BorderLayout.CENTER);
        return droite;
    }

    // ================= LOGIQUE =================
    private LocalDate lireDate() {
        try {
            return LocalDate.parse(tfDateNaissance.getText().trim(), FORMAT_DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private boolean telephoneValide(String t) {
        t = t.trim();
        int nbChiffres = t.replaceAll("\\D", "").length();
        return t.matches("^\\+?[0-9 .()-]+$") && nbChiffres >= 8 && nbChiffres <= 15;
    }

    private void choisirPhoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Choisir la photo de l'étudiant");
        fc.setFileFilter(new FileNameExtensionFilter("Images (jpg, png, gif)", "jpg", "jpeg", "png", "gif"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File f = fc.getSelectedFile();
        try {
            BufferedImage img = ImageIO.read(f);
            if (img == null) {
                JOptionPane.showMessageDialog(this, "Ce fichier n'est pas une image valide.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }
            photoChoisie = img;
            lbNomPhoto.setText(f.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Impossible de lire l'image : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ImageIcon redimensionner(BufferedImage img, int maxW, int maxH) {
        double ratio = Math.min((double) maxW / img.getWidth(), (double) maxH / img.getHeight());
        int w = Math.max(1, (int) (img.getWidth() * ratio));
        int h = Math.max(1, (int) (img.getHeight() * ratio));
        return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }

    private void enregistrer() {
        List<String> erreurs = new ArrayList<>();

        if (tfMatricule.getText().isBlank()) erreurs.add("Matricule obligatoire");
        if (tfNom.getText().isBlank()) erreurs.add("Nom obligatoire");
        if (tfPrenoms.getText().isBlank()) erreurs.add("Prénoms obligatoires");
        if (!rbMasculin.isSelected() && !rbFeminin.isSelected()) erreurs.add("Sexe obligatoire");

        LocalDate dateNaissance = null;
        if (tfDateNaissance.getText().isBlank()) {
            erreurs.add("Date de naissance obligatoire (jj/mm/aaaa)");
        } else {
            dateNaissance = lireDate();
            if (dateNaissance == null)
                erreurs.add("Date de naissance invalide (format jj/mm/aaaa, ex : 15/03/2005)");
            else if (dateNaissance.isAfter(LocalDate.now()))
                erreurs.add("Date de naissance dans le futur");
        }

        // Email et téléphone : facultatifs, vérifiés seulement s'ils sont remplis
        if (!tfEmail.getText().isBlank()
                && !tfEmail.getText().trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
            erreurs.add("Email invalide (ex : nom@exemple.com)");
        if (!tfTelephone.getText().isBlank() && !telephoneValide(tfTelephone.getText()))
            erreurs.add("Téléphone invalide (8 à 15 chiffres ; espaces, +, - autorisés)");
        if (!tfUrgenceTel.getText().isBlank() && !telephoneValide(tfUrgenceTel.getText()))
            erreurs.add("Téléphone du contact d'urgence invalide (8 à 15 chiffres)");

        if (!erreurs.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez corriger :\n- " + String.join("\n- ", erreurs),
                    "Formulaire incomplet", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> choix = new ArrayList<>();
        for (JCheckBox cb : interets) if (cb.isSelected()) choix.add(cb.getText());

        String horodatage = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        StringBuilder sb = new StringBuilder();
        sb.append("===== FICHE ÉTUDIANT IFRI =====\n");
        sb.append("Enregistré le : ").append(horodatage).append("\n\n");
        sb.append("--- Identité ---\n");
        sb.append("Matricule      : ").append(tfMatricule.getText().trim()).append("\n");
        sb.append("Nom            : ").append(tfNom.getText().trim().toUpperCase()).append("\n");
        sb.append("Prénoms        : ").append(tfPrenoms.getText().trim()).append("\n");
        sb.append("Sexe           : ").append(rbMasculin.isSelected() ? "Masculin" : "Féminin").append("\n");
        sb.append("Né(e) le       : ").append(dateNaissance.format(FORMAT_DATE)).append("\n");
        sb.append("Lieu           : ").append(valeur(tfLieuNaissance)).append("\n");
        sb.append("Nationalité    : ").append(valeur(tfNationalite)).append("\n\n");
        sb.append("--- Contact ---\n");
        sb.append("Email          : ").append(valeur(tfEmail)).append("\n");
        sb.append("Téléphone      : ").append(valeur(tfTelephone)).append("\n");
        sb.append("Adresse        : ").append(valeur(tfAdresse)).append("\n");
        sb.append("Urgence        : ").append(valeur(tfUrgenceNom))
                .append(" (").append(valeur(tfUrgenceTel)).append(")\n\n");
        sb.append("--- Scolarité ---\n");
        sb.append("Filière        : ").append(cbFiliere.getSelectedItem()).append("\n");
        sb.append("Niveau         : ").append(cbNiveau.getSelectedItem()).append("\n");
        sb.append("Année acad.    : ").append(valeur(tfAnneeAcad)).append("\n\n");
        sb.append("--- Divers ---\n");
        sb.append("Intérêts       : ").append(choix.isEmpty() ? "Non renseigné" : String.join(", ", choix)).append("\n");
        sb.append("Observations   : ").append(taObservations.getText().isBlank()
                ? "Non renseigné" : taObservations.getText().trim()).append("\n");

        if (photoChoisie != null) {
            lbPhoto.setText("");
            lbPhoto.setIcon(redimensionner(photoChoisie, 146, 186));
        } else {
            lbPhoto.setIcon(null);
            lbPhoto.setText("Pas de photo");
        }

        taAffichage.setText(sb.toString());
        taAffichage.setCaretPosition(0);
    }

    private String valeur(JTextField tf) {
        return tf.getText().isBlank() ? "Non renseigné" : tf.getText().trim();
    }

    private void effacerAffichage() {
        taAffichage.setText("");
        lbPhoto.setIcon(null);
        lbPhoto.setText("Pas de photo");
    }

    private void reinitialiserFormulaire() {
        tfMatricule.setText("");
        tfNom.setText("");
        tfPrenoms.setText("");
        groupeSexe.clearSelection();
        tfDateNaissance.setText("");
        tfLieuNaissance.setText("");
        tfNationalite.setText("Béninoise");
        tfEmail.setText("");
        tfTelephone.setText("");
        tfAdresse.setText("");
        cbFiliere.setSelectedIndex(0);
        cbNiveau.setSelectedIndex(0);
        tfAnneeAcad.setText("2026-2027");
        tfUrgenceNom.setText("");
        tfUrgenceTel.setText("");
        for (JCheckBox cb : interets) cb.setSelected(false);
        taObservations.setText("");
        photoChoisie = null;
        lbNomPhoto.setText("Aucune photo");
        tfMatricule.requestFocusInWindow();
    }

    private void confirmerQuitter() {
        int rep = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment quitter l'application ?",
                "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (rep == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new FicheEtudiantIFRI().setVisible(true);
        });
    }
}