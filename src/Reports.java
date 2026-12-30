import java.time.*;
import java.util.*;

final class Reports implements Module {
    private final Db db;
    Reports(Db db) { this.db=db; }
    public String title() { return "Search, goals & reports"; }
    public String[][] forms() {
        return new String[][]{
            {"16  Filter by date","From (YYYY-MM-DD)","To (YYYY-MM-DD)"},
            {"17  Filter by amount","Minimum","Maximum"},
            {"18  Add goal","Goal name","Target","Deadline (YYYY-MM-DD)"},
            {"19  Contribute","Goal ID","Amount"},
            {"20  Monthly report","Year","Month (1-12)"}};
    }

    private String filter(boolean dates,String[] v) throws Exception {
        Object low,high;
        if (dates) {
            LocalDate a=Db.date(v[0]), b=Db.date(v[1]);
            Db.require(!a.isAfter(b),"Reversed dates");
            low=a; high=b;
        } else {
            long a=Db.cents(v[0],0,Long.MAX_VALUE), b=Db.cents(v[1],0,Long.MAX_VALUE);
            Db.require(a<=b,"Reversed amounts");
            low=a; high=b;
        }
        var rows=db.rows("SELECT id,posted,amount,cat FROM entries WHERE uid=? AND "+
                (dates?"posted":"amount")+" BETWEEN ? AND ? ORDER BY posted,id",db.user,low,high);
        StringJoiner lines=new StringJoiner("\n");
        for (var r:rows) lines.add("#"+r[0]+" "+r[1]+" "+(r[3]==null?"Income":"Expense")+" "+Db.money((Long)r[2]));
        return rows.isEmpty() ? "No matches" : lines.toString();
    }

    private String goal(String[] v) throws Exception {
        Db.require(!v[0].isBlank(),"Name required");
        long amount=Db.cents(v[1],100,10000000);
        LocalDate date=Db.date(v[2]);
        Db.require(date.isAfter(LocalDate.now()),"Future date required");
        db.update("INSERT INTO goals(uid,label,target,deadline) VALUES(?,?,?,?)",db.user,v[0].strip(),amount,date);
        return "Goal created";
    }

    private String contribute(String[] v) throws Exception {
        long id;
        try { id=Long.parseLong(v[0].strip()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Invalid ID"); }
        long n=Db.cents(v[1],1,Long.MAX_VALUE);
        var rows=db.rows("SELECT target,saved FROM goals WHERE uid=? AND id=?",db.user,id);
        Db.require(!rows.isEmpty(),"Unknown goal");
        long target=(Long)rows.get(0)[0], saved=(Long)rows.get(0)[1];
        Db.require(db.update("UPDATE goals SET saved=saved+? WHERE uid=? AND id=? AND target-saved>=?",
                n,db.user,id,n)==1,"Above remaining");
        return "Progress "+Db.percent(saved+n,target);
    }

    private String report(String[] v) throws Exception {
        int year,month;
        try { year=Integer.parseInt(v[0].strip()); month=Integer.parseInt(v[1].strip()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Invalid period"); }
        Db.require(year>=1 && year<=9999 && month>=1 && month<=12,"Invalid period");
        YearMonth previous=db.month;
        try {
            db.month=YearMonth.of(year,month);
            long income=db.base()+db.total(false), expenses=db.total(true);
            StringBuilder text=new StringBuilder(db.month+"  Income "+Db.money(income)+
                    "  Expenses "+Db.money(expenses)+"  Net savings "+Db.money(income-expenses));
            for (var r:db.rows("""
                SELECT c.label,COALESCE(SUM(e.amount),0) FROM categories c
                LEFT JOIN entries e ON c.id=e.cat AND e.posted BETWEEN ? AND ?
                WHERE c.uid=? GROUP BY c.id,c.label ORDER BY c.id
                """,db.month.atDay(1),db.month.atEndOfMonth(),db.user))
                text.append("\n").append(r[0]).append(" ").append(Db.percent(((Number)r[1]).longValue(),expenses));
            return text.toString();
        } finally { db.month=previous; }
    }

    public String run(int index,String... v) throws Exception {
        return switch(index) {
            case 0,1 -> filter(index==0,v);
            case 2 -> goal(v);
            case 3 -> contribute(v);
            case 4 -> report(v);
            default -> throw new IllegalArgumentException("Unknown action");
        };
    }

    public String summary() throws Exception {
        StringJoiner lines=new StringJoiner("\n");
        for (var r:db.rows("SELECT id,label,target,saved,deadline FROM goals WHERE uid=? ORDER BY id",db.user))
            lines.add("Goal #"+r[0]+" "+r[1]+"  "+Db.money((Long)r[3])+" / "+Db.money((Long)r[2])+
                    "  "+Db.percent((Long)r[3],(Long)r[2])+"  due "+r[4]);
        return lines.toString();
    }
}
