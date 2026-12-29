package tn.itbs.irrigation.analyse.calcul;

import org.springframework.stereotype.Component;

import tn.itbs.irrigation.analyse.entities.Parcelle;

/**
 * v2 : besoin = ETc - pluie efficace - reserve du sol utilisable sans stress.
 * Seule la pluie tombee apres la mesure du sol est comptee : la mesure contient deja la precedente.
 */
@Component
public class ModeleSolV2 extends ModeleCalcul {

	@Override
	public String version() {
		return "v2";
	}

	@Override
	public String type() {
		return "BILAN_HYDRIQUE_SOL";
	}

	@Override
	public boolean utiliseLeSol() {
		return true;
	}

	@Override
	public ResultatCalcul calculer(Parcelle parcelle, DonneesHydriques donnees) {
		double etc = besoinCulture(parcelle, donnees);
		if (donnees.humiditeSol() == null) {
			throw new DonneesInsuffisantesException("Aucune mesure d'humidité du sol sur les " + HORIZON_JOURS
					+ " derniers jours : utilisez le modèle v1");
		}
		double pluieUtile = PLUIE_EFFICACE * donnees.pluieApresMesureSol();
		double reserve = reserveUtilisable(parcelle, donnees.humiditeSol());
		String sol = reserve >= 0
				? texte("Le sol (%.1f %% d'humidité) contient encore %.1f mm utilisables.", donnees.humiditeSol(),
						reserve)
				: texte("Le sol (%.1f %% d'humidité) est sous le seuil de stress : il faut aussi combler %.1f mm.",
						donnees.humiditeSol(), -reserve);
		return resultat(parcelle, etc - pluieUtile - reserve, texte(
				"Sur %d jours, les oliviers consommeront %.1f mm (Kc %.2f × ET0 %.1f mm/jour). "
						+ "La pluie tombée depuis la mesure du sol apporte %.1f mm utiles. ",
				HORIZON_JOURS, etc, parcelle.getKc(), donnees.et0Moyenne(), pluieUtile) + sol);
	}

	/** Eau (mm) au-dessus du seuil de stress ; negative si le sol est deja trop sec. */
	private double reserveUtilisable(Parcelle parcelle, double humidite) {
		double capacite = parcelle.getCapaciteChamp();
		double seuil = capacite - parcelle.getFractionEpuisement() * (capacite - parcelle.getPointFletrissement());
		// Au-dela de la capacite au champ, l'eau s'infiltre et n'est plus disponible
		double humiditeUtile = Math.min(humidite, capacite);
		// 1 % d'humidite sur 1 m de sol = 10 mm d'eau
		return (humiditeUtile - seuil) * 10 * parcelle.getProfondeurRacines();
	}

}
