package assignment2.ast.expr;

import assignment2.StrUtils;
import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

public class UnopNode implements AbstractSyntaxTreeNode {
    public String operater;
    public AbstractSyntaxTreeNode expr;
    public String returnType=null;
    public UnopNode(String operater,AbstractSyntaxTreeNode expr){
        this.operater=operater;
        this.expr=expr;
    }
    @Override
    public String getReturnType() {
        return returnType;
    }
    public String getOperater() {
        return operater;
    }

    public void setOperater(String operater) {
        this.operater = operater;
    }

    public String generateCode(GlobalContext context, String... params) {

        StringBuilder code=new StringBuilder();



        String ce=expr.generateCode(context,null,null);


        if("~".equals(operater)){
            if("String".equals(expr.getReturnType())) {
                returnType="String";
                code.append(StrUtils.strRev(context,expr.generateCode(context,null,null))).append("\n");
            }else if("int".equals(expr.getReturnType())){
                returnType="int";
                code.append(ce);
                code.append("PUSHIMM -1").append("\n");
                code.append("TIMES").append("\n");
            }
        }else if("!".equals(operater) && "bool".equals(expr.getReturnType())){
            code.append(ce);
            returnType="bool";
            code.append("ISNIL").append("\n");
        }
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
