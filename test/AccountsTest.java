import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class AccountsTest extends Fixture {
    static Stream<Arguments> cases() {
        return Stream.of(
        Arguments.of("R01-1", 0, "Invalid name", "", new String[]{"Al", "a@b.co", "Abcdef1!"}),
        Arguments.of("R01-2", 0, "Registered", "", new String[]{"Ali", "a@b.co", "Abcdef1!"}),
        Arguments.of("R01-3", 0, "Registered", "", new String[]{"x".repeat(50), "a@b.co", "Abcdef1!"}),
        Arguments.of("R01-4", 0, "Invalid name", "", new String[]{"x".repeat(51), "a@b.co", "Abcdef1!"}),
        Arguments.of("R01-5", 0, "Invalid email", "", new String[]{"Ali", "bad", "Abcdef1!"}),
        Arguments.of("R01-6", 0, "Email already registered", "", new String[]{"Ali", "DEMO@example.org", "Abcdef1!"}),
        Arguments.of("R01-7", 0, "Invalid password", "", new String[]{"Ali", "a@b.co", "Abcde1!"}),
        Arguments.of("R01-8", 0, "Registered", "", new String[]{"Ali", "a@b.co", "Abcdef1!"}),
        Arguments.of("R01-9", 0, "Registered", "", new String[]{"Ali", "a@b.co", "Abcdefghijklmnopqr1!"}),
        Arguments.of("R01-10", 0, "Invalid password", "", new String[]{"Ali", "a@b.co", "Abcdefghijklmnopqrs1!"}),
        Arguments.of("R01-11", 0, "Invalid password", "", new String[]{"Ali", "a@b.co", "abcdef1!"}),
        Arguments.of("R01-12", 0, "Invalid password", "", new String[]{"Ali", "a@b.co", "Abcdefg!"}),
        Arguments.of("R01-13", 0, "Invalid password", "", new String[]{"Ali", "a@b.co", "Abcdefg1"}),
        Arguments.of("R02-1", 1, "Signed in", "", new String[]{"a@b.co", "Abcdef1!"}),
        Arguments.of("R02-2", 1, "Invalid credentials", "", new String[]{"no@b.co", "wrong"}),
        Arguments.of("R02-3", 1, "Invalid credentials", "3", new String[]{"a@b.co", "wrong"}),
        Arguments.of("R02-4", 1, "Five or more failed attempts", "4", new String[]{"a@b.co", "wrong"}),
        Arguments.of("R02-5", 1, "Five or more failed attempts", "5", new String[]{"a@b.co", "wrong"}),
        Arguments.of("R03-1", 2, "Wrong current password", "", new String[]{"bad", "Example1!"}),
        Arguments.of("R03-2", 2, "Password unchanged", "", new String[]{"Abcdef1!", "Abcdef1!"}),
        Arguments.of("R03-3", 2, "Invalid password", "", new String[]{"Abcdef1!", "Abcde1!"}),
        Arguments.of("R03-4", 2, "Password changed", "", new String[]{"Abcdef1!", "Newabc1!"}),
        Arguments.of("R03-5", 2, "Password changed", "", new String[]{"Abcdef1!", "Abcdefghijklmnopqr1!"}),
        Arguments.of("R03-6", 2, "Invalid password", "", new String[]{"Abcdef1!", "Abcdefghijklmnopqrs1!"}),
        Arguments.of("R03-7", 2, "Invalid password", "", new String[]{"Abcdef1!", "Password"}),
        Arguments.of("R04-1", 3, "Amount out of range", "", new String[]{"0.00"}),
        Arguments.of("R04-2", 3, "Base 0.01", "", new String[]{"0.01"}),
        Arguments.of("R04-3", 3, "Base 100000.00", "", new String[]{"100000.00"}),
        Arguments.of("R04-4", 3, "Amount out of range", "", new String[]{"100000.01"})
        );
    }

    @ParameterizedTest(name="{0} {2}")
    @MethodSource("cases")
    void requirement(String id,int index,String expected,String prep,String[] args) throws Exception {
        var module=new Accounts(db);
        if(index==1 || index==2) {
            module.run(0,"Ali","a@b.co","Abcdef1!");
            module.run(1,"a@b.co","Abcdef1!");
            if (!prep.isBlank()) db.update("UPDATE users SET failures=? WHERE id=?",Integer.parseInt(prep),db.user);
        }
        check(module,index,id,expected,args);
    }
    @Test void replacementWorks() throws Exception {
        var m=new Accounts(db);
        m.run(0,"Ali","a@b.co","Abcdef1!");
        m.run(1,"a@b.co","Abcdef1!");
        m.run(2,"Abcdef1!","Newabc1!");
        assertEquals("Invalid credentials",m.run(1,"a@b.co","Abcdef1!"));
        assertEquals("Signed in",m.run(1,"a@b.co","Newabc1!"));
        assertEquals(0,db.number("SELECT failures FROM users WHERE id=?",db.user));
    }
}
