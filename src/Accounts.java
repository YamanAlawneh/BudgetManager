import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import java.util.*;

final class Accounts implements Module {
    private final Db db;
    Accounts(Db db) { this.db=db; }
    public String title() { return "Account"; }
    public String[][] forms() {
        return new String[][]{
            {"01  Register","Name (3-50)","Email","New password (8-20)"},
            {"02  Sign in","Email","Account password"},
            {"03  Change password","Current password","New password"},
            {"04  Set monthly income","Base income"}};
    }

    private static String hash(String password,String salt) throws Exception {
        var spec = new PBEKeySpec(password.toCharArray(),HexFormat.of().parseHex(salt),600000,256);
        try {
            byte[] bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return salt+":"+HexFormat.of().formatHex(bytes);
        } finally { spec.clearPassword(); }
    }

    private static String newSecret(String password) throws Exception {
        int n=password.codePointCount(0,password.length());
        Db.require(n>=8 && n<=20 && password.codePoints().anyMatch(Character::isUpperCase)
                && password.codePoints().anyMatch(Character::isDigit)
                && password.matches("(?s).*[^\\p{L}\\p{N}\\s].*"),"Invalid password");
        byte[] salt=new byte[16];
        new SecureRandom().nextBytes(salt);
        return hash(password,HexFormat.of().formatHex(salt));
    }

    private static boolean matches(String password,String stored) throws Exception {
        String encoded=hash(password,stored.split(":")[0]);
        return MessageDigest.isEqual(encoded.getBytes(java.nio.charset.StandardCharsets.US_ASCII),
                stored.getBytes(java.nio.charset.StandardCharsets.US_ASCII));
    }

    private String register(String[] v) throws Exception {
        String name=Db.text(v[0],3,50,"Invalid name"), email=v[1].strip();
        Db.require(email.matches("[A-Za-z0-9_+%-]+(?:\\.[A-Za-z0-9_+%-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}"),"Invalid email");
        Db.require(db.number("SELECT COUNT(*) FROM users WHERE email=?",email)==0,"Email already registered");
        db.update("INSERT INTO users(display_name,email,secret) VALUES(?,?,?)",name,email,newSecret(v[2]));
        return "Registered";
    }

    private String login(String[] v) throws Exception {
        db.user=0;
        var rows=db.rows("SELECT id,secret,failures FROM users WHERE email=?",v[0].strip());
        Db.require(!rows.isEmpty(),"Invalid credentials");
        var row=rows.get(0);
        long id=(Long)row[0];
        if (!matches(v[1],(String)row[1])) {
            db.update("UPDATE users SET failures=failures+1 WHERE id=?",id);
            return (Integer)row[2]>=4 ? "Five or more failed attempts" : "Invalid credentials";
        }
        db.update("UPDATE users SET failures=0 WHERE id=?",id);
        db.user=id;
        return "Signed in";
    }

    private String change(String[] v) throws Exception {
        String stored=(String)db.rows("SELECT secret FROM users WHERE id=?",db.user).get(0)[0];
        Db.require(matches(v[0],stored),"Wrong current password");
        Db.require(!v[0].equals(v[1]),"Password unchanged");
        db.update("UPDATE users SET secret=? WHERE id=?",newSecret(v[1]),db.user);
        return "Password changed";
    }

    public String run(int index,String... v) throws Exception {
        return switch(index) {
            case 0 -> register(v);
            case 1 -> login(v);
            case 2 -> change(v);
            case 3 -> {
                long n=Db.cents(v[0],1,10000000);
                db.update("MERGE INTO salaries KEY(uid,period) VALUES(?,?,?)",db.user,db.month.atDay(1),n);
                yield "Base "+Db.money(n);
            }
            default -> throw new IllegalArgumentException("Unknown action");
        };
    }
}
