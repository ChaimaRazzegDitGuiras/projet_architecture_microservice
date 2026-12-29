package tn.itbs.irrigation.collecte.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.collecte.entities.Capteur;
import tn.itbs.irrigation.collecte.entities.TypeCapteur;

@Repository
public interface CapteurRepository extends JpaRepository<Capteur, Long> {

	/** Chaque filtre est facultatif : null signifie "tous". */
	@Query("""
			select c from Capteur c
			where (:type is null or c.type = :type)
			and (:parcelleId is null or c.parcelleId = :parcelleId)
			and (:recherche is null or lower(c.localisation) like lower(concat('%', :recherche, '%')))
			order by c.id""")
	List<Capteur> rechercher(@Param("type") TypeCapteur type, @Param("parcelleId") Long parcelleId,
			@Param("recherche") String recherche);

}
