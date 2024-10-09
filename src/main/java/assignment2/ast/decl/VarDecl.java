package assignment2.ast.decl;

import java.util.List;

/**
 * @author zhangyf2570
 * @date: 2024/9/19 9:20
 * @desc
 */
public class VarDecl {
    public String type;
    public List<String> identifiers;

    public VarDecl(String type, List<String> name) {
        this.type = type;
        this.identifiers = name;
    }
}
