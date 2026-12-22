import java.util.*;

interface Module {
    String title();
    // One row per form: action title followed by input labels.
    String[][] forms();
    String run(int index,String... values) throws Exception;
    default String summary() throws Exception { return ""; }
}
