package tn.itbs.irrigation.analyse.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.analyse.entities.ObservationLocale;

@Repository
public interface ObservationLocaleRepository extends JpaRepository<ObservationLocale, Long> {

}
