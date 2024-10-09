package assignment2.ast.stmt;

import assignment2.LiveOak2Compiler;
import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

public class ReturnNode implements AbstractSyntaxTreeNode {
    public AbstractSyntaxTreeNode expr;

    public ReturnNode(AbstractSyntaxTreeNode expr){
        this.expr=expr;
    }

    public String generateCode(GlobalContext context, String... params) {
        StringBuilder code=new StringBuilder();

        String ce=expr.generateCode(context,null,null);
        if(!context.currentMethodContext.returnType.equals(expr.getReturnType())){
            if("integerMethod".equals(context.currentMethodContext.methodLabel)){
                context.printError(24);
            }
            context.printError(11);
        }
        String fEnd=context.currentMethodContext.fEnd;
        code.append(ce).
                append("JUMP ").append(fEnd).append("\n");
        return code.toString();
    }
}
