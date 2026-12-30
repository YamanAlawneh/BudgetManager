import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.swing.*;
import java.nio.file.*;

class IntegrationTest {
    @Test void accountToReport(@org.junit.jupiter.api.io.TempDir Path temp) throws Exception {
        String url="jdbc:h2:"+temp.resolve("budget").toAbsolutePath();
        try (var db=new Db(url)) {
            SwingUtilities.invokeAndWait(()->{
                try {
                    var app=new App(db);
                    assertEquals(4,app.tabs.getTabCount());
                    app.month.setText("2026-04");
                    var account=app.modules.get(0);
                    var categories=app.modules.get(1);
                    var tx=app.modules.get(2);
                    var reports=app.modules.get(3);
                    app.execute(account,0,new String[]{"Ali","ali@example.org","Test123!"});
                    app.execute(account,1,new String[]{"ali@example.org","Test123!"});
                    assertTrue(db.user>0);
                    app.execute(account,3,new String[]{"500"});
                    app.execute(categories,0,new String[]{"Food"});
                    app.execute(categories,3,new String[]{"Food","100"});
                    app.execute(tx,0,new String[]{"80","Food","2026-04-01",""});
                    assertTrue(app.output.getText().contains("Warning 80.00%"));
                    app.execute(tx,2,new String[]{"1","105","",""});
                    assertTrue(app.output.getText().contains("Over by 5.00"));
                    assertTrue(app.output.getText().contains("Balance 395.00"));
                    app.execute(tx,3,new String[]{"1","false"});
                    assertEquals(10500,db.total(true));
                    app.execute(tx,3,new String[]{"1","true"});
                    assertFalse(app.output.getText().contains("Over by"));
                    assertTrue(app.output.getText().contains("Balance 500.00"));
                    app.execute(reports,4,new String[]{"2026","4"});
                    assertTrue(app.output.getText().contains("Net savings 500.00"));
                    app.execute(account,1,new String[]{"ali@example.org","wrong"});
                    assertEquals(0,db.user);
                } catch (Exception e) { throw new RuntimeException(e); }
            });
        }
        try (var reopened=new Db(url)) {
            assertEquals(1,reopened.number("SELECT COUNT(*) FROM users"));
            assertEquals(50000,reopened.number("SELECT amount FROM salaries"));
        }
    }
}
