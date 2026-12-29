package tn.itbs.irrigation.analyse.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.analyse.entities.Modele;

@Repository
public interface ModeleRepository extends JpaRepository<Modele, Long> {

	boolean existsByVersion(String version);
}
