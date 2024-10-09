package assignment2.ast.literal;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

/**
 * @author zhangyf2570
 * @date: 2024/9/19 9:22
 * @desc
 */
public class IdentifierNode implements AbstractSyntaxTreeNode {
    public String Identifier;

    public IdentifierNode(String identifier) {
        Identifier = identifier;
    }

    public String generateCode(GlobalContext context, String... params) {
        return null;
    }
}
