package assignment2.ast;

import assignment2.context.GlobalContext;

import java.util.List;

/**
 * @author zhangyf2570
 * @date: 2024/9/19 15:14
 * @desc
 */
public class BlockNode implements AbstractSyntaxTreeNode {
    public List<AbstractSyntaxTreeNode> stmtList;

    public BlockNode(List<AbstractSyntaxTreeNode> stmtList) {
        this.stmtList = stmtList;
    }

    public String generateCode(GlobalContext context, String... params) {
        String labelBreak=params[1];
        StringBuilder code=new StringBuilder();
        for(AbstractSyntaxTreeNode item:stmtList) {
            code.append(item.generateCode(context,null,labelBreak));
        }
        return code.toString();
    }

}
