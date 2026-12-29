package tn.itbs.irrigation.analyse.calcul;

import org.springframework.stereotype.Component;

import tn.itbs.irrigation.analyse.entities.Parcelle;

/** v1 : besoin = ETc - pluie efficace. L'eau deja presente dans le sol est ignoree. */
@Component
public class ModeleClimatiqueV1 extends ModeleCalcul {

	@Override
	public String version() {
		return "v1";
	}

	@Override
	public String type() {
		return "BILAN_HYDRIQUE_CLIMATIQUE";
	}

	@Override
	public boolean utiliseLeSol() {
		return false;
	}

	@Override
	public ResultatCalcul calculer(Parcelle parcelle, DonneesHydriques donnees) {
		double etc = besoinCulture(parcelle, donnees);
		double pluieUtile = PLUIE_EFFICACE * donnees.pluie();
		return resultat(parcelle, etc - pluieUtile, texte(
				"Sur %d jours, les oliviers consommeront %.1f mm (Kc %.2f × ET0 %.1f mm/jour). "
						+ "La pluie récente apporte %.1f mm utiles.",
				HORIZON_JOURS, etc, parcelle.getKc(), donnees.et0Moyenne(), pluieUtile));
	}

}
