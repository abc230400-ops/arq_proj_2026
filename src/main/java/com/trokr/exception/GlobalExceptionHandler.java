package com.trokr.exception;

import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import java.util.UUID;

/**
 * Tratamento de exceção MUITO simples de propósito nesta fase do curso:
 * só um handler genérico para "não encontrado". Erros de validação
 * (@Valid) já viram 400 automaticamente pelo Spring, sem código extra.
 * Um tratamento de erros padronizado e mais completo é conteúdo de uma
 * aula futura.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // o metodo problema monta o erro no formato padrão
    private ProblemDetail problema(HttpStatus status, String titulo, String codigo,
            String detalhe, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detalhe);
        pd.setTitle(titulo);
        pd.setType(URI.create("https://trokr.dev/erros/" + codigo.toLowerCase()));
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setProperty("codigo", codigo);
        pd.setProperty("dataHora", Instant.now());
        return pd;
    }

    // mostra o status de cada exceção criada
    @ExceptionHandler(TrokrException.class)
    public ProblemDetail dominio(TrokrException ex, HttpServletRequest req) {
        HttpStatus status = switch (ex) {
            case RecursoNaoEncontradoException e -> HttpStatus.NOT_FOUND;
            case TransicaoInvalidaException e -> HttpStatus.CONFLICT;
            case RegraNegocioException e -> HttpStatus.UNPROCESSABLE_CONTENT;
        };
        return problema(status, status.getReasonPhrase(), ex.getCodigo(), ex.getMessage(), req);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail erroInesperado(Exception ex, HttpServletRequest req) {
        String ocorrencia = UUID.randomUUID().toString();
        log.error("Erro inesperado (ocorrencia {})", ocorrencia, ex);
        ProblemDetail pd = problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "ERRO_INTERNO", "Ocorreu um erro inesperado", req);
        pd.setProperty("ocorrencia", ocorrencia);
        return pd;
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail conflitoConcorrencia(ObjectOptimisticLockingFailureException ex,
            HttpServletRequest req) {
        log.warn("Conflito de concorrência em {}: {}", req.getRequestURI(), ex.getMessage());
        return problema(HttpStatus.CONFLICT, "Conflito de concorrência",
                "PROPOSTA_EM_CONFLITO",
                "A proposta foi alterada por outra requisição. Recarregue e tente novamente.", req);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<Map<String, String>> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> Map.of("campo", erro.getField(),
                        "mensagem", String.valueOf(erro.getDefaultMessage())))
                .toList();

        HttpServletRequest req = ((ServletWebRequest) request).getRequest();
        ProblemDetail pd = problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "VALIDACAO", "Um ou mais campos são inválidos", req);
        pd.setProperty("campos", campos);
        return ResponseEntity.badRequest().body(pd);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {

        if (body instanceof ProblemDetail pd) {
            String codigo = switch (statusCode.value()) {
                case 404 -> "ROTA_NAO_ENCONTRADA";
                case 405 -> "METODO_NAO_SUPORTADO";
                default -> "REQUISICAO_INVALIDA";
            };
            pd.setType(URI.create("https://trokr.dev/erros/" + codigo.toLowerCase()));
            pd.setProperty("codigo", codigo);
            pd.setProperty("dataHora", Instant.now());
        }
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

}