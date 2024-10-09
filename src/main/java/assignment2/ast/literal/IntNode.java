package assignment2.ast.literal;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

/**
 * @author zhangyf2570
 * @date: 2024/9/19 14:14
 * @desc
 */
public class IntNode implements AbstractSyntaxTreeNode {
    public String val;
    public String returnType="int";
    public IntNode(String val) {
        this.val = val;
    }

    public String getReturnType() {
        return returnType;
    }

    public String generateCode(GlobalContext context, String... params) {
        StringBuilder str=new StringBuilder();
        return str.append("PUSHIMM ").append(val).append("\n").toString();
    }
}
