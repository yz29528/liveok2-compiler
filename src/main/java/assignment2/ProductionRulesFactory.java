package assignment2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author zhangyf2570
 * @date: 2024/9/9 16:36
 * @desc
 */
/*
*:P2 P6 P7 P8 P9
+:P10
?:P5 P21
*/
public class ProductionRulesFactory {
    public static List<ProductionRule> build(){
        List<ProductionRule> rules=new ArrayList<>();

        /*  p2
        *    todo: <Program> → (<MethodDecl>)*
        *     =>
        *     <Program> → <AnyMethodDecl>
        *     <AnyMethodDecl> → <MethodDecl> <AnyMethodDecl>
        *     <AnyMethodDecl> → EMPTY
        * */
        rules.add(new ProductionRule(
                "Program",
                Arrays.asList(
                        new Symbol("AnyMethodDecl")
                )
        ));
        rules.add(new ProductionRule(
                "AnyMethodDecl",
                Arrays.asList(
                        new Symbol("MethodDecl"),
                        new Symbol("AnyMethodDecl")
                )
        ));
        rules.add(new ProductionRule(
                "AnyMethodDecl",
                Arrays.asList(
                        new Symbol("empty", SymbolType.EMPTY)
                )
        ));
/******************************************************************************************/
        /*  p5
        *   todo: <MethodDecl> → <Type> <MethodName> ( (<Formals>)? ) { <Body> }
        *    =>
        *    <MethodDecl> → <Type> <MethodName> ( <NullableFormals> ) { <Body> }
        *    <NullableFormals> → <Formals>
        *    <NullableFormals> → EMPTY
        *
        *
        * */
        rules.add(new ProductionRule(
                "MethodDecl",
                Arrays.asList(
                        new Symbol("Type"),
                        new Symbol("MethodName"),
                        new Symbol("(", SymbolType.RESERVED_WORD),
                        new Symbol("NullableFormals"),
                        new Symbol(")", SymbolType.RESERVED_WORD),
                        new Symbol("{", SymbolType.RESERVED_WORD),
                        new Symbol("Body"),
                        new Symbol("}", SymbolType.RESERVED_WORD)
                )
        ));
        rules.add(new ProductionRule(
                "NullableFormals",
                Arrays.asList(
                        new Symbol("Formals")
                )
        ));
        rules.add(new ProductionRule(
                "NullableFormals",
                Arrays.asList(
                        new Symbol("empty", SymbolType.EMPTY)
                )
        ));
/******************************************************************************************/
        /*  p6
        *     todo: <Body> → (<VarDecl>)* <Block>
        *      =>
        *      <Body> → <AnyVarDecl> <Block>
        *      <AnyVarDecl> → <VarDecl> <AnyVarDecl>
        *      <AnyVarDecl> → EMPTY
        *  */
        rules.add(new ProductionRule(
                "Body",
                Arrays.asList(
                        new Symbol("AnyVarDecl"),
                        new Symbol("Block")
                )
        ));
        rules.add(new ProductionRule(
                "AnyVarDecl",
                Arrays.asList(
                        new Symbol("VarDecl"),
                        new Symbol("AnyVarDecl")
                )
        ));
        rules.add(new ProductionRule(
                "AnyVarDecl",
                Arrays.asList(
                        new Symbol("empty", SymbolType.EMPTY)
                )
        ));
/******************************************************************************************/
        /*  p7
         *     todo: <Formals> → <Type> <Identifier> ( , <Type> <Identifier>)*
         *      =>
         *      <Formals> → <Type> <Identifier> <AnyTypeIdentifier>
         *      <AnyTypeIdentifier> → , <Type> <Identifier> <AnyTypeIdentifier>
         *      <AnyTypeIdentifier> → EMPTY
         *  */
        rules.add(new ProductionRule(
                "Formals",
                Arrays.asList(
                        new Symbol("Type"),
                        new Symbol("Identifier"),
                        new Symbol("AnyTypeIdentifier")
                )
        ));
        rules.add(new ProductionRule(
                "AnyTypeIdentifier",
                Arrays.asList(
                        new Symbol(",", SymbolType.RESERVED_WORD),
                        new Symbol("Type"),
                        new Symbol("Identifier"),
                        new Symbol("AnyTypeIdentifier")
                )
        ));
        rules.add(new ProductionRule(
                "AnyTypeIdentifier",
                Arrays.asList(
                        new Symbol("empty", SymbolType.EMPTY)
                )
        ));
/******************************************************************************************/
        /*  p8
         *     todo: <Actuals> → <Expr> ( , <Expr>)*
         *      =>
         *      <Actuals> → <Expr> <AnyExpr>
         *      <AnyExpr> → , <Expr> <AnyExpr>
         *      <AnyExpr> → EMPTY
         *  */
        rules.add(new ProductionRule(
                "Actuals",
                Arrays.asList(
                        new Symbol("Expr"),
                        new Symbol("AnyExpr")
                )
        ));
        rules.add(new ProductionRule(
                "AnyExpr",
                Arrays.asList(
                        new Symbol(",", SymbolType.RESERVED_WORD),
                        new Symbol("Expr"),
                        new Symbol("AnyExpr")
                )
        ));
        rules.add(new ProductionRule(
                "AnyExpr",
                Arrays.asList(
                        new Symbol("empty", SymbolType.EMPTY)
                )
        ));
/******************************************************************************************/
        /*  p9
         *     todo: <VarDecl> → <Type> <Identifier> (, <Identifier>)* ;
         *      =>
         *      <VarDecl> → <Type> <Identifier> <AnyIdentifier> ;
         *      <AnyIdentifier> → , <Identifier>  <AnyIdentifier>
         *      <AnyIdentifier> → EMPTY
         *  */
        rules.add(new ProductionRule(
                "VarDecl",
                Arrays.asList(
                        new Symbol("Type"),
                        new Symbol("Identifier"),
                        new Symbol("AnyIdentifier"),
                        new Symbol(";", SymbolType.RESERVED_WORD)
                )
        ));
        rules.add(new ProductionRule(
                "AnyIdentifier",
                Arrays.asList(
                        new Symbol(",", SymbolType.RESERVED_WORD),
                        new Symbol("Identifier"),
                        new Symbol("AnyIdentifier")
                )
        ));
        rules.add(new ProductionRule(
                "AnyIdentifier",
                Arrays.asList(
                        new Symbol("empty", SymbolType.EMPTY)
                )
        ));
/******************************************************************************************/
        /*  p10
        * todo:  Block → { (<Stmt>)+ }
        *  =>
        *  <Block> → { <Stmt> <AnyStmt> }
        *  <AnyStmt> → <Stmt><AnyStmt>
        *   <AnyStmt> →  <Stmt>
        *         */
        rules.add(new ProductionRule(
                "Block",
                Arrays.asList(
                        new Symbol("{", SymbolType.RESERVED_WORD),
                        new Symbol("Stmt"),
                        new Symbol("AnyStmt"),
                        new Symbol("}", SymbolType.RESERVED_WORD)
                )
        ));

        rules.add(new ProductionRule(
                "AnyStmt",
                Arrays.asList(
                        new Symbol("Stmt"),
                        new Symbol("AnyStmt")
                )
        ));

        rules.add(new ProductionRule(
                "AnyStmt",
                Arrays.asList(
                        new Symbol("empty", SymbolType.EMPTY)
                )
        ));

/******************************************************************************************/
        /*  p11  */
        rules.add(new ProductionRule(
                "Stmt",
                Arrays.asList(
                        new Symbol("return", SymbolType.RESERVED_WORD),
                        new Symbol("Expr"),
                        new Symbol(";", SymbolType.RESERVED_WORD)
                )
        ));
/******************************************************************************************/
        /*  p12  */
        rules.add(new ProductionRule(
                "Stmt",
                Arrays.asList(
                        new Symbol("if", SymbolType.RESERVED_WORD),
                        new Symbol("(", SymbolType.RESERVED_WORD),
                        new Symbol("Expr"),
                        new Symbol(")", SymbolType.RESERVED_WORD),
                        new Symbol("Block"),
                        new Symbol("else", SymbolType.RESERVED_WORD),
                        new Symbol("Block")
                )
        ));
/******************************************************************************************/
        /*  p13  */
        rules.add(new ProductionRule(
                "Stmt",
                Arrays.asList(
                        new Symbol("while", SymbolType.RESERVED_WORD),
                        new Symbol("(", SymbolType.RESERVED_WORD),
                        new Symbol("Expr"),
                        new Symbol(")", SymbolType.RESERVED_WORD),
                        new Symbol("Block")
                )
        ));
/******************************************************************************************/
        /*  p14  */
        rules.add(new ProductionRule(
                "Stmt",
                Arrays.asList(
                        new Symbol("break", SymbolType.RESERVED_WORD),
                        new Symbol(";", SymbolType.RESERVED_WORD)
                )
        ));
/******************************************************************************************/
/*  p15  */
        rules.add(new ProductionRule(
                "Stmt",
                Arrays.asList(
                        new Symbol("Var"),
                        new Symbol("=", SymbolType.RESERVED_WORD),
                        new Symbol("Expr"),
                        new Symbol(";", SymbolType.RESERVED_WORD)
                        )
        ));
/******************************************************************************************/

        /*  p16  */
        rules.add(new ProductionRule(
                "Stmt",
                Arrays.asList(
                        new Symbol(";", SymbolType.RESERVED_WORD)
                )
        ));
 /******************************************************************************************/

        /*  p21       $       p26  */
    /*
    *   todo:  <Expr>-> <MethodName> ( <Actuals>? )
               <Expr>-> <Var>
               =>
               * <Expr> -> <Identifier> <NullableCall>
               * <NullableCall> -> empty
               * <NullableCall> -> ( <Actuals>? )
               *      */
        rules.add(new ProductionRule(
                "Expr",
                Arrays.asList(new Symbol("MethodNameOrVar"),
                        new Symbol("NullableCall")
                )
        ));
        rules.add(new ProductionRule(
                "MethodNameOrVar",
                Arrays.asList(new Symbol("Identifier")
                )
        ));


        rules.add(new ProductionRule(
                "NullableCall",
                Arrays.asList(new Symbol("empty", SymbolType.EMPTY))
        ));

/*  p21  */
        /*
    *   todo:  <Expr>-> <MethodName> ( <Actuals>? )
    *    <Expr>-> <MethodName> ( <NullableActuals> )
    *    <NullableActuals> -> <Actuals>
    *    <NullableActuals> -> empty
         */
        rules.add(new ProductionRule(
                //"Expr",
                "NullableCall",
                Arrays.asList(
                        //new Symbol("MethodName"),
                        new Symbol("(", SymbolType.RESERVED_WORD),
                        new Symbol("NullableActuals"),
                        new Symbol(")", SymbolType.RESERVED_WORD)
                )
        ));

        rules.add(new ProductionRule(
                "NullableActuals",
                Arrays.asList(
                        new Symbol("Actuals")
                )
        ));

        rules.add(new ProductionRule(
                "NullableActuals",
                Arrays.asList(
                        new Symbol("empty", SymbolType.EMPTY)
                )
        ));
/******************************************************************************************/














 /*  p22  -   p25  */
        rules.add(new ProductionRule(
                        "Expr",
                Arrays.asList(
                        new Symbol("(", SymbolType.RESERVED_WORD),
                        new Symbol("Expr1")
        )
        )
        );
        rules.add(new ProductionRule(
                        "Expr1",
                        Arrays.asList(
                                new Symbol("Expr"),
                                new Symbol("Expr2")
                        )
                )
        );



/*  p22  */
        rules.add(new ProductionRule(
                "Expr2",
                Arrays.asList(
                        new Symbol("?", SymbolType.RESERVED_WORD),
                        new Symbol("Expr"),
                        new Symbol(":", SymbolType.RESERVED_WORD),
                        new Symbol("Expr"),
                        new Symbol(")", SymbolType.RESERVED_WORD)
                )
        ));
/******************************************************************************************/
/*  p23  */
        rules.add(new ProductionRule(
                "Expr2",
                Arrays.asList(
                        //new Symbol("(", TokenType.RESERVED_WORD),
                        //new Symbol("Expr"),
                        new Symbol("Binop"),
                        new Symbol("Expr")
                        ,new Symbol(")", SymbolType.RESERVED_WORD)
                )
        ));
/******************************************************************************************/
        /*  p24  */
        rules.add(new ProductionRule(
                "Expr1",
                Arrays.asList(
                        //new Symbol("(", TokenType.RESERVED_WORD),
                        new Symbol("Unop"),
                        new Symbol("Expr")
                        ,new Symbol(")", SymbolType.RESERVED_WORD)
                )
        ));
/******************************************************************************************/
        /*  p25  */
        rules.add(new ProductionRule(
                "Expr2",
                Arrays.asList(
                         //new Symbol("(", TokenType.RESERVED_WORD),
                        //new Symbol("Expr")
                        new Symbol(")", SymbolType.RESERVED_WORD)
                )
        ));
/******************************************************************************************/





        /*  p26  see p21*/

/******************************************************************************************/
        /*  p27 */
        rules.add(new ProductionRule(
                "Expr",
                Arrays.asList(new Symbol("Literal"))
        ));
/******************************************************************************************/



        /*  p28 */
        for(String token :Arrays.asList("+","-","*","/","%","&","|","<",">","=")) {
            rules.add(new ProductionRule(
                    "Binop",
                    Arrays.asList(new Symbol(token, SymbolType.BINOP_VAL))
            ));
        }
/******************************************************************************************/
        /*  p29 */
        for(String token :Arrays.asList("~","!")) {
            rules.add(new ProductionRule(
                    "Unop",
                    Arrays.asList(new Symbol(token, SymbolType.UNOP_VAL))
            ));
        }
/******************************************************************************************/






        /*  p32 */
        rules.add(new ProductionRule(
                "Type",
                Arrays.asList(new Symbol("int", SymbolType.RESERVED_WORD))
        ));
/******************************************************************************************/
        /*  p33 */
        rules.add(new ProductionRule(
                "Type",
                Arrays.asList(new Symbol("bool", SymbolType.RESERVED_WORD))
        ));
/******************************************************************************************/
        /*  p34 */
        rules.add(new ProductionRule(
                "Type",
                Arrays.asList(new Symbol("String", SymbolType.RESERVED_WORD))
        ));
/******************************************************************************************/



        /*  p35  */
        rules.add(new ProductionRule(
                "Literal",
                Arrays.asList(new Symbol("Num"))
        ));
/******************************************************************************************/
  /*  p36 */
        rules.add(new ProductionRule(
                "Literal",
                Arrays.asList(new Symbol("true", SymbolType.RESERVED_WORD))
        ));
/******************************************************************************************/

                         /*
        p37
        */
        rules.add(new ProductionRule(
                "Literal",
                Arrays.asList(new Symbol("false", SymbolType.RESERVED_WORD))
        ));
/******************************************************************************************/
                      /*
        p38
        */
        rules.add(new ProductionRule(
                "Literal",
                Arrays.asList(new Symbol("String"))
        ));
/******************************************************************************************/








                      /*
        p40
        */
        rules.add(new ProductionRule(
                "MethodName",
                Arrays.asList(new Symbol("Identifier"))
        ));





/******************************************************************************************/
              /*
        p41
        */
        rules.add(new ProductionRule(
                "Var",
                Arrays.asList(new Symbol("Identifier"))
        ));
/******************************************************************************************/
              /*
        p42
        */
        rules.add(new ProductionRule(
                "Num",
                Arrays.asList(new Symbol("NUM_VAL", SymbolType.NUM_VAL))
        ));
/******************************************************************************************/
              /*
        p43
        */
        rules.add(new ProductionRule(
                "String",
                Arrays.asList(
                        //new Symbol("\"", SymbolType.RESERVED_WORD),
                        new Symbol("STRING_VAL", SymbolType.STRING_VAL)
                        //,new Symbol("\"", SymbolType.RESERVED_WORD)
                        )
        ));
/******************************************************************************************/
      /*
      p44
        */
        rules.add(new ProductionRule(
                "Identifier",
                Arrays.asList(new Symbol("IDENTIFIER_VAL", SymbolType.IDENTIFIER_VAL))
        ));
/******************************************************************************************/

return rules;
    }
}
