package tn.itbs.irrigation.collecte.repositories;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.collecte.dtos.ObservationDto;
import tn.itbs.irrigation.collecte.entities.Observation;

@Repository
public interface ObservationRepository extends JpaRepository<Observation, Long> {

	String FILTRES = """
			 from Observation o join Capteur c on c.id = o.capteurId
			where (:parcelleId is null or c.parcelleId = :parcelleId)
			and (:capteurId is null or o.capteurId = :capteurId)
			and (:debut is null or o.date >= :debut)
			and (:fin is null or o.date <= :fin)""";

	boolean existsByCapteurId(Long capteurId);

	/** Chaque filtre est facultatif : null signifie "tous". Les plus recentes en premier. */
	@Query(value = "select new tn.itbs.irrigation.collecte.dtos.ObservationDto("
			+ "o.id, o.capteurId, o.valeur, o.unite, o.date, c.type, c.parcelleId)" + FILTRES
			+ " order by o.date desc, o.id desc",
			countQuery = "select count(o)" + FILTRES)
	Page<ObservationDto> rechercher(@Param("parcelleId") Long parcelleId, @Param("capteurId") Long capteurId,
			@Param("debut") Instant debut, @Param("fin") Instant fin, Pageable pageable);

}
