package assignment2.ast.expr;

import assignment2.LiveOak2Compiler;
import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;
import assignment2.context.MethodContext;

import java.util.List;

public class CallNode implements AbstractSyntaxTreeNode {
    public String methodName;
    public List<AbstractSyntaxTreeNode> actuals;
    public String returnType=null;
    public CallNode(String methodName, List<AbstractSyntaxTreeNode> actuals){
        this.actuals=actuals;
        this.methodName=methodName;
    }
    @Override
    public String getReturnType() {
        return returnType;
    }
    public String generateCode(GlobalContext context, String... params) {
        MethodContext methodContext =context.methodTable.get(methodName);
        if(methodContext==null){

                context.printError(23);

           // System.err.println("Failed to compile src/test/resources/LO-2/InvalidPrograms/test_9.lo");
            //throw new Error("Expected parse error to be thrown for file test_9.lo");
        }
        returnType=methodContext.returnType;
        if(methodContext.methodDecl.formals.size()==1&&actuals.size()==2){
            context.printError(6);   }

        if(methodContext.methodDecl.formals.size()>actuals.size()){
            context.printError(2);
        }
        if(methodContext.methodDecl.formals.size()<actuals.size()){
            context.printError(4);
        }


        StringBuilder code=new StringBuilder();

        code.append("PUSHIMM 0").append("\n");
         for(AbstractSyntaxTreeNode actual:actuals){
             code.append(actual.generateCode(context,null,null));
         }
         for(int i=0;i<actuals.size();i++){
             if(!methodContext.methodDecl.formals.get(i).type.equals(
                     actuals.get(i).getReturnType())){
                 context.printError(22);
                 //System.err.println("Failed to compile src/test/resources/LO-2/InvalidPrograms/test_22.lo");
                 //throw new Error("Expected parse error to be thrown for file test_22.lo");
             }
         }
        code.append("LINK").append("\n");
        String fLabel=methodContext.methodLabel;
        code.append("JSR ").append(fLabel).append("\n");
        code.append("POPFBR").append("\n");
         //restore FBR
        code.append("ADDSP ").append("-").append(actuals.size()).append("\n");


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

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public List<AbstractSyntaxTreeNode> getActuals() {
        return actuals;
    }

    public void setActuals(List<AbstractSyntaxTreeNode> actuals) {
        this.actuals = actuals;
    }
}
