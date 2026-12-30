final class Transactions implements Module {
    private final Db db;
    Transactions(Db db) { this.db=db; }
    public String title() { return "Transactions"; }
    public String[][] forms() {
        return new String[][]{
            {"11  Add expense","Amount","Category","Date (YYYY-MM-DD)","Note (optional)"},
            {"12  Add income","Amount","Source","Date (YYYY-MM-DD)"},
            {"13  Edit transaction","ID","Amount (optional)","Date (optional)","Expense category (optional)"},
            {"14  Delete transaction","ID"},
            {"15  Calculate balance"}};
    }

    private long amount(String input) { return Db.cents(input,1,10000000); }

    private long id(String input) {
        try { return Long.parseLong(input.strip()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Invalid ID"); }
    }

    private String edit(String[] v) throws Exception {
        long id=id(v[0]);
        var data=db.rows("SELECT amount,posted,cat FROM entries WHERE uid=? AND id=?",db.user,id);
        Db.require(!data.isEmpty(),"Unknown transaction");
        var old=data.get(0);
        long n=v[1].isBlank() ? (Long)old[0] : amount(v[1]);
        Object date=v[2].isBlank() ? old[1] : Db.date(v[2]);
        Object cat=old[2];
        if (!v[3].isBlank()) {
            Db.require(cat!=null,"Income has no category");
            cat=db.category(v[3]);
        }
        db.update("UPDATE entries SET amount=?,posted=?,cat=? WHERE uid=? AND id=?",n,date,cat,db.user,id);
        return "Updated";
    }

    String delete(String input,boolean confirmed) throws Exception {
        if (!confirmed) return "Cancelled";
        Db.require(db.update("DELETE FROM entries WHERE uid=? AND id=?",db.user,id(input))==1,"Unknown transaction");
        return "Deleted";
    }

    public String run(int index,String... v) throws Exception {
        return switch(index) {
            case 0 -> {
                long n=amount(v[0]), cat=db.category(v[1]);
                Db.require(v[3].codePointCount(0,v[3].length())<=100,"Note too long");
                db.update("INSERT INTO entries(uid,cat,amount,posted,detail) VALUES(?,?,?,?,?)",
                        db.user,cat,n,Db.date(v[2]),v[3]);
                yield "Expense "+Db.money(n);
            }
            case 1 -> {
                long n=amount(v[0]);
                String source=Db.text(v[1],3,30,"Invalid source");
                db.update("INSERT INTO entries(uid,amount,posted,detail) VALUES(?,?,?,?)",
                        db.user,n,Db.date(v[2]),source);
                yield "Income "+Db.money(n);
            }
            case 2 -> edit(v);
            case 3 -> delete(v[0],v.length>1 && Boolean.parseBoolean(v[1]));
            case 4 -> "Balance "+Db.money(db.base()+db.total(false)-db.total(true));
            default -> throw new IllegalArgumentException("Unknown action");
        };
    }

    public String summary() throws Exception {
        StringBuilder out=new StringBuilder(run(4)).append("\n");
        for (var r:db.rows("""
                SELECT e.id,e.posted,e.amount,c.label,e.detail FROM entries e
                LEFT JOIN categories c ON c.id=e.cat WHERE e.uid=? AND e.posted BETWEEN ? AND ?
                ORDER BY e.posted,e.id
                """,db.user,db.month.atDay(1),db.month.atEndOfMonth()))
            out.append("#").append(r[0]).append("  ").append(r[1]).append("  ")
                    .append(r[3]==null ? "Income" : r[3]).append("  ")
                    .append(Db.money((Long)r[2])).append("  ").append(r[4]).append("\n");
        return out.toString();
    }
}
