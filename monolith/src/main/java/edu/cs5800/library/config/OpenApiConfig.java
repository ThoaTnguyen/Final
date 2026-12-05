package edu.cs5800.library.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger labels only. This class does not take part in checkout, fines, or any other desk rule.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shelfwiseOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Shelfwise Library Circulation")
                        .version("1.0.0")
                        .description("Part 1 monolith. The demo seed is already loaded: "
                                + "patron-ada (faculty), patron-grace (student), patron-alan (guest), "
                                + "copy-gof-1 (Design Patterns, book-gof), copy-dune-1 (Dune, book-dune), "
                                + "copy-clean-1 (Clean Code, book-clean)."))
                .tags(List.of(
                        new Tag().name("Patrons").description("Register patrons, read them, take a payment, or deactivate an account."),
                        new Tag().name("Catalog").description("Books and shelf copies."),
                        new Tag().name("Circulation").description("Check out, return, renew, and hold."),
                        new Tag().name("Reports").description("Membership rules, audit log, notices, and printed reports."),
                        new Tag().name("Admin").description("Desk clock and the command history.")));
    }
}
