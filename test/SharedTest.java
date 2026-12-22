import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.swing.SwingUtilities;
import java.time.*;

class SharedTest extends Fixture {
    @Test void moneyAndDates() {
        assertEquals(1, Db.cents("0.01",1,100));
        assertThrows(IllegalArgumentException.class,()->Db.cents("1.001",0,1000));
        assertThrows(IllegalArgumentException.class,()->Db.cents("abc",0,1000));
        assertEquals("0.00%",Db.percent(0,0));
        assertEquals("33.33%",Db.percent(1,3));
        assertEquals(LocalDate.of(2024,2,29),Db.date("2024-02-29"));
        assertThrows(IllegalArgumentException.class,()->Db.date("2025-02-29"));
    }

    @Test void isolateUsersAndMonths() throws Exception {
        assertEquals(50000,db.base());
        assertEquals(8000,db.total(true));
        assertEquals(2000,db.total(false));
        db.month=db.month.plusMonths(1);
        assertEquals(0,db.total(true));
        assertEquals(0,db.base());
        db.user=2;
        assertThrows(IllegalArgumentException.class,()->db.category("Food"));
    }

    @Test void shell() throws Exception {
        var app=new App(db);
        SwingUtilities.invokeAndWait(()->{
            db.user=0;
            app.execute(null,0,new String[0]);
            assertEquals("Please sign in first",app.output.getText());
            db.user=1;
            app.month.setText("bad");
            app.month.postActionEvent();
            assertEquals("Use YYYY-MM",app.output.getText());
            app.month.setText("2026-04");
            app.month.postActionEvent();
            assertEquals(app.modules.size(),app.tabs.getTabCount());
            assertTrue(app.status.getText().contains("2026-04"));
        });
    }
}
