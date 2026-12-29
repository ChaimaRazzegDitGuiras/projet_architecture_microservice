package tn.itbs.irrigation.analyse.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.analyse.calcul.ModeleCalcul;
import tn.itbs.irrigation.analyse.entities.Modele;
import tn.itbs.irrigation.analyse.repositories.ModeleRepository;

/** Enregistre dans la base chaque version de modele presente dans le code. */
@Component
@RequiredArgsConstructor
public class ModelesInitiaux implements ApplicationRunner {

	private final List<ModeleCalcul> modeles;
	private final ModeleRepository modeleRepository;

	@Override
	public void run(ApplicationArguments args) {
		for (ModeleCalcul calcul : modeles) {
			if (!modeleRepository.existsByVersion(calcul.version())) {
				Modele modele = new Modele();
				modele.setType(calcul.type());
				modele.setVersion(calcul.version());
				modele.setDateApprentissage(LocalDate.now());
				modeleRepository.save(modele);
			}
		}
	}

}
