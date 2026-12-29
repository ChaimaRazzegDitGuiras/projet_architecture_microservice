package tn.itbs.irrigation.analyse.calcul;

import java.util.Locale;

import tn.itbs.irrigation.analyse.entities.Parcelle;

/**
 * Bilan hydrique simplifie d'une oliveraie pour les 7 prochains jours.
 * Chaque version est une classe : changer une formule ou une constante impose une nouvelle version,
 * afin que les anciennes recommandations restent explicables.
 */
public abstract class ModeleCalcul {

	public static final int HORIZON_JOURS = 7;
	/** Part de la pluie reellement utile aux racines (hypothese). */
	protected static final double PLUIE_EFFICACE = 0.8;
	/** 1 mm d'eau sur 1 hectare = 10 m3. */
	private static final double M3_PAR_MM_ET_HECTARE = 10;

	public abstract String version();

	public abstract String type();

	public abstract boolean utiliseLeSol();

	public abstract ResultatCalcul calculer(Parcelle parcelle, DonneesHydriques donnees);

	/** ETc = Kc x ET0 x 7 jours, en mm. */
	protected double besoinCulture(Parcelle parcelle, DonneesHydriques donnees) {
		if (donnees.et0Moyenne() == null) {
			throw new DonneesInsuffisantesException(
					"Aucune mesure d'ET0 sur les " + HORIZON_JOURS + " derniers jours : calcul impossible");
		}
		return parcelle.getKc() * donnees.et0Moyenne() * HORIZON_JOURS;
	}

	protected ResultatCalcul resultat(Parcelle parcelle, double bilan, String explication) {
		double besoinNet = Math.max(0, bilan);
		double volume = besoinNet / parcelle.getEfficience() * parcelle.getSurface() * M3_PAR_MM_ET_HECTARE;
		String conclusion = besoinNet == 0
				? " Aucune irrigation n'est nécessaire."
				: texte(" Il manque %.1f mm. Avec une efficience de %.0f %% sur %.2f ha, il faut apporter %.1f m³.",
						besoinNet, parcelle.getEfficience() * 100, parcelle.getSurface(), volume);
		return new ResultatCalcul(arrondir(besoinNet), arrondir(volume), explication + conclusion);
	}

	protected static String texte(String format, Object... valeurs) {
		return String.format(Locale.FRENCH, format, valeurs);
	}

	private static double arrondir(double valeur) {
		return Math.round(valeur * 10) / 10.0;
	}

}
