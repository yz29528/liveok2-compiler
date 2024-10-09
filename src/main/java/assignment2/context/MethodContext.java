package assignment2.context;

import assignment2.ast.decl.MethodDeclNode;
import assignment2.ast.decl.Varible;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zhangyf2570
 * @date: 2024/9/25 14:39
 * @desc
 */
public class MethodContext {
    public String methodLabel;
    public String fEnd;
    public String returnType;
    public Map<String, Varible> symbolTable = new HashMap<>();
    public MethodDeclNode methodDecl;


    public MethodContext(String methodLabel, String fEnd, String returnType,MethodDeclNode methodDecl) {
        this.methodLabel = methodLabel;
        this.fEnd = fEnd;
        this.returnType = returnType;
        this.methodDecl=methodDecl;
    }
}
