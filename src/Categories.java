final class Categories implements Module {
    private final Db db;
    Categories(Db db) { this.db=db; }
    public String title() { return "Categories & budget"; }
    public String[][] forms() {
        return new String[][]{
            {"05  Add category","Name (3-20)"},
            {"06  Rename category","Current name","New name"},
            {"07  Delete category","Name"},
            {"08  Set monthly budget","Category","Budget"},
            {"09  Check 80% warning","Category"},
            {"10  Check overrun","Category"}};
    }

    private String validate(String raw) throws Exception {
        String label=Db.text(raw,3,20,"Invalid name");
        Db.require(db.number("SELECT COUNT(*) FROM categories WHERE uid=? AND label=?",db.user,label)==0,
                "Duplicate category");
        return label;
    }

    private String remove(long id) throws Exception {
        db.connection.setAutoCommit(false);
        try {
            if (db.number("SELECT COUNT(*) FROM entries WHERE cat=?",id)>0) {
                if (db.number("SELECT COUNT(*) FROM categories WHERE uid=? AND label='Other'",db.user)==0)
                    db.update("INSERT INTO categories(uid,label) VALUES(?,'Other')",db.user);
                long other=db.category("Other");
                Db.require(id!=other,"Other is in use");
                db.update("UPDATE entries SET cat=? WHERE uid=? AND cat=?",other,db.user,id);
            }
            db.update("DELETE FROM categories WHERE id=? AND uid=?",id,db.user);
            db.connection.commit();
            return "Deleted";
        } catch (Exception e) {
            db.connection.rollback();
            throw e;
        } finally { db.connection.setAutoCommit(true); }
    }

    private long limit(long cat) throws Exception {
        return db.number("SELECT amount FROM budgets WHERE cat=? AND period=?",cat,db.month.atDay(1));
    }

    private long spending(long cat) throws Exception {
        return db.number("SELECT SUM(amount) FROM entries WHERE uid=? AND cat=? AND posted BETWEEN ? AND ?",
                db.user,cat,db.month.atDay(1),db.month.atEndOfMonth());
    }

    private String alert(long cat,boolean overrun) throws Exception {
        long budget=limit(cat), spent=spending(cat);
        if (budget==0) return "No budget";
        if (overrun) return spent>=budget ? "Over by "+Db.money(spent-budget) : "No overrun";
        return spent*5>=budget*4 && spent<budget ? "Warning "+Db.percent(spent,budget) : "No warning";
    }

    public String run(int index,String... v) throws Exception {
        if (index==0) {
            db.update("INSERT INTO categories(uid,label) VALUES(?,?)",db.user,validate(v[0]));
            return "Added";
        }
        long cat=db.category(v[0]);
        return switch (index) {
            case 1 -> {
                String label=Db.text(v[1],3,20,"Invalid name");
                Db.require(db.number("SELECT COUNT(*) FROM categories WHERE uid=? AND label=? AND id<>?",
                        db.user,label,cat)==0,"Duplicate category");
                db.update("UPDATE categories SET label=? WHERE id=?",label,cat);
                yield "Renamed";
            }
            case 2 -> remove(cat);
            case 3 -> {
                long n=Db.cents(v[1],100,5000000);
                db.update("MERGE INTO budgets KEY(cat,period) VALUES(?,?,?)",cat,db.month.atDay(1),n);
                yield "Budget "+Db.money(n);
            }
            case 4,5 -> alert(cat,index==5);
            default -> throw new IllegalArgumentException("Unknown action");
        };
    }

    public String summary() throws Exception {
        StringBuilder out=new StringBuilder();
        for (var row: db.rows("SELECT id,label FROM categories WHERE uid=? ORDER BY id",db.user)) {
            long id=(Long)row[0], budget=limit(id), spent=spending(id);
            out.append(row[1]).append("   ").append(Db.money(spent)).append(" / ");
            if (budget==0) out.append("No budget");
            else {
                out.append(Db.money(budget));
                if (spent*5>=budget*4) out.append("   ").append(alert(id,spent>=budget));
            }
            out.append("\n");
        }
        return out.toString();
    }
}
