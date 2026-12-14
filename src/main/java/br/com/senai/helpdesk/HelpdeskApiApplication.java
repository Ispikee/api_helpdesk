package br.com.senai.helpdesk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * ============================================================================
 *  [FIXO] Classe principal (ponto de partida da aplicação)
 * ============================================================================
 *  O QUE TROCAR NA PROVA:
 *    - só o NOME da classe, se quiser (ex.: BaseApiApplication).
 *      Lembre de trocar também dentro do SpringApplication.run(...).
 *    - o PACOTE (br.com.senai.helpdesk) se mudar o nome do projeto.
 *
 *  POR QUE ELA FICA NO PACOTE "RAIZ":
 *    @SpringBootApplication procura @RestController, @Service, @Repository,
 *    @Configuration... NESTE pacote e nos SUBPACOTES (controller, service...).
 *    Classe fora de br.com.senai.helpdesk.* = o Spring não enxerga.
 *
 *  O QUE ACONTECE AO APERTAR "RUN":
 *    1) conecta no PostgreSQL
 *    2) Flyway roda as migrations pendentes (V1, V2...)
 *    3) Hibernate confere as entidades x tabelas (ddl-auto=validate)
 *    4) Tomcat sobe na porta 8080
 * ============================================================================
 */
@SpringBootApplication
public class HelpdeskApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(HelpdeskApiApplication.class, args);
    }
}
