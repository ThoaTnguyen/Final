package edu.cs5800.library;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.cs5800.library.config.LibraryMaintenance;
import edu.cs5800.library.domain.MembershipType;
import edu.cs5800.library.web.dto.CheckoutRequest;
import edu.cs5800.library.web.dto.CreateBookRequest;
import edu.cs5800.library.web.dto.CreatePatronRequest;
import edu.cs5800.library.web.dto.HoldRequest;
import edu.cs5800.library.web.dto.PaymentRequest;
import edu.cs5800.library.web.dto.RenewRequest;
import edu.cs5800.library.web.dto.ReturnRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance tests drive the use cases through the HTTP API of the running monolith.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class CirculationAcceptanceTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private LibraryMaintenance maintenance;

    @BeforeEach
    void resetLibrary() {
        maintenance.reset();
    }

    @Test
    void guestCanBorrowOneItemAndIsBlockedFromASecond() throws Exception {
        String guest = createPatron("Alan", MembershipType.GUEST);
        String book = createBook("0441172717", "Dune", "Frank Herbert");
        String first = createCopy(book);
        String secondBook = createBook("0201633612", "Design Patterns", "Gamma");
        String second = createCopy(secondBook);

        ResponseEntity<String> ok = rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(guest, first), String.class);
        assertThat(ok.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(mapper.readTree(ok.getBody()).get("receipt").asText()).contains("Checked out");

        ResponseEntity<String> blocked = rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(guest, second), String.class);
        assertThat(blocked.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(blocked.getBody()).contains("at most 1");
    }

    @Test
    void holdIsClaimedByTheWaitingPatronAfterTheCopyIsReturned() throws Exception {
        String ada = createPatron("Ada", MembershipType.FACULTY);
        String grace = createPatron("Grace", MembershipType.STUDENT);
        String book = createBook("0201633612", "Design Patterns", "Gamma");
        String copy = createCopy(book);

        rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(ada, copy), String.class);
        ResponseEntity<String> hold = rest.postForEntity("/api/circulation/holds", new HoldRequest(grace, book), String.class);
        assertThat(hold.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> returned = rest.postForEntity("/api/circulation/return", new ReturnRequest(copy), String.class);
        assertThat(mapper.readTree(returned.getBody()).get("copyStatus").asText()).isEqualTo("ON_HOLD");

        ResponseEntity<String> stolen = rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(ada, copy), String.class);
        assertThat(stolen.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<String> claimed = rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(grace, copy), String.class);
        assertThat(claimed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(mapper.readTree(claimed.getBody()).get("patronId").asText()).isEqualTo(grace);
    }

    @Test
    void lateGuestReturnAssessesAFineBlocksTheNextLoanAndClearsAfterPayment() throws Exception {
        String guest = createPatron("Alan", MembershipType.GUEST);
        String dune = createBook("0441172717", "Dune", "Frank Herbert");
        String duneCopy = createCopy(dune);
        String other = createBook("0132350882", "Clean Code", "Martin");
        String otherCopy = createCopy(other);

        rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(guest, duneCopy), String.class);
        rest.postForEntity("/api/admin/clock/advance?days=10", null, String.class);

        String overdue = rest.getForObject("/api/reports/overdue", String.class);
        assertThat(overdue).contains("OVERDUE LOANS").contains(duneCopy);

        ResponseEntity<String> returned = rest.postForEntity("/api/circulation/return", new ReturnRequest(duneCopy), String.class);
        JsonNode body = mapper.readTree(returned.getBody());
        assertThat(body.get("fineCents").asInt()).isEqualTo(400);
        assertThat(body.get("receipt").asText()).contains("fine $4.00");

        ResponseEntity<String> blocked = rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(guest, otherCopy), String.class);
        assertThat(blocked.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(blocked.getBody()).contains("Outstanding balance");

        rest.postForEntity("/api/patrons/" + guest + "/payments", new PaymentRequest(400), String.class);
        ResponseEntity<String> allowed = rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(guest, otherCopy), String.class);
        assertThat(allowed.getStatusCode()).isEqualTo(HttpStatus.OK);

        String audit = rest.getForObject("/api/audit", String.class);
        assertThat(audit).contains("FINE_ASSESSED").contains("PAYMENT");
        String notices = rest.getForObject("/api/notices", String.class);
        assertThat(notices).contains("email");
    }

    @Test
    void facultyLoanCanBeRenewedAndASecondRenewalIsAllowedByPolicy() throws Exception {
        String ada = createPatron("Ada", MembershipType.FACULTY);
        String book = createBook("0132350882", "Clean Code", "Martin");
        String copy = createCopy(book);
        JsonNode checkout = mapper.readTree(
                rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(ada, copy), String.class).getBody());
        String loanId = checkout.get("loanId").asText();

        ResponseEntity<String> renewed = rest.postForEntity("/api/circulation/renew", new RenewRequest(loanId), String.class);
        assertThat(renewed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(mapper.readTree(renewed.getBody()).get("renewalCount").asInt()).isEqualTo(1);
        assertThat(mapper.readTree(renewed.getBody()).get("receipt").asText()).contains("Renewed");

        ResponseEntity<String> renewedAgain = rest.postForEntity("/api/circulation/renew", new RenewRequest(loanId), String.class);
        assertThat(renewedAgain.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(mapper.readTree(renewedAgain.getBody()).get("renewalCount").asInt()).isEqualTo(2);

        ResponseEntity<String> blocked = rest.postForEntity("/api/circulation/renew", new RenewRequest(loanId), String.class);
        assertThat(blocked.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(blocked.getBody()).contains("Renewal limit reached");
    }

    @Test
    void checkingOutAnotherCopyLeavesTheReservedCopyOnHold() throws Exception {
        String ada = createPatron("Ada", MembershipType.FACULTY);
        String grace = createPatron("Grace", MembershipType.STUDENT);
        String other = createPatron("Alan", MembershipType.FACULTY);
        String book = createBook("0201633612", "Design Patterns", "Gamma");
        String reserved = createCopy(book);

        rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(ada, reserved), String.class);
        rest.postForEntity("/api/circulation/holds", new HoldRequest(grace, book), String.class);
        rest.postForEntity("/api/circulation/return", new ReturnRequest(reserved), String.class);
        String shelfCopy = createCopy(book);

        ResponseEntity<String> checkout = rest.postForEntity(
                "/api/circulation/checkout", new CheckoutRequest(grace, shelfCopy), String.class);
        assertThat(checkout.getStatusCode()).isEqualTo(HttpStatus.OK);

        JsonNode holds = mapper.readTree(rest.getForObject("/api/holds", String.class));
        assertThat(statusForPatron(holds, grace)).isEqualTo("READY");
        JsonNode reservedCopy = copyById(mapper.readTree(rest.getForObject("/api/copies", String.class)), reserved);
        assertThat(reservedCopy.get("status").asText()).isEqualTo("ON_HOLD");
        assertThat(reservedCopy.get("holdPatronId").asText()).isEqualTo(grace);

        ResponseEntity<String> blocked = rest.postForEntity(
                "/api/circulation/checkout", new CheckoutRequest(other, reserved), String.class);
        assertThat(blocked.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<String> claimed = rest.postForEntity(
                "/api/circulation/checkout", new CheckoutRequest(grace, reserved), String.class);
        assertThat(claimed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(statusForPatron(mapper.readTree(rest.getForObject("/api/holds", String.class)), grace)).isEqualTo("FULFILLED");
    }

    @Test
    void commandHistoryShowsTheFacadeWentThroughTheCommandProcessor() {
        String ada = createPatron("Ada", MembershipType.FACULTY);
        String book = createBook("0201633612", "Design Patterns", "Gamma");
        String copy = createCopy(book);
        rest.postForEntity("/api/circulation/checkout", new CheckoutRequest(ada, copy), String.class);

        String history = rest.getForObject("/api/admin/commands", String.class);
        assertThat(history).contains("checkout").contains("OK");
    }

    private String createPatron(String name, MembershipType membership) {
        ResponseEntity<String> response = rest.postForEntity(
                "/api/patrons",
                new CreatePatronRequest(name, name.toLowerCase() + "-" + System.nanoTime() + "@test.edu", membership),
                String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return read(response).get("id").asText();
    }

    private String createBook(String isbn, String title, String author) {
        ResponseEntity<String> response = rest.postForEntity(
                "/api/books", new CreateBookRequest(isbn + System.nanoTime(), title, author), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return read(response).get("id").asText();
    }

    private String createCopy(String bookId) {
        ResponseEntity<String> response = rest.postForEntity("/api/books/" + bookId + "/copies", Map.of(), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return read(response).get("id").asText();
    }

    private String statusForPatron(JsonNode holds, String patronId) {
        for (JsonNode hold : holds) {
            if (patronId.equals(hold.get("patronId").asText())) {
                return hold.get("status").asText();
            }
        }
        throw new AssertionError("No hold for " + patronId);
    }

    private JsonNode copyById(JsonNode copies, String copyId) {
        for (JsonNode copy : copies) {
            if (copyId.equals(copy.get("id").asText())) {
                return copy;
            }
        }
        throw new AssertionError("No copy " + copyId);
    }

    private JsonNode read(ResponseEntity<String> response) {
        try {
            return mapper.readTree(response.getBody());
        } catch (Exception ex) {
            throw new IllegalStateException(response.getBody(), ex);
        }
    }
}
