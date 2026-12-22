import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class ReportsTest extends Fixture {
    static Stream<Arguments> cases() {
        return Stream.of(
        Arguments.of("R16-1", 0, "Reversed dates", "", new String[]{"2026-04-10", "2026-04-09"}),
        Arguments.of("R16-2", 0, "#1 2026-04-10 Expense 80.00", "", new String[]{"2026-04-10", "2026-04-10"}),
        Arguments.of("R16-3", 0, "#1 2026-04-10 Expense 80.00\n#2 2026-04-11 Income 20.00", "", new String[]{"2026-04-10", "2026-04-11"}),
        Arguments.of("R16-4", 0, "No matches", "", new String[]{"2026-04-12", "2026-04-12"}),
        Arguments.of("R16-5", 0, "Invalid date", "", new String[]{"bad", "2026-04-10"}),
        Arguments.of("R17-1", 1, "Amount out of range", "", new String[]{"-0.01", "20"}),
        Arguments.of("R17-2", 1, "#2 2026-04-11 Income 20.00", "", new String[]{"0", "20"}),
        Arguments.of("R17-3", 1, "Amount out of range", "", new String[]{"0", "-0.01"}),
        Arguments.of("R17-4", 1, "No matches", "", new String[]{"0", "0"}),
        Arguments.of("R17-5", 1, "Reversed amounts", "", new String[]{"20", "19.99"}),
        Arguments.of("R17-6", 1, "#2 2026-04-11 Income 20.00", "", new String[]{"20", "20"}),
        Arguments.of("R17-7", 1, "#2 2026-04-11 Income 20.00", "", new String[]{"20", "20.01"}),
        Arguments.of("R17-8", 1, "#1 2026-04-10 Expense 80.00\n#2 2026-04-11 Income 20.00", "", new String[]{"20", "80"}),
        Arguments.of("R18-1", 2, "Amount out of range", "", new String[]{"Trip", "0.99", "2099-01-01"}),
        Arguments.of("R18-2", 2, "Goal created", "", new String[]{"Trip", "1.00", "2099-01-01"}),
        Arguments.of("R18-3", 2, "Goal created", "", new String[]{"Trip", "100000.00", "2099-01-01"}),
        Arguments.of("R18-4", 2, "Amount out of range", "", new String[]{"Trip", "100000.01", "2099-01-01"}),
        Arguments.of("R18-5", 2, "Name required", "", new String[]{"", "10", "2099-01-01"}),
        Arguments.of("R18-6", 2, "Future date required", "", new String[]{"Trip", "10", LocalDate.now().toString()}),
        Arguments.of("R18-7", 2, "Goal created", "", new String[]{"Trip", "10", LocalDate.now().plusDays(1).toString()}),
        Arguments.of("R19-1", 3, "Amount out of range", "", new String[]{"1", "0"}),
        Arguments.of("R19-2", 3, "Progress 40.01%", "", new String[]{"1", "0.01"}),
        Arguments.of("R19-3", 3, "Progress 100.00%", "", new String[]{"1", "60"}),
        Arguments.of("R19-4", 3, "Above remaining", "", new String[]{"1", "60.01"}),
        Arguments.of("R19-5", 3, "Unknown goal", "", new String[]{"2", "1"}),
        Arguments.of("R19-6", 3, "Invalid ID", "", new String[]{"x", "1"}),
        Arguments.of("R20-1", 4, "Invalid period", "", new String[]{"2026", "0"}),
        Arguments.of("R20-2", 4, "2026-01  Income 0.00  Expenses 0.00  Net savings 0.00\nFood 0.00%\nBooks 0.00%", "", new String[]{"2026", "1"}),
        Arguments.of("R20-3", 4, "2026-12  Income 0.00  Expenses 0.00  Net savings 0.00\nFood 0.00%\nBooks 0.00%", "", new String[]{"2026", "12"}),
        Arguments.of("R20-4", 4, "Invalid period", "", new String[]{"2026", "13"}),
        Arguments.of("R20-5", 4, "2026-04  Income 520.00  Expenses 80.00  Net savings 440.00\nFood 100.00%\nBooks 0.00%", "", new String[]{"2026", "4"}),
        Arguments.of("R20-6", 4, "Invalid period", "", new String[]{"0", "1"}),
        Arguments.of("R20-7", 4, "Invalid period", "", new String[]{"2026", "abc"})
        );
    }

    @ParameterizedTest(name="{0} {2}")
    @MethodSource("cases")
    void requirement(String id,int index,String expected,String prep,String[] args) throws Exception {
        var module=new Reports(db);
        
        check(module,index,id,expected,args);
    }
    @Test void completeGoal() throws Exception {
        var module=new Reports(db);
        module.run(3,"1","60");
        assertTrue(module.summary().contains("100.00%"));
        assertThrows(IllegalArgumentException.class,()->module.run(3,"1","0.01"));
    }
}
