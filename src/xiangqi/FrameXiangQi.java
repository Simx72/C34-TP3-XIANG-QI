package xiangqi;

import org.jetbrains.annotations.NotNull;
import xiangqi.pieces.Bombarde;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class FrameXiangQi extends JFrame {
    private JPanel contentPane;
    JPanel panelConteneur;
    JLabel labelImage, labelCouleur;
    JLabel[][] grille; //90 JLabels transparents s'apparentant aux intersections
    JPanel panelNoirs, panelRouges, panelControle;
    JButton boutonDebuter, boutonRecommencer;
    Ecouteur ec;
    Echiquier echiquier; //échiquier faisant le lien avec la logique du jeu


    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        try {
//            UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");
        } catch (Throwable e) {
            e.printStackTrace(System.err);
        }
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    FrameXiangQi frame = new FrameXiangQi();
                    frame.setVisible(true);
                    frame.setDefaultCloseOperation(EXIT_ON_CLOSE);
                } catch (Exception e) {
                    e.printStackTrace(System.err);
                }
            }
        });
    }

    /**
     * constructeur
     */
    public FrameXiangQi() {

        echiquier = new Echiquier(); //création de l'échiquier et des 90 JLabels
        grille = new JLabel[10][9];

        setTitle("XiangQi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 936, 789);
        contentPane = new JPanel();
        contentPane.setBackground(new Color(255, 228, 196));
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        panelConteneur = new JPanel();
        panelConteneur.setBackground(new Color(255, 228, 196));
        panelConteneur.setBounds(26, 105, 675, 653);
        panelConteneur.setLayout(new GridLayout(10, 9, 0, 0));
        panelConteneur.setOpaque(false);
        contentPane.add(panelConteneur);

        labelImage = new JLabel("");
        labelImage.setBounds(30, 115, 690, 627);
        contentPane.add(labelImage);
        labelImage.setIcon((new ImageIcon("fond2.png")));

        panelNoirs = new JPanel();
        panelNoirs.setBackground(UIManager.getColor("CheckBox.darkShadow"));
        panelNoirs.setBackground(new Color(54, 54, 54));
        panelNoirs.setBorder(new LineBorder(new Color(0, 0, 0), 1, true));
        panelNoirs.setBounds(772, 77, 68, 751);
        contentPane.add(panelNoirs);

        panelRouges = new JPanel();
        panelRouges.setBackground(new Color(255, 102, 102));
        panelRouges.setBorder(new LineBorder(new Color(0, 0, 0), 1, true));
        panelRouges.setBounds(850, 77, 68, 751);
        contentPane.add(panelRouges);

        panelControle = new JPanel();
        panelControle.setBackground(new Color(255, 228, 196));
        panelControle.setBorder(new LineBorder(new Color(0, 0, 0), 1, true));
        panelControle.setBounds(0, 11, 918, 58);
        contentPane.add(panelControle);
        panelControle.setLayout(null);

        boutonRecommencer = new JButton("Recommencer");
        boutonRecommencer.setBounds(744, 22, 152, 23);
        boutonRecommencer.setBackground(new Color(255, 239, 213));
        boutonRecommencer.setContentAreaFilled(false);
        boutonRecommencer.setOpaque(true);
        panelControle.add(boutonRecommencer);
        boutonRecommencer.setFont(new Font("Tahoma", Font.BOLD, 15));

        boutonDebuter = new JButton("Débuter");
        boutonDebuter.setBackground(new Color(255, 239, 213));
        boutonDebuter.setBounds(610, 22, 119, 23);
        boutonDebuter.setContentAreaFilled(false);
        boutonDebuter.setOpaque(true);
        panelControle.add(boutonDebuter);
        boutonDebuter.setFont(new Font("Tahoma", Font.BOLD, 15));
        labelCouleur = new JLabel("");
        labelCouleur.setBackground(new Color(255, 239, 213));
        labelCouleur.setOpaque(true);
        labelCouleur.setBounds(53, 11, 475, 41);

        panelControle.add(labelCouleur);
        labelCouleur.setFont(new Font("Tahoma", Font.BOLD, 20));

        //gestion des événements
        ec = new Ecouteur();
        for (int i = 0; i < 10; i++)
            for (int j = 0; j < 9; j++) {
                grille[i][j] = new JLabel();
                grille[i][j].addMouseListener(ec);
                panelConteneur.add(grille[i][j]);
                grille[i][j].setHorizontalAlignment(SwingConstants.CENTER);
            }
        boutonDebuter.addMouseListener(ec);
        boutonRecommencer.addMouseListener(ec);


    }

    void showFinDePartieMessage(Piece.Couleur gagnant) {

        JOptionPane.showMessageDialog(this, "Fin de la partie. Les " + switch (gagnant) {
            case ROUGE -> "rouges";
            case NOIR -> "noirs";
        } + " on gagné.");
    }

    ImageIcon makeImageFromPiece(Piece piece) {
        return switch (piece.getCouleur()) {
            case NOIR -> switch (piece.getType()) {
                case BOMBARDE -> new ImageIcon("icones/bombardeNoir.png");
                case CAVALIER -> new ImageIcon("icones/cavalierNoir.png");
                case CHAR -> new ImageIcon("icones/charNoir.png");
                case ELEPHANT -> new ImageIcon("icones/elephantNoir.png");
                case MANDARIN -> new ImageIcon("icones/mandarinNoir.png");
                case PION -> new ImageIcon("icones/pionNoir.png");
                case ROI -> new ImageIcon("icones/roiNoir.png");
            };
            case ROUGE -> switch (piece.getType()) {
                case BOMBARDE -> new ImageIcon("icones/bombardeRouge.png");
                case CAVALIER -> new ImageIcon("icones/cavalierRouge.png");
                case CHAR -> new ImageIcon("icones/charRouge.png");
                case ELEPHANT -> new ImageIcon("icones/elephantRouge.png");
                case MANDARIN -> new ImageIcon("icones/mandarinRouge.png");
                case PION -> new ImageIcon("icones/pionRouge.png");
                case ROI -> new ImageIcon("icones/roiRouge.png");
            };
        };
    }

    void makeUiMatchEchiquier() {
        for (int line = 0; line < Echiquier.HEIGHT; line++) {
            for (int col = 0; col < Echiquier.WIDTH; col++) {
                final Piece piece = echiquier.getIntersection(line, col).getPiece();
                if (piece == null) {
                    grille[line][col].setIcon(null);
                } else {
                    final ImageIcon image = makeImageFromPiece(piece);
                    grille[line][col].setIcon(image);
                }
            }
        }
    }

    void placeInitialBoard() {
        echiquier.debuter();
        makeUiMatchEchiquier();
    }


    private class Ecouteur extends MouseAdapter {
        int ligneClic, colonneClic; // dernière ligne et dernière colonne cliquée

        Piece pieceTampon, pieceEnlevee; // pièce que je suis en train de déplacer
        ImageIcon iconeTampon; // équivalent de pieceTampon pour l'aspect graphique
        Position depart, arrivee;
        String couleurControle; //valeur rouge ou noir


        boolean turnOfRed = true;

        void updateLabelCouleur() {
            if (turnOfRed) {
                labelCouleur.setText("Tour des rouges");
            } else {
                labelCouleur.setText("Tour des noirs");
            }
        }

        boolean finDeLaPartie = false;

        public void reset() {
            echiquier = new Echiquier();
            pieceTampon = null;
            iconeTampon = null;
            panelNoirs.removeAll();
            panelRouges.removeAll();
            finDeLaPartie = false;
            turnOfRed = true;
            placeInitialBoard();
            updateLabelCouleur();
        }

        JLabel makeLabelFromPiece(Piece piece) {
            ImageIcon image = makeImageFromPiece(piece);
            JLabel label = new JLabel("");
            label.setIcon(image);
            return label;
        }

        void addToCorrespondingPanel(Piece piece) {
            final JLabel label = makeLabelFromPiece(piece);
            final JPanel panel = switch (piece.getCouleur()) {
                case ROUGE -> panelRouges;
                case NOIR -> panelNoirs;
            };
            panel.add(label);
            panel.updateUI();
        }

        /**
         * Takes a piece and puts it on the tampon. It won't really remove the piece from the game
         */
        void setPieceTampon(@NotNull Position position) {
            Intersection inter = echiquier.getIntersection(position.getLigne(), position.getColonne());
            if (inter.estOccupee()) {
                pieceTampon = inter.getPiece();
            }
        }

        void takeIcone(@NotNull Position position) {
            iconeTampon = (ImageIcon) grille[position.getLigne()][position.getColonne()].getIcon();
            grille[position.getLigne()][position.getColonne()].setIcon(null);
        }

        boolean moveIsCorrect(@NotNull Position depart, @NotNull Position arrivee) {
            return moveIsAlmostCorrect(depart, arrivee) && echiquier.roisNePouvantPasEtreFaceAFace(depart, arrivee);
        }

        boolean moveIsAlmostCorrect(@NotNull Position depart, @NotNull Position arrivee) {
            if (depart.equals(arrivee)) {
                return false;
            }
            return pieceTampon.estValide(depart, arrivee) && echiquier.cheminPossible(depart, arrivee);
        }

        void removeDepart() {
            Intersection inter = echiquier.getIntersection(depart.getLigne(), depart.getColonne());
            if (inter.estOccupee()) {
                inter.setPiece(null);
            }
        }

        /**
         * If a piece in the tampon, place it in the said position
         */
        void placePiece(@NotNull Position position) {
            if (pieceTampon != null) {
                Intersection inter = echiquier.getIntersection(position.getLigne(), position.getColonne());
                inter.setPiece(pieceTampon);
                pieceTampon = null;
            }
        }

        void placeIcone(@NotNull Position position) {
            if (iconeTampon != null) {
                grille[position.getLigne()][position.getColonne()].setIcon(iconeTampon);
                iconeTampon = null;
            }
        }

        Piece pieceAt(@NotNull Position position) {
            Intersection inter = echiquier.getIntersection(position.getLigne(), position.getColonne());
            if (inter.estOccupee()) {
                return inter.getPiece();
            } else {
                return null;
            }
        }

        boolean pieceIsInItsTurn(@NotNull Piece piece) {
            Piece.Couleur couleur = piece.getCouleur();
            return (turnOfRed && couleur == Piece.Couleur.ROUGE) || (!turnOfRed && couleur == Piece.Couleur.NOIR);
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            if (e.getSource() == boutonDebuter) {
                //#1
                reset();
            } else if (e.getSource() == boutonRecommencer) {
                //#2
                reset();
            } else if (!finDeLaPartie) // il s'agit d'un label / intersection
            {
                //trouver lequel
                for (int i = 0; i < 10; i++) {
                    for (int j = 0; j < 9; j++) {
                        if (e.getSource() == grille[i][j]) {
                            ligneClic = i;
                            colonneClic = j;
                        }
                    }
                }
                System.out.println("Clicked l" + ligneClic + " c" + colonneClic);
                // #3
                // 1er cas : clique sur une intersection occupee , tampon vide : cas Depart
                if (echiquier.getIntersection(ligneClic, colonneClic).estOccupee() && pieceTampon == null) {
                    depart = new Position(ligneClic, colonneClic);
                    Piece pieceAtDepart = pieceAt(depart);
                    assert pieceAtDepart != null;
                    if (pieceIsInItsTurn(pieceAtDepart)) {
                        setPieceTampon(depart);
                        takeIcone(depart);
                    }
                }
                // 2éme cas : clique sur une case vide ; tampon plein cas d'arrivee,
                else if (!echiquier.getIntersection(ligneClic, colonneClic).estOccupee() && pieceTampon != null) {
                    arrivee = new Position(ligneClic, colonneClic);
                    if (moveIsCorrect(depart, arrivee)) {
                        removeDepart();
                        placePiece(arrivee);
                        placeIcone(arrivee);
                        turnOfRed = !turnOfRed;
                    } else {
                        pieceTampon = null;
                        placeIcone(depart);
                    }
                }
                // 3éme cas : clique sur une case occupee et tampon plein : case d arrivee /capture ( peut-etre piece qui ne bouge pas )
                else if (echiquier.getIntersection(ligneClic, colonneClic).estOccupee() && pieceTampon != null) {
                    arrivee = new Position(ligneClic, colonneClic);
                    final Piece capturedPiece = pieceAt(arrivee);
                    assert capturedPiece != null;
                    final boolean isMoveCorrect = capturedPiece.getType() == Piece.Type.ROI ? moveIsAlmostCorrect(depart, arrivee) : moveIsCorrect(depart, arrivee);
                    if (isMoveCorrect) {
                        removeDepart();
                        addToCorrespondingPanel(capturedPiece);
                        placePiece(arrivee);
                        placeIcone(arrivee);
                        turnOfRed = !turnOfRed;
                        if (capturedPiece.getType() == Piece.Type.ROI) {
                            showFinDePartieMessage(capturedPiece.getCouleur() == Piece.Couleur.NOIR ? Piece.Couleur.ROUGE : Piece.Couleur.NOIR);
                            finDeLaPartie = true;
                        }
                    } else {
                        pieceTampon = null;
                        placeIcone(depart);
                    }
                }

                updateLabelCouleur();

            }
        }


    }


}


			
		
		
	

