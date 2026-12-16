package br.csi.avaliadordeprojetos.infra;

import br.csi.avaliadordeprojetos.infra.exception.AcessoNegadoException;
import br.csi.avaliadordeprojetos.infra.exception.ConflitoException;
import br.csi.avaliadordeprojetos.infra.exception.RecursoNaoEncontradoException;
import br.csi.avaliadordeprojetos.infra.exception.RegraNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.NoSuchElementException;

/*
    Tratamento centralizado de erros (Aula 02): cada exceção vira
    um status HTTP correto, sempre com o corpo DadosErro.
*/
@RestControllerAdvice
public class TratadorDeErros {

    // 404 - recurso não existe
    @ExceptionHandler({RecursoNaoEncontradoException.class, NoSuchElementException.class})
    public ResponseEntity<DadosErro> tratar404(RuntimeException ex, HttpServletRequest request) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // 400 - Bean Validation (@Valid) com a lista de campos inválidos
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<DadosErro> tratar400(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<DadosErro.CampoInvalido> campos = ex.getFieldErrors().stream()
                .map(e -> new DadosErro.CampoInvalido(e.getField(), e.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest()
                .body(new DadosErro(HttpStatus.BAD_REQUEST, "Dados inválidos", request.getRequestURI(), campos));
    }

    // 400 - JSON mal formado ou valor de enum inexistente (ex.: "permissao": "ROLE_XYZ")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<DadosErro> tratarJsonInvalido(HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido: confira o JSON e os valores enviados", request);
    }

    // 400 - parâmetro com tipo errado (ex.: /projeto/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<DadosErro> tratarTipoInvalido(MethodArgumentTypeMismatchException ex,
                                                        HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST,
                "Valor inválido para '" + ex.getName() + "': " + ex.getValue(), request);
    }

    // 400 - ordenação por campo que não existe (ex.: ?sort=xyz)
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<DadosErro> tratarOrdenacaoInvalida(PropertyReferenceException ex,
                                                             HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "Campo de ordenação inválido: " + ex.getPropertyName(), request);
    }

    // 400 - mesma situação quando o Spring Data embrulha o erro de ordenação
    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ResponseEntity<DadosErro> tratarUsoInvalido(HttpServletRequest request) {
        return resposta(HttpStatus.BAD_REQUEST, "Parâmetros de consulta inválidos (confira page, size e sort)", request);
    }

    // 401 - login com usuário ou senha errados
    // (BadCredentialsException é uma AuthenticationException)
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<DadosErro> tratar401(HttpServletRequest request) {
        return resposta(HttpStatus.UNAUTHORIZED, "Usuário ou senha incorretos", request);
    }

    // 403 - autenticado, mas sem permissão sobre o recurso
    @ExceptionHandler({AcessoNegadoException.class, AccessDeniedException.class})
    public ResponseEntity<DadosErro> tratar403(RuntimeException ex, HttpServletRequest request) {
        return resposta(HttpStatus.FORBIDDEN, ex.getMessage(), request);
    }

    // 409 - duplicidade ou vínculo que impede a operação
    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<DadosErro> tratar409(ConflitoException ex, HttpServletRequest request) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    // 409 - última barreira: o banco recusou por constraint (unique, FK, check)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<DadosErro> tratarIntegridade(HttpServletRequest request) {
        return resposta(HttpStatus.CONFLICT,
                "A operação viola a integridade dos dados (registro duplicado ou vinculado)", request);
    }

    // 422 - regra de negócio
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<DadosErro> tratar422(RegraNegocioException ex, HttpServletRequest request) {
        return resposta(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), request);
    }

    private ResponseEntity<DadosErro> resposta(HttpStatus status, String mensagem, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new DadosErro(status, mensagem, request.getRequestURI()));
    }
}
