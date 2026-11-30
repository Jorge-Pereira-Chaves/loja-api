package br.com.loja.service;

import br.com.loja.dto.LoginDto;
import br.com.loja.model.Perfil;
import br.com.loja.model.Usuario;
import br.com.loja.repository.UsuarioRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;

import static br.com.loja.config.SegurancaConfig.EMISSOR;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Service
public class AuthService {
    private static final long DURACAO_SEGUNDOS = 3600;
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager, JwtEncoder jwtEncoder,
                       UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginDto.Response login(LoginDto.Request request) {
        validarTamanhoParaLogin(request.senha());
        var email = request.email().strip().toLowerCase(Locale.ROOT);
        try {
            var autenticado = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, request.senha()));
            var perfil = autenticado.getAuthorities().stream()
                    .map(autoridade -> Perfil.valueOf(autoridade.getAuthority().substring("ROLE_".length())))
                    .findFirst().orElseThrow();
            var agora = Instant.now();
            var claims = JwtClaimsSet.builder()
                    .issuer(EMISSOR)
                    .subject(autenticado.getName())
                    .issuedAt(agora)
                    .expiresAt(agora.plusSeconds(DURACAO_SEGUNDOS))
                    .claim("perfil", perfil.name())
                    .build();
            var parametros = JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims);
            return new LoginDto.Response(jwtEncoder.encode(parametros).getTokenValue(), "Bearer", DURACAO_SEGUNDOS, perfil);
        } catch (AuthenticationException ex) {
            throw credenciaisInvalidas();
        }
    }

    @Transactional
    public void cadastrarContaInicial(String email, String senha, Perfil perfil) {
        if (senha.isBlank() || usuarios.findByEmail(email).isPresent()) {
            return;
        }
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("A senha da conta inicial pode ter no máximo 72 bytes.");
        }
        usuarios.save(new Usuario(email, passwordEncoder.encode(senha), perfil));
    }

    private static void validarTamanhoParaLogin(String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw credenciaisInvalidas();
        }
    }

    private static ResponseStatusException credenciaisInvalidas() {
        return new ResponseStatusException(UNAUTHORIZED, "E-mail ou senha inválidos.");
    }
}
