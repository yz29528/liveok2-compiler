package assignment2.ast.expr;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.ast.decl.Varible;
import assignment2.context.GlobalContext;

public class VarNode  implements AbstractSyntaxTreeNode {

    public String var;
    public String returnType=null;
    public VarNode(String var) {
        this.var = var;
    }

    @Override
    public String getReturnType() {
        return returnType;
    }
    public String generateCode(GlobalContext context, String... params) {
        Varible  varible=context.getLocalVarible(var);
        returnType=varible.type;
        StringBuilder code=new StringBuilder();

        int offset =varible.getOffset();

        code.append("PUSHOFF ").append(offset).append("\n");

        if("bool".equals(returnType)){
            if(params[0]!=null&&params[1]!=null){
                String labelTrue=params[0];
                String labelFalse=params[1];
                code.append("JUMPC ").append(labelTrue).append("\n");
                code.append("JUMP ").append(labelFalse).append("\n");
            }
        }
        return code.toString();
    }

}
