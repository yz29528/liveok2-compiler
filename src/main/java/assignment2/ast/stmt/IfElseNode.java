package assignment2.ast.stmt;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

public class IfElseNode implements AbstractSyntaxTreeNode {
    public AbstractSyntaxTreeNode expr;
    public AbstractSyntaxTreeNode block1;
    public AbstractSyntaxTreeNode block2;

    public IfElseNode(AbstractSyntaxTreeNode expr, AbstractSyntaxTreeNode block1, AbstractSyntaxTreeNode block2) {
        this.expr = expr;
        this.block1 = block1;
        this.block2 = block2;
    }

    public String generateCode(GlobalContext context, String... params) {
        //String labelNext=params[0];
        String labelNext=context.newLabel();
        String labelBreak=params[1];
        String labelNew1=context.newLabel();
        String labelNew2=context.newLabel();
        StringBuilder code=new StringBuilder();
        String ce=expr.generateCode(context,null,null);
        String cs1=block1.generateCode(context,null,labelBreak);
        String cs2=block2.generateCode(context,null,labelBreak);

        code.append(ce)
                .append("JUMPC ").append(labelNew1).append("\n")
                .append(labelNew2).append(":\n")
                .append(cs2)
                .append("JUMP ").append(labelNext).append("\n")
                .append(labelNew1).append(":\n")
                .append(cs1)
                .append(labelNext).append(":\n");
        return code.toString();
    }
}
