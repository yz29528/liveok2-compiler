package assignment2.ast.literal;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

public class StringNode implements AbstractSyntaxTreeNode {
    public String val;
    public String returnType="String";
    public StringNode(String val) {
        this.val = val;
    }

    @Override
    public String getReturnType() {
        return returnType;
    }

    public String generateCode(GlobalContext context, String... params) {
        StringBuilder str=new StringBuilder();
        return str.append("PUSHIMMSTR ").append("\"").append(val).append("\"").append("\n").toString();

    }
}
