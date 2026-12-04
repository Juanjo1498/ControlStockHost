package com.stockhost.exception;

import com.stockhost.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Convierte las excepciones de la aplicación en respuestas HTTP con un formato común.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse noEncontrado(RecursoNoEncontradoException ex) {
        return new ErrorResponse(ex.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse reglaNegocio(ReglaNegocioException ex) {
        return new ErrorResponse(ex.getMessage());
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse credenciales(CredencialesInvalidasException ex) {
        return new ErrorResponse(ex.getMessage());
    }

    /** Errores de validación de @Valid: se devuelve la lista de campos incorrectos. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse validacion(MethodArgumentNotValidException ex) {
        List<String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();
        String mensaje = ex.getBindingResult().getFieldErrors().isEmpty()
                ? "Datos no válidos"
                : ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return new ErrorResponse(mensaje, detalles);
    }

    /** JSON mal formado o valor no permitido (p. ej. una unidad que no existe). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse jsonIncorrecto(HttpMessageNotReadableException ex) {
        return new ErrorResponse("El formato de los datos enviados no es correcto");
    }
}
