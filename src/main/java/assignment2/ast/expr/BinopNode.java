package assignment2.ast.expr;

import assignment2.LiveOak2Compiler;
import assignment2.StrUtils;
import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;

public class BinopNode implements AbstractSyntaxTreeNode {
   public String operater;
   public AbstractSyntaxTreeNode left;
    public AbstractSyntaxTreeNode right;
    public String returnType=null;
    public BinopNode(String operater,AbstractSyntaxTreeNode left,AbstractSyntaxTreeNode right){
        this.operater=operater;
        this.left=left;
        this.right=right;
    }

    @Override
    public String getReturnType() {
        return returnType;
    }

    public String generateCode(GlobalContext context, String... params) {

        StringBuilder code=new StringBuilder();
        String ce1=left.generateCode(context,null,null);
        String ce2=right.generateCode(context,null,null);
        switch(operater) {
            case "+":
                if("bool".equals(left.getReturnType()) &&"String".equals(right.getReturnType())){
                    context.printError(3);
                        }
                break;

            case "*":
                if("bool".equals(left.getReturnType()) &&"String".equals(right.getReturnType())){
                    context.printError(5); }
                break;
            case "|":
                if(!"bool".equals(left.getReturnType()) ||!"bool".equals(right.getReturnType())){
                    context.printError(7);   }
                break;
            case ">":
                if("bool".equals(left.getReturnType()) &&"String".equals(right.getReturnType())){
                    context.printError(8);           }
                break;




        }




        if("int".equals(left.getReturnType())){
         if(!"int".equals(right.getReturnType())){
                context.printError(-1);
            }
            code.append(ce1).append(ce2);
            switch(operater){
                case "+":
                    code.append("ADD").append("\n");
                    returnType="int";
                    break;
                case "-":
                    code.append("SUB").append("\n");
                    returnType="int";
                    break;
                case "*":
                    code.append("TIMES").append("\n");
                    returnType="int";
                    break;
                case "/":
                    code.append("DIV").append("\n");
                    returnType="int";
                    break;
                case "%":
                    code.append("MOD").append("\n");
                    returnType="int";
                    break;
                case "<":
                    code.append("LESS").append("\n");
                    returnType="bool";
                    break;
                case ">":
                    code.append("GREATER").append("\n");
                    returnType="bool";
                    break;
                case "=":
                    code.append("EQUAL").append("\n");
                    returnType="bool";
                    break;
            }



        }
        else if("bool".equals(left.getReturnType())){
            returnType="bool";
            if(!"bool".equals(right.getReturnType())){
                context.printError(-1);
            }
            //String labelTrue=params[0]==null?context.newLabel():params[0];
            //String labelFalse=params[1]==null?context.newLabel():params[1];
            String labelTrue=context.newLabel();
            String labelFalse=context.newLabel();
            String labelNew ="labelNew"+ context.newLabel();
            String labelEnd = "labelEnd"+context.newLabel();
            switch(operater) {
                case "&": {
                    ce1= left.generateCode(context, labelNew, labelFalse);
                    ce2 = right.generateCode(context, labelTrue, labelFalse);
                    break;
                }
                case "|":
                {
                    ce1=left.generateCode(context,labelTrue,labelNew);
                    ce2=right.generateCode(context,labelTrue,labelFalse);
                    break;
                }
            }
            code.append(ce1);
            code.append(labelNew).append(":\n");
            code.append(ce2);
            code.append(labelTrue).append(":\n");
            code.append("PUSHIMM 1").append("\n");
            code.append("JUMP ").append(labelEnd).append("\n");
            code.append(labelFalse).append(":\n");
            code.append("PUSHIMM 0").append("\n");
            code.append(labelEnd).append(":\n");
            returnType = "bool";

        }
        else if("String".equals(left.getReturnType())){
            switch(operater) {

                case "*": {
                    if(!"int".equals(right.getReturnType())){
                        context.printError(-1);
                    }
                    String str= left.generateCode(context, null, null);
                    String times = right.generateCode(context, null, null);
                    code.append(StrUtils.strRepeat(context,str,times));
                    returnType="String";
                    break;
                }
                case "+":
                {
                    if(!"String".equals(right.getReturnType())){
                        context.printError(-1);
                    }
                    String s1=left.generateCode(context, null, null);
                    String s2=right.generateCode(context, null, null);
                    code.append(StrUtils.strConcat(context,s1,s2));
                    returnType="String";
                    break;
                }
                case "<":{
                    if(!"String".equals(right.getReturnType())){
                        context.printError(-1);
                    }
                    String s1=left.generateCode(context, null, null);
                    String s2=right.generateCode(context, null, null);
                    code.append(StrUtils.strCmp(context,s1,s2));

                    code.append("ISPOS").append("\n");
                    returnType="bool";
                    break;

                }
                case ">":
                {
                    if(!"String".equals(right.getReturnType())){
                        context.printError(-1);
                    }
                    String s1=left.generateCode(context, null, null);
                    String s2=right.generateCode(context, null, null);
                    code.append(StrUtils.strCmp(context,s1,s2));
                    code.append("ISNEG").append("\n");
                    returnType="bool";
                    break;
                }
                case "=":
                {
                    if(!"String".equals(right.getReturnType())){
                        context.printError(-1);
                    }
                    String s1=left.generateCode(context, null, null);
                    String s2=right.generateCode(context, null, null);
                    code.append(StrUtils.strCmp(context,s1,s2));
                    code.append("ISNIL").append("\n");
                    returnType="bool";
                    break;

                }
                default:{
                        context.printError(-1);
                }
            }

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

    public String getOperater() {
        return operater;
    }

    public void setOperater(String operater) {
        this.operater = operater;
    }



















}
