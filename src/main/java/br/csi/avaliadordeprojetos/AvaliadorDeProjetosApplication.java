package br.csi.avaliadordeprojetos;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "API Avaliador de Projetos",
                version = "1.0.0",
                description = """
                        API REST para cadastrar projetos acadêmicos, vincular alunos e registrar \
                        as avaliações feitas pelos professores, com nota final, resultado e ranking.

                        **Como usar:** faça `POST /login` (ex.: `admin@teste` / `123456`), copie o \
                        `token` e clique em **Authorize** para colar o token.""",
                contact = @Contact(name = "Newton Mattos", url = "https://github.com/NewtonMattos")
        ),
        // todos os endpoints usam o token JWT, menos os marcados como públicos
        security = @SecurityRequirement(name = "bearer-key")
)
@SecurityScheme(name = "bearer-key", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class AvaliadorDeProjetosApplication {

    public static void main(String[] args) {
        SpringApplication.run(AvaliadorDeProjetosApplication.class, args);
    }
}
