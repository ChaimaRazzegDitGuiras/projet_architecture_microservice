package tn.itbs.irrigation.analyse.services;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.analyse.calcul.DonneesHydriques;
import tn.itbs.irrigation.analyse.calcul.DonneesInsuffisantesException;
import tn.itbs.irrigation.analyse.calcul.ModeleCalcul;
import tn.itbs.irrigation.analyse.calcul.ResultatCalcul;
import tn.itbs.irrigation.analyse.dtos.ComparaisonDto;
import tn.itbs.irrigation.analyse.dtos.ObservationsRecues;
import tn.itbs.irrigation.analyse.dtos.RecommandationDto;
import tn.itbs.irrigation.analyse.entities.Fiabilite;
import tn.itbs.irrigation.analyse.entities.Parcelle;
import tn.itbs.irrigation.analyse.entities.Recommandation;
import tn.itbs.irrigation.analyse.repositories.RecommandationRepository;

@Service
@RequiredArgsConstructor
public class RecommandationService {

	/** Au-dela, une mesure est consideree comme ancienne. */
	private static final Duration AGE_MAXIMAL = Duration.ofHours(48);

	private final List<ModeleCalcul> modeles;
	private final ParcelleService parcelleService;
	private final CollecteService collecteService;
	private final RecommandationRepository recommandationRepository;

	public RecommandationDto generer(Long parcelleId, String version) {
		ModeleCalcul modele = modeles.stream().filter(m -> m.version().equals(version)).findFirst().orElseThrow(
				() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Modèle inconnu : " + version));
		Parcelle parcelle = parcelleService.trouver(parcelleId);
		ObservationsRecues recues = collecteService.dernieresObservations(parcelleId);
		DonneesHydriques donnees = DonneesHydriques.depuis(recues.observations());

		ResultatCalcul resultat;
		try {
			resultat = modele.calculer(parcelle, donnees);
		} catch (DonneesInsuffisantesException e) {
			if (recues.copieLocale()) {
				throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
						"Le service Collecte est indisponible et les copies locales ne suffisent pas. " + e.getMessage(), e);
			}
			throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage(), e);
		}
		String avertissement = avertissement(modele, donnees, recues.copieLocale());

		Recommandation recommandation = new Recommandation();
		recommandation.setParcelleId(parcelleId);
		recommandation.setQuantiteEau(resultat.quantiteEau());
		recommandation.setJustification(resultat.justification() + avertissement);
		recommandation.setDateCalcul(Instant.now());
		recommandation.setVersionModele(version);
		recommandation.setFiabilite(fiabilite(avertissement));
		recommandation.setParametresUtilises(parametres(parcelle, donnees));
		return RecommandationDto.toDto(recommandationRepository.save(recommandation));
	}

	/** Calcule avec chaque modele, sans rien enregistrer. */
	public List<ComparaisonDto> comparer(Long parcelleId) {
		Parcelle parcelle = parcelleService.trouver(parcelleId);
		ObservationsRecues recues = collecteService.dernieresObservations(parcelleId);
		DonneesHydriques donnees = DonneesHydriques.depuis(recues.observations());
		return modeles.stream().sorted(Comparator.comparing(ModeleCalcul::version))
				.map(modele -> comparer(modele, parcelle, donnees, recues.copieLocale())).toList();
	}

	public Page<RecommandationDto> historique(Long parcelleId, Pageable pageable) {
		return recommandationRepository.rechercher(parcelleId, pageable).map(RecommandationDto::toDto);
	}

	public RecommandationDto consulter(Long id) {
		return recommandationRepository.findById(id).map(RecommandationDto::toDto).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recommandation introuvable : " + id));
	}

	private ComparaisonDto comparer(ModeleCalcul modele, Parcelle parcelle, DonneesHydriques donnees,
			boolean copieLocale) {
		try {
			ResultatCalcul resultat = modele.calculer(parcelle, donnees);
			String avertissement = avertissement(modele, donnees, copieLocale);
			return new ComparaisonDto(modele.version(), resultat.quantiteEau(), resultat.besoinNet(),
					fiabilite(avertissement), resultat.justification() + avertissement);
		} catch (DonneesInsuffisantesException e) {
			return new ComparaisonDto(modele.version(), null, null, null, e.getMessage());
		}
	}

	/** Texte vide si les mesures sont recentes et viennent directement de Collecte. */
	private String avertissement(ModeleCalcul modele, DonneesHydriques donnees, boolean copieLocale) {
		Instant plusAncienne = modele.utiliseLeSol() && donnees.dateHumidite().isBefore(donnees.dateEt0())
				? donnees.dateHumidite()
				: donnees.dateEt0();
		Duration age = Duration.between(plusAncienne, Instant.now());
		if (copieLocale) {
			return " Attention, fiabilité dégradée : le service Collecte est indisponible, le calcul utilise des copies"
					+ " locales (mesure la plus ancienne : " + age.toHours() + " h).";
		}
		return age.compareTo(AGE_MAXIMAL) > 0
				? " Attention, fiabilité dégradée : une mesure date de " + age.toHours() + " h."
				: "";
	}

	private Fiabilite fiabilite(String avertissement) {
		return avertissement.isEmpty() ? Fiabilite.NORMALE : Fiabilite.DEGRADEE;
	}

	private String parametres(Parcelle p, DonneesHydriques d) {
		return String.format(Locale.ROOT,
				"ET0=%s mm/jour (%s); pluie=%s mm; humidite=%s %% (%s); pluieApresMesureSol=%s mm; Kc=%s; "
						+ "racines=%s m; capacite=%s %%; fletrissement=%s %%; p=%s; efficience=%s; surface=%s ha",
				d.et0Moyenne(), d.dateEt0(), d.pluie(), d.humiditeSol(), d.dateHumidite(), d.pluieApresMesureSol(),
				p.getKc(), p.getProfondeurRacines(), p.getCapaciteChamp(), p.getPointFletrissement(),
				p.getFractionEpuisement(), p.getEfficience(), p.getSurface());
	}

}
