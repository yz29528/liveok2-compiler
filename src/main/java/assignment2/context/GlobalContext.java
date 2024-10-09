package assignment2.context;

import assignment2.LiveOak2Compiler;
import assignment2.ast.decl.Varible;

import java.util.HashMap;
import java.util.Map;

public class GlobalContext {
    private static final String labelPrefix="label";
    private int labelCount=0;
    public Map<String,MethodContext> methodTable = new HashMap<>();
    public MethodContext currentMethodContext =null;
    public String fileName=null;
    public GlobalContext(String fileName){
         this.fileName=fileName;
    }
    public void enableMethodContext(String methodName){
        currentMethodContext=methodTable.get(methodName);
    }
    public void printError(int number){
        String fn=this.fileName.replaceAll("\\\\","/") ;
        System.err.println("Failed to compile "+fn);
        throw new Error("Expected parse error to be thrown for file "+fn);
    }

    public String newLabel(){
        return labelPrefix+labelCount++;
    }

    public void setLocalVarible(String var,int offset, String type){
        currentMethodContext.symbolTable.put(var,new Varible(offset,type));
    }

    public Varible getLocalVarible(String var){
        return currentMethodContext.symbolTable.get(var);
    }



   /*public void setMethodLabel(String methodName,String label){
         methodTable.put(methodName,label);
    }
    public String getMethodLabel(String methodName){
        return methodTable.get(methodName);
    }
    */
}
