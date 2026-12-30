import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class TransactionsTest extends Fixture {
    static Stream<Arguments> cases() {
        return Stream.of(
        Arguments.of("R11-1", 0, "Amount out of range", "", new String[]{"0.00", "Food", "2026-04-15", ""}),
        Arguments.of("R11-2", 0, "Expense 0.01", "", new String[]{"0.01", "Food", "2026-04-15", ""}),
        Arguments.of("R11-3", 0, "Expense 100000.00", "", new String[]{"100000.00", "Food", "2026-04-15", ""}),
        Arguments.of("R11-4", 0, "Amount out of range", "", new String[]{"100000.01", "Food", "2026-04-15", ""}),
        Arguments.of("R11-5", 0, "Unknown category", "", new String[]{"5", "Fuel", "2026-04-15", ""}),
        Arguments.of("R11-6", 0, "Invalid date", "", new String[]{"5", "Food", "2026-02-29", ""}),
        Arguments.of("R11-7", 0, "Expense 5.00", "", new String[]{"5", "Food", "2026-04-15", "x".repeat(100)}),
        Arguments.of("R11-8", 0, "Note too long", "", new String[]{"5", "Food", "2026-04-15", "x".repeat(101)}),
        Arguments.of("R12-1", 1, "Amount out of range", "", new String[]{"0.00", "Job", "2026-04-15"}),
        Arguments.of("R12-2", 1, "Income 0.01", "", new String[]{"0.01", "Job", "2026-04-15"}),
        Arguments.of("R12-3", 1, "Income 100000.00", "", new String[]{"100000.00", "Job", "2026-04-15"}),
        Arguments.of("R12-4", 1, "Amount out of range", "", new String[]{"100000.01", "Job", "2026-04-15"}),
        Arguments.of("R12-5", 1, "Invalid source", "", new String[]{"5", "x".repeat(2), "2026-04-15"}),
        Arguments.of("R12-6", 1, "Income 5.00", "", new String[]{"5", "x".repeat(3), "2026-04-15"}),
        Arguments.of("R12-7", 1, "Income 5.00", "", new String[]{"5", "x".repeat(30), "2026-04-15"}),
        Arguments.of("R12-8", 1, "Invalid source", "", new String[]{"5", "x".repeat(31), "2026-04-15"}),
        Arguments.of("R12-9", 1, "Invalid date", "", new String[]{"5", "Job", "2026-04-31"}),
        Arguments.of("R13-1", 2, "Amount out of range", "", new String[]{"1", "0.00", "", ""}),
        Arguments.of("R13-2", 2, "Updated", "", new String[]{"1", "0.01", "", ""}),
        Arguments.of("R13-3", 2, "Updated", "", new String[]{"1", "100000.00", "", ""}),
        Arguments.of("R13-4", 2, "Amount out of range", "", new String[]{"1", "100000.01", "", ""}),
        Arguments.of("R13-5", 2, "Updated", "", new String[]{"1", "", "2026-05-01", "Books"}),
        Arguments.of("R13-6", 2, "Unknown transaction", "", new String[]{"3", "5", "", ""}),
        Arguments.of("R13-7", 2, "Income has no category", "", new String[]{"2", "", "", "Food"}),
        Arguments.of("R13-8", 2, "Invalid date", "", new String[]{"1", "", "bad", ""}),
        Arguments.of("R14-1", 3, "Unknown transaction", "", new String[]{"0", "true"}),
        Arguments.of("R14-2", 3, "Deleted", "", new String[]{"1", "true"}),
        Arguments.of("R14-3", 3, "Deleted", "", new String[]{"2", "true"}),
        Arguments.of("R14-4", 3, "Unknown transaction", "", new String[]{"3", "true"}),
        Arguments.of("R14-5", 3, "Cancelled", "", new String[]{"1", "false"}),
        Arguments.of("R14-6", 3, "Invalid ID", "", new String[]{"x", "true"}),
        Arguments.of("R15-1", 4, "Balance -0.01", "52001", new String[]{""}),
        Arguments.of("R15-2", 4, "Balance 0.00", "52000", new String[]{""}),
        Arguments.of("R15-3", 4, "Balance 0.01", "51999", new String[]{""}),
        Arguments.of("R15-4", 4, "Balance 440.00", "", new String[]{""})
        );
    }

    @ParameterizedTest(name="{0} {2}")
    @MethodSource("cases")
    void requirement(String id,int index,String expected,String prep,String[] args) throws Exception {
        var module=new Transactions(db);
        if (!prep.isBlank()) db.update("UPDATE entries SET amount=? WHERE id=1",Long.parseLong(prep));
        check(module,index,id,expected,args);
    }
    @Test void recalculate() throws Exception {
        var m=new Transactions(db);
        m.run(2,"1","100","","");
        assertTrue(m.summary().contains("Balance 420.00"));
        m.delete("1",false);
        assertEquals(10000,db.total(true));
        m.delete("1",true);
        assertEquals("Balance 520.00",m.run(4));
    }
}
