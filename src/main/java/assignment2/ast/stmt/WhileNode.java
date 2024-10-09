package assignment2.ast.stmt;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

public class WhileNode implements AbstractSyntaxTreeNode {
    public AbstractSyntaxTreeNode expr;
    public AbstractSyntaxTreeNode block;

    public WhileNode(AbstractSyntaxTreeNode expr, AbstractSyntaxTreeNode block) {
        this.expr = expr;
        this.block = block;
    }
    public String generateCode(GlobalContext context, String... params) {
        //String labelNext=params[0];
        String labelNext=context.newLabel();
        String labelBreak=params[1];
        String labelHead=context.newLabel();
        StringBuilder code=new StringBuilder();

        String ce=expr.generateCode(context,null,null);
        String cs1=block.generateCode(context,null,labelNext);

        code.append(labelHead).append(":\n")
                .append(ce)
                .append("ISNIL\n")
                .append("JUMPC ").append(labelNext).append("\n")
                .append(cs1)
                .append("JUMP ").append(labelHead).append("\n")
                .append(labelNext).append(":\n");

        return code.toString();
    }
}
