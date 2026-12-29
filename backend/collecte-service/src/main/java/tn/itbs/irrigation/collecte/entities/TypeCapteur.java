package tn.itbs.irrigation.collecte.entities;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Types de capteurs d'une oliveraie, avec leur unite et leurs valeurs plausibles. */
@Getter
@RequiredArgsConstructor
public enum TypeCapteur {

	HUMIDITE_SOL("%", 0, 100),
	PLUVIOMETRE("mm", 0, 500),
	STATION_ET0("mm/jour", 0, 20);

	private final String unite;
	private final double min;
	private final double max;

	public boolean accepte(double valeur) {
		return valeur >= min && valeur <= max;
	}

}
