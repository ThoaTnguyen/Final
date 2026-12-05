package edu.cs5800.library.web;

import edu.cs5800.library.application.CatalogService;
import edu.cs5800.library.application.PatronAccountService;
import edu.cs5800.library.application.view.PatronView;
import edu.cs5800.library.web.dto.CreatePatronRequest;
import edu.cs5800.library.web.dto.PaymentRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/patrons")
@Tag(name = "Patrons", description = "Register patrons, read them, take a payment, or deactivate an account.")
public class PatronController {

    private final CatalogService catalog;
    private final PatronAccountService accounts;

    public PatronController(CatalogService catalog, PatronAccountService accounts) {
        this.catalog = catalog;
        this.accounts = accounts;
    }

    @GetMapping
    @Operation(summary = "List patrons", description = "Demo seed: patron-ada, patron-grace, and patron-alan.")
    public List<PatronView> list() {
        return catalog.patrons();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one patron")
    public PatronView one(@Parameter(example = "patron-ada") @PathVariable String id) {
        return catalog.patron(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a patron", description = "Use a new email. ada@shelfwise.test, grace@shelfwise.test, and alan@shelfwise.test already exist.")
    public PatronView create(@Valid @RequestBody CreatePatronRequest request) {
        return catalog.register(request.name(), request.email(), request.membership());
    }

    @PostMapping("/{id}/payments")
    @Operation(summary = "Pay a fine", description = "400 cents is Alan's demo fine after Dune is returned 3 days late. Pay only after that balance exists.")
    public PatronView pay(
            @Parameter(example = "patron-alan") @PathVariable String id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = PaymentRequest.class),
                    examples = @ExampleObject(name = "Pay the $4.00 guest fine", value = "{\"amountCents\":400}")))
            @Valid @RequestBody PaymentRequest request) {
        return accounts.pay(id, request.amountCents());
    }

    @PostMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate a patron", description = "Rejected while the patron still has an open loan.")
    public PatronView deactivate(@Parameter(example = "patron-alan") @PathVariable String id) {
        return accounts.deactivate(id);
    }
}
