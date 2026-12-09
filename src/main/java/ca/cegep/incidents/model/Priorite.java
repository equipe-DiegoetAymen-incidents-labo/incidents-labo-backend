package ca.cegep.incidents.model;

public enum Priorite {
    BASSE(1, 2, 72),
    MOYENNE(1, 1, 24),
    HAUTE(2, 1, 4);

    private final int facteur;
    private final int diviseur;
    private final int plafond;

    Priorite(int facteur, int diviseur, int plafond) {
        this.facteur = facteur;
        this.diviseur = diviseur;
        this.plafond = plafond;
    }

    public int getFacteur() {
        return facteur;
    }

    public int getDiviseur() {
        return diviseur;
    }

    public int getPlafond() {
        return plafond;
    }
}