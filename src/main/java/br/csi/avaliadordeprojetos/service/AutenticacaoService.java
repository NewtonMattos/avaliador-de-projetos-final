package br.csi.avaliadordeprojetos.service;

import br.csi.avaliadordeprojetos.model.usuario.Usuario;
import br.csi.avaliadordeprojetos.model.usuario.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/*
    UserDetailsService (Aula 03): o Spring Security chama este método
    no login e o filtro JWT chama a cada requisição com token.
*/
@Service
public class AutenticacaoService implements UserDetailsService {

    private final UsuarioRepository repository;

    public AutenticacaoService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        String loginNormalizado = login == null ? "" : login.trim().toLowerCase();
        Usuario usuario = repository.findByLogin(loginNormalizado)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário ou senha incorretos"));

        return User.withUsername(usuario.getLogin())
                .password(usuario.getSenha())
                .authorities(usuario.getPermissao().name())
                .build();
    }
}
