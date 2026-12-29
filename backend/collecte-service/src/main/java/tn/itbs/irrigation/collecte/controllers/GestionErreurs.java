package tn.itbs.irrigation.collecte.controllers;

import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Toutes les erreurs ont le meme format JSON ; le champ "detail" contient le message a afficher. */
@RestControllerAdvice
public class GestionErreurs extends ResponseEntityExceptionHandler {

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		String detail = ex.getBindingResult().getFieldErrors().stream()
				.map(erreur -> erreur.getField() + " : " + erreur.getDefaultMessage())
				.sorted()
				.collect(Collectors.joining(" ; "));
		ex.getBody().setDetail(detail);
		return handleExceptionInternal(ex, ex.getBody(), headers, status, request);
	}

}
