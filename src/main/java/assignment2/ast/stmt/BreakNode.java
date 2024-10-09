package assignment2.ast.stmt;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

public class BreakNode implements AbstractSyntaxTreeNode {
    public String generateCode(GlobalContext context, String... params) {
        //String labelNext=params[0];
        String labelBreak=params[1];
        StringBuilder code=new StringBuilder();
        code.append("JUMP ").append(labelBreak).append("\n");
        return code.toString();
    }
}
