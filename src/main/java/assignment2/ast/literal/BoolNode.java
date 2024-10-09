package assignment2.ast.literal;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

/**
 * @author zhangyf2570
 * @date: 2024/9/19 14:18
 * @desc
 */
public class BoolNode implements AbstractSyntaxTreeNode {
    public String val;
    public String returnType="bool";
    public BoolNode(String val) {
        this.val = val;
    }

    @Override
    public String getReturnType() {
        return returnType;
    }

    public String generateCode(GlobalContext context, String... params) {
        String bool="0";
        if("true".equals(val)){
            bool="1";
        }
        StringBuilder code=new StringBuilder();

        code.append("PUSHIMM ").append(bool).append("\n");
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
