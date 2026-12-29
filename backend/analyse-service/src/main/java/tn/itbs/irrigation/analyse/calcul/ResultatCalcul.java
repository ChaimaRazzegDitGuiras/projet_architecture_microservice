package tn.itbs.irrigation.analyse.calcul;

/**
 * @param besoinNet   eau necessaire a la culture (mm)
 * @param quantiteEau volume a apporter, pertes d'irrigation comprises (m3)
 */
public record ResultatCalcul(double besoinNet, double quantiteEau, String justification) {
}
