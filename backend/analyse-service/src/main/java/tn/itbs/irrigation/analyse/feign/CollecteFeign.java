package tn.itbs.irrigation.analyse.feign;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import tn.itbs.irrigation.analyse.dtos.ObservationDto;

@FeignClient(name = "collecte-service")
public interface CollecteFeign {

	@GetMapping("/api/observations/dernieres")
	List<ObservationDto> dernieres(@RequestParam("parcelleId") Long parcelleId, @RequestParam("jours") int jours);

}
