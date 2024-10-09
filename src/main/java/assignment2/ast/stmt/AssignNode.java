package assignment2.ast.stmt;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.ast.decl.Varible;
import assignment2.context.GlobalContext;

public class AssignNode implements AbstractSyntaxTreeNode {
    public String var;
    public AbstractSyntaxTreeNode expr;

    public AssignNode(String var, AbstractSyntaxTreeNode expr) {
        this.var = var;
        this.expr = expr;
    }

    public String generateCode(GlobalContext context, String... params) {
       StringBuilder code=new StringBuilder();
        code.append(expr.generateCode(context,null,null));
        Varible varible =context.getLocalVarible(var);
        int offset=varible.getOffset();
        code.append("STOREOFF ").append(offset).append("\n");
        return code.toString();
    }
    public String getReturnType( ) {
        return null;
    }

    public AbstractSyntaxTreeNode getExpr() {
        return expr;
    }

    public void setExpr(AbstractSyntaxTreeNode expr) {
        this.expr = expr;
    }


}
