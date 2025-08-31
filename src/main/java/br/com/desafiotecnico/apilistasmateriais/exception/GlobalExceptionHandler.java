package br.com.desafiotecnico.apilistasmateriais.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Manipulador de exceções global para toda a aplicação.
 * <p>
 * Anotado com {@link ControllerAdvice}, esta classe intercepta exceções lançadas
 * pelos controllers e as traduz em respostas HTTP padronizadas, melhorando a
 * consistência e a clareza dos erros retornados pela API.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Manipula exceções do tipo {@link EntityNotFoundException}, comumente lançadas quando
     * uma entidade não é encontrada no banco de dados (por exemplo, ao buscar uma lista por um código que não existe).
     *
     * @param ex A exceção {@link EntityNotFoundException} capturada.
     * @return Uma resposta com status HTTP 404 (Not Found) e um corpo JSON contendo a mensagem de erro.
     *         Exemplo: {@code {"error": "Lista com o código XYZ não encontrada."}}
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleEntityNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }

    /**
     * Manipula exceções do tipo {@link IllegalArgumentException}, geralmente usadas para indicar
     * que um argumento de método é inválido (por exemplo, tentar adicionar um material que já existe em uma lista).
     *
     * @param ex A exceção {@link IllegalArgumentException} capturada.
     * @return Uma resposta com status HTTP 400 (Bad Request) e um corpo JSON contendo a mensagem de erro.
     *         Exemplo: {@code {"error": "O material já foi adicionado a esta lista."}}
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
    }

    /**
     * Manipula exceções do tipo {@link IllegalStateException}, geralmente lançadas quando uma operação
     * não pode ser executada devido ao estado atual do sistema (por exemplo, tentar excluir um material
     * que ainda está associado a uma lista).
     *
     * @param ex A exceção {@link IllegalStateException} capturada.
     * @return Uma resposta com status HTTP 409 (Conflict) e um corpo JSON contendo a mensagem de erro.
     *         Exemplo: {@code {"error": "Não é possível excluir o material, pois ele está associado a uma ou mais listas."}}
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }

    /**
     * Manipula exceções do tipo {@link MethodArgumentNotValidException}, que ocorrem quando a validação
     * de um DTO anotado com {@code @Valid} falha (por exemplo, um campo obrigatório não é preenchido).
     * <p>
     * Este método é robusto e trata casos onde uma mensagem de erro pode ser nula e também
     * agrupa múltiplas mensagens de erro para o mesmo campo, caso ocorram.
     *
     * @param ex A exceção {@link MethodArgumentNotValidException} capturada.
     * @return Uma resposta com status HTTP 400 (Bad Request) e um corpo JSON contendo um mapa dos campos
     *         que falharam na validação e suas respectivas mensagens de erro.
     *         Exemplo: {@code {"errors": {"titulo": "Título é obrigatório; Título não pode exceder 255 caracteres."}}}
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // Coleta todos os erros de campo e os transforma em um mapa (nomeDoCampo -> mensagemDeErro).
        // O mergeFunction (v1, v2) -> v1 + "; " + v2 é usado para concatenar mensagens de erro
        // caso o mesmo campo tenha múltiplos erros de validação. Também previne NullPointerException.
        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> {
                            String message = fieldError.getDefaultMessage();
                            return message != null ? message : "Valor inválido.";
                        },
                        (existingMessage, newMessage) -> existingMessage + "; " + newMessage
                ));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("errors", errors));
    }
}
