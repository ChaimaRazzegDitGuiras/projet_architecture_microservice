package tn.itbs.irrigation.analyse.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.analyse.entities.EvenementTraite;

@Repository
public interface EvenementTraiteRepository extends JpaRepository<EvenementTraite, UUID> {

}
