import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class CategoriesTest extends Fixture {
    static Stream<Arguments> cases() {
        return Stream.of(
        Arguments.of("R05-1", 0, "Invalid name", "", new String[]{"ab"}),
        Arguments.of("R05-2", 0, "Added", "", new String[]{"Car"}),
        Arguments.of("R05-3", 0, "Added", "", new String[]{"x".repeat(20)}),
        Arguments.of("R05-4", 0, "Invalid name", "", new String[]{"x".repeat(21)}),
        Arguments.of("R05-5", 0, "Duplicate category", "", new String[]{"books"}),
        Arguments.of("R06-1", 1, "Invalid name", "", new String[]{"Food", "ab"}),
        Arguments.of("R06-2", 1, "Renamed", "", new String[]{"Food", "Car"}),
        Arguments.of("R06-3", 1, "Renamed", "", new String[]{"Food", "x".repeat(20)}),
        Arguments.of("R06-4", 1, "Invalid name", "", new String[]{"Food", "x".repeat(21)}),
        Arguments.of("R06-5", 1, "Duplicate category", "", new String[]{"Food", "books"}),
        Arguments.of("R07-1", 2, "Deleted", "", new String[]{"Books"}),
        Arguments.of("R07-2", 2, "Deleted", "", new String[]{"Food"}),
        Arguments.of("R07-3", 2, "Unknown category", "", new String[]{"Rent"}),
        Arguments.of("R07-4", 2, "Other is in use", "other", new String[]{"Other"}),
        Arguments.of("R08-1", 3, "Amount out of range", "", new String[]{"Food", "0.99"}),
        Arguments.of("R08-2", 3, "Budget 1.00", "", new String[]{"Food", "1.00"}),
        Arguments.of("R08-3", 3, "Budget 50000.00", "", new String[]{"Food", "50000.00"}),
        Arguments.of("R08-4", 3, "Amount out of range", "", new String[]{"Food", "50000.01"}),
        Arguments.of("R09-1", 4, "No warning", "7999", new String[]{"Food"}),
        Arguments.of("R09-2", 4, "Warning 80.00%", "8000", new String[]{"Food"}),
        Arguments.of("R09-3", 4, "Warning 99.99%", "9999", new String[]{"Food"}),
        Arguments.of("R09-4", 4, "No warning", "10000", new String[]{"Food"}),
        Arguments.of("R09-5", 4, "No budget", "", new String[]{"Books"}),
        Arguments.of("R10-1", 5, "No overrun", "9999", new String[]{"Food"}),
        Arguments.of("R10-2", 5, "Over by 0.00", "10000", new String[]{"Food"}),
        Arguments.of("R10-3", 5, "Over by 0.01", "10001", new String[]{"Food"}),
        Arguments.of("R10-4", 5, "No budget", "", new String[]{"Books"})
        );
    }

    @ParameterizedTest(name="{0} {2}")
    @MethodSource("cases")
    void requirement(String id,int index,String expected,String prep,String[] args) throws Exception {
        var module=new Categories(db);
        if (prep.equals("other")) db.update("UPDATE categories SET label='Other' WHERE id=1");
        else if (!prep.isBlank()) db.update("UPDATE entries SET amount=? WHERE id=1",Long.parseLong(prep));
        check(module,index,id,expected,args);
    }
    @Test void preserveHistory() throws Exception {
        var m=new Categories(db);
        m.run(1,"Food","Dining");
        assertEquals(db.category("Dining"),db.number("SELECT cat FROM entries WHERE id=1"));
        m.run(2,"Dining");
        assertEquals(db.category("Other"),db.number("SELECT cat FROM entries WHERE id=1"));
        assertEquals(8000,db.total(true));
        assertTrue(m.summary().contains("Other"));
    }
}
