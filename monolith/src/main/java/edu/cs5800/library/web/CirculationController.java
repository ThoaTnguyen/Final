package edu.cs5800.library.web;

import edu.cs5800.library.application.CatalogService;
import edu.cs5800.library.application.CirculationFacade;
import edu.cs5800.library.application.view.CheckoutView;
import edu.cs5800.library.application.view.HoldView;
import edu.cs5800.library.application.view.LoanView;
import edu.cs5800.library.application.view.RenewView;
import edu.cs5800.library.application.view.ReturnView;
import edu.cs5800.library.web.dto.CheckoutRequest;
import edu.cs5800.library.web.dto.HoldRequest;
import edu.cs5800.library.web.dto.RenewRequest;
import edu.cs5800.library.web.dto.ReturnRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Circulation", description = "Check out, return, renew, and hold.")
public class CirculationController {

    private final CirculationFacade circulation;
    private final CatalogService catalog;

    public CirculationController(CirculationFacade circulation, CatalogService catalog) {
        this.circulation = circulation;
        this.catalog = catalog;
    }

    @PostMapping("/circulation/checkout")
    @Operation(summary = "Check out a copy", description = "Pick an example, then Try it out and Execute. A guest (patron-alan) can hold only one copy.")
    public CheckoutView checkout(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = CheckoutRequest.class),
                    examples = {
                            @ExampleObject(name = "Ada checks out Design Patterns", value = "{\"patronId\":\"patron-ada\",\"copyId\":\"copy-gof-1\"}"),
                            @ExampleObject(name = "Alan checks out Dune", value = "{\"patronId\":\"patron-alan\",\"copyId\":\"copy-dune-1\"}"),
                            @ExampleObject(name = "Alan checks out Clean Code", value = "{\"patronId\":\"patron-alan\",\"copyId\":\"copy-clean-1\"}")
                    }))
            @Valid @RequestBody CheckoutRequest request) {
        return circulation.checkout(request.patronId(), request.copyId());
    }

    @PostMapping("/circulation/return")
    @Operation(summary = "Return a copy", description = "Return the copy that is checked out. A late return charges the patron's fine.")
    public ReturnView returnCopy(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ReturnRequest.class),
                    examples = {
                            @ExampleObject(name = "Return Design Patterns", value = "{\"copyId\":\"copy-gof-1\"}"),
                            @ExampleObject(name = "Return Dune", value = "{\"copyId\":\"copy-dune-1\"}"),
                            @ExampleObject(name = "Return Clean Code", value = "{\"copyId\":\"copy-clean-1\"}")
                    }))
            @Valid @RequestBody ReturnRequest request) {
        return circulation.returnCopy(request.copyId());
    }

    @PostMapping("/circulation/renew")
    @Operation(summary = "Renew a loan", description = "Use the loanId from checkout. Faculty can renew twice. Guests cannot renew.")
    public RenewView renew(@Valid @RequestBody RenewRequest request) {
        return circulation.renew(request.loanId());
    }

    @PostMapping("/circulation/holds")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Place a hold", description = "Hold the title, not the copy. book-gof is the title for copy-gof-1. A hold is allowed only when no copy of that title is on the shelf.")
    public HoldView hold(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = HoldRequest.class),
                    examples = @ExampleObject(
                            name = "Grace waits for Design Patterns",
                            value = "{\"patronId\":\"patron-grace\",\"bookId\":\"book-gof\"}")))
            @Valid @RequestBody HoldRequest request) {
        return circulation.placeHold(request.patronId(), request.bookId());
    }

    @GetMapping("/loans")
    @Operation(summary = "List loans")
    public List<LoanView> loans() {
        return catalog.loans();
    }

    @GetMapping("/holds")
    @Operation(summary = "List holds")
    public List<HoldView> holds() {
        return catalog.holds();
    }
}
