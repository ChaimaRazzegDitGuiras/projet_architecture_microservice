package tn.itbs.irrigation.analyse.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.analyse.entities.Parcelle;

@Repository
public interface ParcelleRepository extends JpaRepository<Parcelle, Long> {

}
