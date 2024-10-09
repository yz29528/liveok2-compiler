package assignment2.ast.decl;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.context.GlobalContext;
import assignment2.context.MethodContext;

import java.util.List;

public class MethodDeclNode implements AbstractSyntaxTreeNode {
    public String type;
    public String methodName;
    public List<Formal> formals;
    public List<VarDecl> varDecls;
    public AbstractSyntaxTreeNode block;

    public MethodDeclNode(String type, String methodName,
                          List<Formal> formals, List<VarDecl> varDecls,
                          AbstractSyntaxTreeNode block) {
       // formals.remove(null);
        this.type = type;
        this.methodName = methodName;
        this.formals = formals;
        this.varDecls = varDecls;
        this.block = block;

    }

    public String generateCode(GlobalContext context, String... params) {
        if(methodName.equals("main")&&formals.size()>0){
        context.printError(0);
        //System.err.println("failed to compile src/test/resources/LO-2/InvalidPrograms/test_18.lo");
        //throw new Error("Expected parse error to be thrown for file test_18.lo");
    }
        context.enableMethodContext(methodName);
        StringBuilder code=new StringBuilder();
        MethodContext methodContext=context.methodTable.get(methodName);
        int offset=2;
        int c=0;
        for(VarDecl varDecl:varDecls){
            for(String identifier:varDecl.identifiers) {
                methodContext.symbolTable.put(identifier, new Varible(offset++,varDecl.type));
                c++;
            }
        }

        for(int i=formals.size()-1;i>=0;i--){
            offset=i-formals.size();
            methodContext.symbolTable.put(formals.get(i).identifier,new Varible(offset,formals.get(i).type));
        }
        code.append(methodContext.methodLabel).append(":\n");
        //code.append(methodContext.methodLabel).append(":\n");
        //ADDSP c // c is number of locals
        code.append("ADDSP ").append(c).append("\n");
        //Code for B
        code.append(block.generateCode(context,null,null));

        //fEnd:
        code.append(methodContext.fEnd).append(":\n");

        //STOREOFF r //r is offset of rv slot

        code.append("STOREOFF ").append(-formals.size()-1).append("\n");
        //ADDSP –c //pop locals off
        code.append("ADDSP ").append(-c).append("\n");
        //JUMPIND //return to caller

        code.append("JUMPIND").append("\n");
        return code.toString();
    }

}
