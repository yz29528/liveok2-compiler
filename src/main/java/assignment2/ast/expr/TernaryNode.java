package assignment2.ast.expr;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

public class TernaryNode implements AbstractSyntaxTreeNode {
    public AbstractSyntaxTreeNode left;
    public AbstractSyntaxTreeNode mid;
    public AbstractSyntaxTreeNode right;
    public String returnType=null;
    public TernaryNode(AbstractSyntaxTreeNode left,AbstractSyntaxTreeNode mid,AbstractSyntaxTreeNode right){
        this.left=left;
        this.mid=mid;
        this.right=right;
    }
    @Override
    public String getReturnType() {
        return returnType;
    }
    public String generateCode(GlobalContext context, String... params) {
        //String labelNext=params[0];
        String labelNext=context.newLabel();
        //String labelBreak=params[1];
        String labelNew1=context.newLabel();
        String labelNew2=context.newLabel();
        StringBuilder code=new StringBuilder();
        String ce=left.generateCode(context,null,null);
        String ce1=mid.generateCode(context,null,null);
        String ce2=right.generateCode(context,null,null);

        returnType=mid.getReturnType();

        code.append(ce)
                .append("JUMPC ").append(labelNew1).append("\n")
                .append(labelNew2).append(":\n")
                .append(ce2)
                .append("JUMP ").append(labelNext).append("\n")
                .append(labelNew1).append(":\n")
                .append(ce1)
                .append(labelNext).append(":\n");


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
