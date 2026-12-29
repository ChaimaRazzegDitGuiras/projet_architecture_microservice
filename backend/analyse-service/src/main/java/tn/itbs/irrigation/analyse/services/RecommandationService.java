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
		DonneesHydriques donnees = DonneesHydriques.depuis(collecteService.dernieresObservations(parcelleId));

		ResultatCalcul resultat;
		try {
			resultat = modele.calculer(parcelle, donnees);
		} catch (DonneesInsuffisantesException e) {
			throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage(), e);
		}
		Fiabilite fiabilite = fiabilite(modele, donnees);

		Recommandation recommandation = new Recommandation();
		recommandation.setParcelleId(parcelleId);
		recommandation.setQuantiteEau(resultat.quantiteEau());
		recommandation.setJustification(resultat.justification() + (fiabilite == Fiabilite.DEGRADEE
				? " Attention, fiabilité dégradée : certaines mesures datent de plus de 48 heures."
				: ""));
		recommandation.setDateCalcul(Instant.now());
		recommandation.setVersionModele(version);
		recommandation.setFiabilite(fiabilite);
		recommandation.setParametresUtilises(parametres(parcelle, donnees));
		return RecommandationDto.toDto(recommandationRepository.save(recommandation));
	}

	/** Calcule avec chaque modele, sans rien enregistrer. */
	public List<ComparaisonDto> comparer(Long parcelleId) {
		Parcelle parcelle = parcelleService.trouver(parcelleId);
		DonneesHydriques donnees = DonneesHydriques.depuis(collecteService.dernieresObservations(parcelleId));
		return modeles.stream().sorted(Comparator.comparing(ModeleCalcul::version))
				.map(modele -> comparer(modele, parcelle, donnees)).toList();
	}

	public Page<RecommandationDto> historique(Long parcelleId, Pageable pageable) {
		return recommandationRepository.rechercher(parcelleId, pageable).map(RecommandationDto::toDto);
	}

	public RecommandationDto consulter(Long id) {
		return recommandationRepository.findById(id).map(RecommandationDto::toDto).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recommandation introuvable : " + id));
	}

	private ComparaisonDto comparer(ModeleCalcul modele, Parcelle parcelle, DonneesHydriques donnees) {
		try {
			ResultatCalcul resultat = modele.calculer(parcelle, donnees);
			return new ComparaisonDto(modele.version(), resultat.quantiteEau(), resultat.besoinNet(),
					fiabilite(modele, donnees), resultat.justification());
		} catch (DonneesInsuffisantesException e) {
			return new ComparaisonDto(modele.version(), null, null, null, e.getMessage());
		}
	}

	private Fiabilite fiabilite(ModeleCalcul modele, DonneesHydriques donnees) {
		Instant limite = Instant.now().minus(AGE_MAXIMAL);
		boolean ancienne = donnees.dateEt0().isBefore(limite)
				|| modele.utiliseLeSol() && donnees.dateHumidite().isBefore(limite);
		return ancienne ? Fiabilite.DEGRADEE : Fiabilite.NORMALE;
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
