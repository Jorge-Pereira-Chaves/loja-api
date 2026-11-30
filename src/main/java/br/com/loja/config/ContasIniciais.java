package br.com.loja.config;

import br.com.loja.model.Perfil;
import br.com.loja.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ContasIniciais {
    @Bean
    ApplicationRunner cadastrarContas(
            AuthService auth,
            @Value("${loja.admin.senha}") String senhaAdmin,
            @Value("${loja.comum.senha}") String senhaComum) {
        return args -> {
            auth.cadastrarContaInicial("admin@loja.test", senhaAdmin, Perfil.ADMIN);
            auth.cadastrarContaInicial("cliente@loja.test", senhaComum, Perfil.COMUM);
        };
    }
}
