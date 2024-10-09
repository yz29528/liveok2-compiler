package assignment2.ast;

import assignment2.ast.decl.MethodDeclNode;
import assignment2.context.GlobalContext;
import assignment2.context.MethodContext;

import java.util.List;

/**
 * @author zhangyf2570
 * @date: 2024/9/19 9:24
 * @desc
 */
public class ProgramNode implements AbstractSyntaxTreeNode{

    List<AbstractSyntaxTreeNode> methodDeclList;

    public ProgramNode(List<AbstractSyntaxTreeNode> methodDeclList) {

        this.methodDeclList = methodDeclList;
    }

    public String generateCode(GlobalContext context, String... params) {
        for(AbstractSyntaxTreeNode item:methodDeclList){
            MethodDeclNode methodDecl=(MethodDeclNode)item;
            context.methodTable.put(methodDecl.methodName,
                    new MethodContext(methodDecl.methodName,methodDecl.methodName+"End",methodDecl.type,methodDecl));
        }
        StringBuilder code=new StringBuilder();


            code.append("PUSHIMM 0").append("\n");
            code.append("LINK").append("\n");
            code.append("JSR ").append("main").append("\n");
            code.append("POPFBR").append("\n");
            code.append("STOP\n");


        for(AbstractSyntaxTreeNode item:methodDeclList) {
            code.append(item.generateCode(context,null,null));
        }
        return code.toString();
    }
}
