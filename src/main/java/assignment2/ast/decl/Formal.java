package assignment2.ast.decl;

/**
 * @author zhangyf2570
 * @date: 2024/9/24 16:00
 * @desc
 */
public class Formal {
    public String type;
    public String identifier;

    public Formal(String type, String identifier) {
        this.type = type;
        this.identifier = identifier;
    }
}
