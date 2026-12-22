import org.junit.jupiter.api.*;
import java.time.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

abstract class Fixture {
    Db db;
    @BeforeEach void setup() throws Exception {
        db = new Db("jdbc:h2:mem:");
        db.month = YearMonth.of(2026,4);
        db.update("INSERT INTO users(display_name,email,secret) VALUES ('Test','demo@example.org','fixture')");
        db.user=1;
        db.update("INSERT INTO categories(uid,label) VALUES(1,'Food'),(1,'Books')");
        db.update("INSERT INTO budgets VALUES(1,DATE '2026-04-01',10000)");
        db.update("INSERT INTO salaries VALUES(1,DATE '2026-04-01',50000)");
        db.update("INSERT INTO entries(uid,cat,amount,posted,detail) VALUES(1,1,8000,DATE '2026-04-10','Lunch'),(1,NULL,2000,DATE '2026-04-11','Job')");
        db.update("INSERT INTO goals(uid,label,target,deadline,saved) VALUES(1,'Bike',10000,DATE '2099-05-01',4000)");
    }
    @AfterEach void close() throws Exception { db.close(); }

    String check(Module module,int index,String id,String expected,String... args) throws Exception {
        String actual;
        try { actual = module.run(index,args); }
        catch (IllegalArgumentException ex) { actual=ex.getMessage(); }
        Files.createDirectories(Path.of("build/results"));
        Files.writeString(Path.of("build/results",id+".txt"),actual);
        assertEquals(expected,actual,id);
        return actual;
    }
}
