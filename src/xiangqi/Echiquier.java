package xiangqi;

import xiangqi.pieces.*;

import java.util.List;
import java.util.stream.Stream;

public class Echiquier implements MethodesEchiquier {
    public static final int HEIGHT = 10;
    public static final int WIDTH = 9;

    private Intersection[][] jeu;

    public Echiquier() {
        this.jeu = new Intersection[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                jeu[y][x] = new Intersection();
            }
        }
    }

    @Override
    public void debuter() {
        for (int l = 2; l < HEIGHT - 3; l++) {
            for (int c = 0; c < WIDTH; c++) {
                this.jeu[l][c].setPiece(null);
            }
        }
        for (final Piece.Couleur couleur : Piece.Couleur.values()) {
            final int ligne = couleur == Piece.Couleur.NOIR ? 0 : (HEIGHT - 1);
            this.jeu[ligne][0] = new Intersection(new Char(couleur.letter() + "t1", couleur));
            this.jeu[ligne][1] = new Intersection(new Cavalier(couleur.letter() + "c1", couleur));
            this.jeu[ligne][2] = new Intersection(new Elephant(couleur.letter() + "e1", couleur));
            this.jeu[ligne][3] = new Intersection(new Mandarin(couleur.letter() + "m1", couleur));
            this.jeu[ligne][4] = new Intersection(new Roi(couleur.letter() + "r", couleur));
            this.jeu[ligne][5] = new Intersection(new Mandarin(couleur.letter() + "m2", couleur));
            this.jeu[ligne][6] = new Intersection(new Elephant(couleur.letter() + "e2", couleur));
            this.jeu[ligne][7] = new Intersection(new Cavalier(couleur.letter() + "c2", couleur));
            this.jeu[ligne][8] = new Intersection(new Char(couleur.letter() + "t2", couleur));
            for (int col = 0; col < WIDTH; col += 1) {
                if (Math.abs((WIDTH / 2) - col) == 3) {
                    final int BOMBARDE_ROW = 2;
                    final int ligneBombarde = couleur == Piece.Couleur.NOIR ? BOMBARDE_ROW : (HEIGHT - BOMBARDE_ROW - 1);
                    this.jeu[ligneBombarde][col] = new Intersection(new Bombarde(couleur.letter() + "b" + col, couleur));
                }
                if (col % 2 == 0) {
                    final int PION_ROW = 3;
                    final int lignePion = couleur == Piece.Couleur.NOIR ? PION_ROW : (HEIGHT - PION_ROW - 1);
                    this.jeu[lignePion][col] = new Intersection(new Pion(couleur.letter() + "p" + col, couleur));
                }
            }
        }

    }

    @Override
    public Intersection getIntersection(int ligne, int colonne) {
        if (ligne < 0 || ligne >= HEIGHT || colonne < 0 || colonne >= WIDTH)
            return null;
        return jeu[ligne][colonne];
    }

    @Override
    public boolean cheminPossible(Position depart, Position arrivee) {
        final Piece piece = getIntersection(depart.getLigne(), depart.getColonne()).getPiece();
        return switch (piece.getType()) {
            case BOMBARDE -> cheminPossibleBombarde(depart, arrivee);
            case CAVALIER -> cheminPossibleCavalier(depart, arrivee);
            case CHAR ->
                    (arriveeEstVide(arrivee) || arriveeHasDifferentColorThanDepart(depart, arrivee)) && expectedPiecesDansLeChemin(depart, arrivee, 0);
            case ELEPHANT -> cheminPossibleElephant(depart, arrivee);
            case MANDARIN, ROI, PION -> arriveeEstVide(arrivee) || arriveeHasDifferentColorThanDepart(depart, arrivee);
        };
    }

    private boolean cheminPossibleBombarde(Position depart, Position arrivee) {
        return (expectedPiecesDansLeChemin(depart, arrivee, 1) && arriveeHasDifferentColorThanDepart(depart, arrivee))
                || (expectedPiecesDansLeChemin(depart, arrivee, 0) && arriveeEstVide(arrivee));
    }

    private boolean expectedPiecesDansLeChemin(Position depart, Position arrivee, int expectedNbPieces) {
        int actualNbPieces = countInsideRect(depart, arrivee) - 1;
        // if arrivee est occupée
        if (getIntersection(arrivee.getLigne(), arrivee.getColonne()).estOccupee())
            actualNbPieces -= 1;
        return actualNbPieces == expectedNbPieces;
    }

    private boolean arriveeEstVide(Position arrivee) {
        Intersection arriveeIntersection = getIntersection(arrivee.getLigne(), arrivee.getColonne());
        return !arriveeIntersection.estOccupee();
    }

    private boolean arriveeHasDifferentColorThanDepart(Position depart, Position arrivee) {
        Intersection departIntersection = getIntersection(depart.getLigne(), depart.getColonne());
        Intersection arriveeIntersection = getIntersection(arrivee.getLigne(), arrivee.getColonne());
        final Piece arriveePiece = arriveeIntersection.getPiece();
        if (arriveePiece == null) {
            return false;
        } else {
            return arriveeIntersection.getPiece().getCouleur() != departIntersection.getPiece().getCouleur();
        }
    }

    private boolean cheminPossibleCavalier(Position depart, Position arrivee) {
        final Position diff = arrivee.substract(depart);
        final boolean isVerticalMove = Math.abs(diff.getLigne()) > Math.abs(diff.getColonne());
        if (isVerticalMove) {
            // if is up
            if (diff.getLigne() < 0) {
                // check that nothing is up
                return !getIntersection(depart.getLigne() - 1, depart.getColonne()).estOccupee();
            } else {
                // check that nothing is down
                return !getIntersection(depart.getLigne() + 1, depart.getColonne()).estOccupee();
            }
        } else {
            // if is left
            if (diff.getColonne() < 0) {
                // check that nothing is left
                return !getIntersection(depart.getLigne(), depart.getColonne() - 1).estOccupee();
            } else {
                // check that nothing is right
                return !getIntersection(depart.getLigne(), depart.getColonne() + 1).estOccupee();
            }
        }
    }

    private boolean cheminPossibleElephant(Position depart, Position arrivee) {
        final Position diff = arrivee.substract(depart);
        // is up
        if (diff.getLigne() < 0) {
            // if is up-left
            if (diff.getColonne() < 0) {
                // check that nothing is up-left
                return !getIntersection(depart.getLigne() - 1, depart.getColonne() - 1).estOccupee();
            } else {
                // check that nothing is up-right
                return !getIntersection(depart.getLigne() - 1, depart.getColonne() + 1).estOccupee();
            }
        }
        // is down
        else {
            // if is down-left
            if (diff.getColonne() < 0) {
                // check that nothing is down-left
                return !getIntersection(depart.getLigne() + 1, depart.getColonne() - 1).estOccupee();
            } else {
                // check that nothing is down-right
                return !getIntersection(depart.getLigne() + 1, depart.getColonne() + 1).estOccupee();
            }
        }
    }

    @Override
    public boolean roisNePouvantPasEtreFaceAFace(Position startPos, Position endPos) {
        final Intersection start = getIntersection(startPos.getLigne(), startPos.getColonne());
        final Intersection end = getIntersection(endPos.getLigne(), endPos.getColonne());
        final List<IntersectionAvecPosition> rois = getIntersectionRois();
        final IntersectionAvecPosition rougeAvant = rois.stream().filter(p -> p.intersection.getPiece().getCouleur() == Piece.Couleur.ROUGE).findFirst().orElseThrow();
        final IntersectionAvecPosition noirAvant = rois.stream().filter(p -> p.intersection.getPiece().getCouleur() == Piece.Couleur.NOIR).findFirst().orElseThrow();

        // copy game
        final Echiquier jeuCopy = new Echiquier();
        jeuCopy.getStream().forEach(i -> {
            i.intersection.setPiece(
                    getIntersection(i.position.getLigne(), i.position.getColonne()).getPiece()
            );
        });
        // make move
        {
            final Piece startPiece = start.getPiece();
            jeuCopy.getIntersection(startPos.getLigne(), startPos.getColonne()).setPiece(null);
            jeuCopy.getIntersection(endPos.getLigne(), endPos.getColonne()).setPiece(startPiece);
        }

        // if just moved a king
        if (start.getPiece() instanceof Roi) {
            // get the other king
            final IntersectionAvecPosition other =
                    // if start is noir
                    (start.getPiece().getCouleur() == Piece.Couleur.NOIR)
                            ? rougeAvant // other is red
                            : noirAvant; // else, noir
            // return true if "start" not facing "other"
            final boolean sameColumn = endPos.getColonne() == other.position.getColonne();
            final boolean pieceInBetween = jeuCopy.countInsideRect(endPos, other.position) > 2;
            return !sameColumn || pieceInBetween;
        }
        // if moved something that's not a king
        else {
            // return true if "rouge" not facing "noir"
            final boolean sameColumn = rougeAvant.position.getColonne() == noirAvant.position.getColonne();
            final boolean pieceInBetween = jeuCopy.countInsideRect(rougeAvant.position, noirAvant.position) > 2;
            return !sameColumn || pieceInBetween;
        }
    }

    private List<IntersectionAvecPosition> getIntersectionRois() {
        return getStream().parallel().filter(i -> i.intersection.getPiece() instanceof Roi).limit(2).toList();
    }

    private int countInsideRect(Position a, Position b) {
        final int minLigne = Math.min(a.getLigne(), b.getLigne());
        final int maxLigne = Math.max(a.getLigne(), b.getLigne());
        final int minColonne = Math.min(a.getColonne(), b.getColonne());
        final int maxColonne = Math.max(a.getColonne(), b.getColonne());
        int count = 0;
        for (int l = minLigne; l <= maxLigne; l++) {
            for (int c = minColonne; c <= maxColonne; c++) {
                if (getIntersection(l, c).estOccupee()) {
                    count++;
                }
            }
        }
        return count;
    }

    public Stream<IntersectionAvecPosition> getStream() {
        return Stream.iterate(0, (Integer i) -> i + 1)
                .limit(WIDTH * HEIGHT)
                .map(i -> new IntersectionAvecPosition(
                        getIntersection(i / WIDTH, i % WIDTH),
                        new Position(i / WIDTH, i % WIDTH)
                ));
    }

    public Stream<Intersection> getLigneStream(int ligne) {
        return Stream.iterate(0, (Integer c) -> c + 1).limit(WIDTH).map(c -> getIntersection(ligne, c));
    }

    public Stream<Intersection> getColonneStream(int colonne) {
        return Stream.iterate(0, (Integer l) -> l + 1).limit(HEIGHT).map(l -> getIntersection(l, colonne));
    }
}
