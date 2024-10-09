package assignment2;

public enum SymbolType {
    NONTERMINAL,
    RESERVED_WORD,
    BINOP_VAL,
    UNOP_VAL,
    NUM_VAL,
    STRING_VAL,
    IDENTIFIER_VAL,
    EMPTY,
    END
}
/*
 LEFT_PARENTHESES, RIGHT_PARENTHESES,  //(   )
         QUESTION_MARK,//?
         colon,//:


         ORIGIN,SCALE,ROT,IS,   			 //保留字
         TO,STEP,DRAW,FOR,FROM, 			 //保留字
         T,					  			 //参数
         SEMICO,L_BRACKET,R_BRACKET,COMMA,//分隔符
         PLUS,MINUS,MUL,DIV,POWER,        //运算符
         FUNC,							 //函数(调用)
         CONST_ID,						 //常数
         NONTOKEN,					 	 //空记号(源程序结束)
         ERRTOKEN,                        //出错记号(非法输入)
         COLOR, RED, BLACK				 //画图颜色

 */