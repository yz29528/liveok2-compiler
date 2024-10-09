package assignment2;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhangyf2570
 * @date: 2024/9/11 19:36
 * @desc
 */
public class ParseTreeNode {
    public Symbol symbol;
    public String token;
    public List<ParseTreeNode> children=new ArrayList<>();

    public ParseTreeNode(){

    }

    public ParseTreeNode(Symbol symbol){
        this.symbol=symbol;
    }

    public ParseTreeNode(Symbol symbol, String tokenValue){
        this.symbol=symbol;
        this.token=tokenValue;
    }


    public ParseTreeNode(Symbol symbol, ParseTreeNode...nodes){
        this.symbol=symbol;
        for(ParseTreeNode node:nodes) {
            children.add (node);
        }
    }


    public Symbol getSymbol() {
        return symbol;
    }

    public void setSymbol(Symbol symbol) {
        this.symbol = symbol;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public List<ParseTreeNode> getChildren() {
        return children;
    }

    public void setChildren(List<ParseTreeNode> children) {
        this.children = children;
    }


}
