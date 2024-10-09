package assignment2.ast;

import assignment2.context.GlobalContext;

public interface AbstractSyntaxTreeNode {
    default String generateCode(GlobalContext context, String... params) {
        return null;
    }
    default String getReturnType( ) {
        return null;
    }
}
