package tn.itbs.irrigation.analyse.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.analyse.entities.Recommandation;

@Repository
public interface RecommandationRepository extends JpaRepository<Recommandation, Long> {

	boolean existsByParcelleId(Long parcelleId);

	/** parcelleId null signifie "toutes les parcelles". Les plus recentes en premier. */
	@Query("""
			select r from Recommandation r where (:parcelleId is null or r.parcelleId = :parcelleId)
			order by r.dateCalcul desc, r.id desc""")
	Page<Recommandation> rechercher(@Param("parcelleId") Long parcelleId, Pageable pageable);

}
