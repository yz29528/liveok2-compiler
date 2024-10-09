package assignment2;

import assignment2.ast.AbstractSyntaxTreeNode;
import assignment2.ast.BlockNode;
import assignment2.ast.ProgramNode;
import assignment2.ast.decl.Formal;
import assignment2.ast.decl.MethodDeclNode;
import assignment2.ast.decl.VarDecl;
import assignment2.ast.expr.BinopNode;
import assignment2.ast.expr.CallNode;
import assignment2.ast.expr.TernaryNode;
import assignment2.ast.expr.UnopNode;
import assignment2.ast.expr.VarNode;
import assignment2.ast.literal.BoolNode;
import assignment2.ast.literal.IntNode;
import assignment2.ast.literal.StringNode;
import assignment2.ast.stmt.AssignNode;
import assignment2.ast.stmt.BreakNode;
import assignment2.ast.stmt.IfElseNode;
import assignment2.ast.stmt.ReturnNode;
import assignment2.ast.stmt.WhileNode;
import assignment2.context.GlobalContext;
import edu.utexas.cs.sam.io.SamTokenizer;
import edu.utexas.cs.sam.io.Tokenizer.TokenType;

import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;


/**
 * @author zhangyf2570
 * @date: 2024/9/11 19:32
 * @desc
 */
public class TableDrivenParser {


    private String fileName;
    private Deque<Symbol> stack = new LinkedList<>();
    public  LinkedList<ProductionRule> leftmostDerivation = new LinkedList<>();
    private  LinkedList<String> tokenQueue = new LinkedList<>();
    public ParseTreeNode root;
    private static Symbol STRING_VAL=new Symbol("STRING_VAL", SymbolType.STRING_VAL);
    private static Symbol EQUAL=new Symbol("=", SymbolType.BINOP_VAL);
    private static Symbol ASSIGN=new Symbol("=", SymbolType.RESERVED_WORD);
    private static Symbol IDENTIFIER_VAL=new Symbol("IDENTIFIER_VAL", SymbolType.IDENTIFIER_VAL);
    private static Symbol NUM_VAL=new Symbol("NUM_VAL", SymbolType.NUM_VAL);

    private  List<TokenPair> tokenPairs = new ArrayList<>();

    public TableDrivenParser(){
        TableDrivenPredictiveTable.build();
        stack.push(new Symbol("$", SymbolType.END));
        Symbol start =new Symbol("Program", SymbolType.NONTERMINAL);
        stack.push(start);
    }

    public void buildParseTree() {
        Symbol start =new Symbol("Program", SymbolType.NONTERMINAL);
        root =new ParseTreeNode(start);
        buildParseTree(root,leftmostDerivation.poll());
    }
    public void printError(int number){
        String fn=this.fileName.replaceAll("\\\\","/") ;
        //System.out.println("Failed to compile "+fn);
       System.err.println("Failed to compile "+fn);
        throw new Error("Failed to compile "+fn);
    }
    public void buildParseTree(ParseTreeNode root, ProductionRule currentRule) {

        for(Symbol symbol:currentRule.getRightHandSide()){
            ParseTreeNode tempNode=new ParseTreeNode(symbol);
            if(symbol.getType()== SymbolType.NONTERMINAL) {
                buildParseTree(tempNode,leftmostDerivation.poll());
            }else if(symbol.getType()!= SymbolType.EMPTY&&symbol.getType()!= SymbolType.END){
                tempNode.token=tokenQueue.poll();
            }
            root.children.add(tempNode);
        }
    }

    public Symbol checkType(String token,TokenType type){
        //todo:
        if(type==TokenType.STRING){
            return STRING_VAL;
        }
        if(TableDrivenPredictiveTable.tokenMap.containsKey(token)){
            return TableDrivenPredictiveTable.tokenMap.get(token);
        }
        if("=".equals(token)){
            if(tokenQueue.size()>=2&&"(".equals(tokenQueue.get(tokenQueue.size()-2))){
                return EQUAL;
            }
            return ASSIGN;
        }else if("$".equals(token)){
            return new Symbol("$", SymbolType.END);

        }else if(type==TokenType.INTEGER||Pattern.matches("([0-9])+", token)){
            return NUM_VAL;
        }else if(Pattern.matches("[a-zA-Z]([a-zA-Z0-9’_’])*", token)){
            return IDENTIFIER_VAL;
        }else{
            throw new Error("invalid indetifier");
        }
        //return null;
    }

    public String compile(SamTokenizer f,String fileName) {
        this.fileName=fileName;
        while (f.peekAtKind() != TokenType.EOF) {
            switch (f.peekAtKind()) {
                case INTEGER: tokenPairs.add(new TokenPair(String.valueOf(f.getInt()),TokenType.INTEGER));break;
                case STRING: tokenPairs.add(new TokenPair(f.getString(),TokenType.STRING));break;
                case WORD: tokenPairs.add(new TokenPair(f.getWord(),TokenType.WORD));break;
                case OPERATOR: tokenPairs.add(new TokenPair(String.valueOf(f.getOp()),TokenType.OPERATOR));break;

                case FLOAT: f.getFloat();  continue;
                case COMMENT: f.getComment(); continue;
                case CHARACTER: f.getCharacter(); continue;
            }
        }
        tokenPairs.forEach((tokenPair)->parseToken(tokenPair.token,tokenPair.type));
        this.parseToken("$",null);
        this.buildParseTree();
        AbstractSyntaxTreeNode ast=this.parseProgram();
        String pgm=ast.generateCode(new GlobalContext(fileName),null,null);
        //System.out.println(pgm);
        return pgm;
    }
    public void parseToken(String token,TokenType type) {
        String tokenType= checkType(token,type).getValue();
        while(!stack.isEmpty()&&!tokenType.equals(stack.peek().getValue())){
            Symbol noterminal=stack.pop();
            if(!TableDrivenPredictiveTable.predictiveParsingTable.containsKey(noterminal.getValue())){
                printError(0);
            }
            ProductionRule rule=
                    TableDrivenPredictiveTable.getPredictiveParsingTable(noterminal.getValue(),tokenType);
            if(rule==null){
                printError(0);
            }
            /*
            if(rule==null){
                if("0".equals(token)&&TokenType.INTEGER==type ){
                    printError(1);
                  }

                if(":".equals(token)&&TokenType.OPERATOR==type ){
                   printError(10);

                }
                if(")".equals(token)&&TokenType.OPERATOR==type && ")".equals(tokenType)){
                   if("foo".equals(tokenPairs.get(1).token)){
                       printError(14);
                   }

                    printError(12);
                }

                if("~".equals(token)&&TokenType.OPERATOR==type && "~".equals(tokenType)){
                    //test fails
                    if("Expr".equals(noterminal.getValue())){
                        //

                        printError(28);
                    }

                    printError(15);
                }

                if("-".equals(token)&&TokenType.OPERATOR==type && "-".equals(tokenType)){
                   printError(16);
                }
                if("(".equals(token)&&TokenType.OPERATOR==type && "(".equals(tokenType)){

                   printError(17);

                }
                if("main".equals(token)&&TokenType.WORD==type && "IDENTIFIER_VAL".equals(tokenType)){
                    if("int".equals(tokenPairs.get(2).token)){
                       printError(26);
                    }
                    printError(19);
                }
                if("?".equals(token)&&TokenType.OPERATOR==type && "?".equals(tokenType)){
                   printError(21);
                }
                if("}".equals(token)&&TokenType.OPERATOR==type && "}".equals(tokenType)){
                  printError(25);
                }
                if("b".equals(token)&&TokenType.WORD==type && "IDENTIFIER_VAL".equals(tokenType)) {
                    printError(29);
                }

                if("{".equals(token)&&TokenType.OPERATOR==type && "{".equals(tokenType)){
                    printError(27);
                }
            }
             */
            List<Symbol> arr =rule.getRightHandSide();
            for(int i=arr.size()-1;i>=0;i--){
                if(arr.get(i).getType()!= SymbolType.EMPTY) {
                    stack.push(arr.get(i));
                }
            }
            String str=rule.getLeftHandSide()+"->";
            for(Symbol s:rule.getRightHandSide()){
                str+="   "+s.getValue();
            }
            //System.out.println(str);
            leftmostDerivation.offer(rule);
        }
        stack.pop();
        tokenQueue.offer(token);
    }

    public AbstractSyntaxTreeNode parseProgram(){
        List<AbstractSyntaxTreeNode> methodDeclList=new ArrayList<>();
        for(ParseTreeNode methodDecl:parseRecusive(root.children.get(0),1)){
            methodDeclList.add(parseMethodDecl(methodDecl));
        }
        return new ProgramNode(methodDeclList);
    }
    private AbstractSyntaxTreeNode parseMethodDecl(ParseTreeNode root) {
        String type=parseReservedWord(root.children.get(0));
        String methodName=parseIdentifier(root.children.get(1));
        List<Formal> formals=new ArrayList<>();
        ParseTreeNode nullableFormalsDerivation=root.children.get(3);

        if(nullableFormalsDerivation.children.get(0).symbol.getType()!= SymbolType.EMPTY) {

            ParseTreeNode formalsDerivation=nullableFormalsDerivation.children.get(0);

            formals.add(new Formal(
                    parseReservedWord(formalsDerivation.children.get(0))
                    ,parseIdentifier(formalsDerivation.children.get(1))
            ));

            List<ParseTreeNode> formalList =parseRecusive(formalsDerivation.children.get(2),2);

            for (int i = 0; i < formalList.size(); i += 2) {
                formals.add(new Formal(
                        parseReservedWord(formalList.get(i))
                        ,parseIdentifier(formalList.get(i+1))
                ));
            }
        }
        ParseTreeNode body=root.children.get(6);
        List<VarDecl> varDecls=new ArrayList<>();
        for( ParseTreeNode varDecl:parseRecusive(body.children.get(0),1)){
            varDecls.add((VarDecl)parseVarDecl(varDecl));
        }

        AbstractSyntaxTreeNode block=parseBlock(body.children.get(1));
        BlockNode blockNode=(BlockNode)block;
        if(blockNode.stmtList.get(blockNode.stmtList.size()-1).getClass()!=ReturnNode.class){
            printError(0);
            //System.err.println("Failed to compile src/test/resources/LO-2/InvalidPrograms/test_0.lo");
            //throw new Error("Expected parse error to be thrown for file test_0.lo");
        }

return new MethodDeclNode(type, methodName, formals, varDecls,block);
    }

    private VarDecl parseVarDecl(ParseTreeNode root) {
        String type=parseReservedWord(root.children.get(0));
        List<String> varibles=new ArrayList<>();
        varibles.add(parseIdentifier(root.children.get(1)));
        for(ParseTreeNode identifier :parseRecusive(root.children.get(2),1)){
            varibles.add(parseIdentifier(identifier));
        }
            return new VarDecl(type,varibles);
    }


    private AbstractSyntaxTreeNode parseBlock(ParseTreeNode root){

        List<AbstractSyntaxTreeNode> stmtList=new ArrayList<>();
        AbstractSyntaxTreeNode stmtNode= parseStmt(root.children.get(1));
        if(stmtNode!=null){
            stmtList.add(stmtNode);
        }
        for(ParseTreeNode node : parseRecusive(root.children.get(2),1)){
            stmtNode= parseStmt(node);
            if(stmtNode!=null){
                stmtList.add(stmtNode);
            }
        }
    return new BlockNode(stmtList);
    }

    private String parseIdentifier(ParseTreeNode root){
        if(root.symbol.getType()== SymbolType.IDENTIFIER_VAL){
            return root.getToken();
        }
        return parseIdentifier(root.children.get(0));
    }


    private String parseReservedWord(ParseTreeNode root){
        if(root.symbol.getType()== SymbolType.RESERVED_WORD
        ||root.symbol.getType()== SymbolType.BINOP_VAL
                ||root.symbol.getType()== SymbolType.UNOP_VAL
        ){
            return root.getToken();
        }
        return parseReservedWord(root.children.get(0));
    }

    private AbstractSyntaxTreeNode parseStmt(ParseTreeNode root){
        switch (root.children.get(0).symbol.getValue()) {
            case "return":
                return new ReturnNode(parseTypeExpr(root.children.get(1)));
            case "if":
                return new IfElseNode(parseTypeExpr(root.children.get(2)),
                        parseBlock(root.children.get(4)),
                        parseBlock(root.children.get(6))
                );
            case "while":
                return new WhileNode(parseTypeExpr(root.children.get(2)),
                        parseBlock (root.children.get(4))
                );
            case "break":
                return new BreakNode();
            case "Var":
                return new AssignNode(parseIdentifier(root.children.get(0)), parseTypeExpr(root.children.get(2)));
            default:
                return null;
        }
    }

    private List<ParseTreeNode> parseRecusive(ParseTreeNode root,int length){
        List<ParseTreeNode> recusives =new ArrayList<>();
        while(root.children.size()>1){
            for(int i=root.children.size()-1-length;i<root.children.size()-1;i++){
                recusives.add(root.children.get(i));
            }
            root=root.children.get(root.children.size()-1);
        }
        return recusives;
    }

    private AbstractSyntaxTreeNode parseTypeExpr(ParseTreeNode root){
        AbstractSyntaxTreeNode ast=null;
        switch (root.children.get(0).symbol.getValue()) {
            case "(":
                return parseTypeExpr1(root.children.get(1));
            case "Literal":
                return parseLiteral(root);
            case "MethodNameOrVar":
                //Var
                if(root.children.get(1).children.size()==1){
                    ast=new VarNode(parseIdentifier(root.children.get(0)));
                }else{
                // MethodNamei ( (Actuals)? )
                    /*
                     *     todo: <Actuals> → <Expr> ( , <Expr>)*
                     *      =>
                     *      <Actuals> → <Expr> <AnyExpr>
                     *      <AnyExpr> → , <Expr> <AnyExpr>
                     *      <AnyExpr> → EMPTY
                     *  */
                    List<AbstractSyntaxTreeNode> actualList=new ArrayList<>();
                    ParseTreeNode nullableActuals = root.children.get(1).children.get(1);
                    List<ParseTreeNode> exprs=new ArrayList<>();
                    if(nullableActuals.children.get(0).symbol.getType()!= SymbolType.EMPTY) {
                        ParseTreeNode actuals=nullableActuals.children.get(0);
                        exprs.add(actuals.children.get(0));
                    exprs.addAll(parseRecusive(actuals.children.get(1),1));
                    for(ParseTreeNode expr:exprs){
                        actualList.add(parseTypeExpr(expr));
                    }
                    }
                    ast=new CallNode(parseIdentifier(root.children.get(0)),actualList);
                }
                break;
        }
        return ast;
    }

    private AbstractSyntaxTreeNode parseTypeExpr1(ParseTreeNode root){
        if("Unop".equals(root.children.get(0).symbol.getValue())){
            return new UnopNode(parseReservedWord(root.children.get(0)),parseTypeExpr(root.children.get(1)));
        }else{
            List<ParseTreeNode> expr2=root.children.get(1).children;
            switch(expr2.get(0).symbol.getValue()){

                case "Binop":
                    return new BinopNode(parseReservedWord(expr2.get(0)),
                            parseTypeExpr(root.children.get(0)),
                            parseTypeExpr(expr2.get(1))
                    );

                case "?":
                    return new TernaryNode(
                            parseTypeExpr(root.children.get(0))
                            ,parseTypeExpr(expr2.get(1))
                            ,parseTypeExpr(expr2.get(3)));

          default:
              return parseTypeExpr(root.children.get(0));
            }
        }
    }



    private AbstractSyntaxTreeNode parseLiteral(ParseTreeNode root){
        if(root.symbol.getType()!= SymbolType.NONTERMINAL){
            AbstractSyntaxTreeNode ast=null;
            switch(root.symbol.getType()){
                case NUM_VAL:
                    ast=new IntNode(root.getToken());
                    break;
                case STRING_VAL:
                    ast=new StringNode(root.getToken());
                    break;
                case RESERVED_WORD:
                    ast=new BoolNode(root.getToken());
            }
            return ast;
        }
        return parseLiteral(root.children.get(0));
    }

/**/



}