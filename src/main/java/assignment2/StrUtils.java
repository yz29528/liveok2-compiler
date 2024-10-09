package assignment2;

import assignment2.context.GlobalContext;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zhangyf2570
 * @date: 2024/9/28 9:05
 * @desc
 */
public class StrUtils {
/*
*str_len
* */
    public static String strLen(GlobalContext context){
        StringBuilder code=new StringBuilder();
        String labelWhile=context.newLabel();
        String labelEnd=context.newLabel();
        code.append("DUP").append("\n");
        code.append(labelWhile).append(":\n");
        code.append("DUP").append("\n");
        code.append("PUSHIND").append("\n");
        code.append("ISNIL").append("\n");
        code.append("JUMPC ").append(labelEnd).append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("JUMP ").append(labelWhile).append("\n");
        code.append(labelEnd).append(":\n");
        code.append("SWAP").append("\n");
        code.append("SUB").append("\n");
        return code.toString();
    }

    public static String strRev(GlobalContext context,String paramStr){
        StringBuilder code=new StringBuilder();
        Map<String,Integer> symbolTable=new HashMap<>();
        symbolTable.put("srcStr",-1);

        symbolTable.put("len",1);
        symbolTable.put("dstStr",2);
        symbolTable.put("dst_ptr",3);
        int varCnt=3;
        int paramCnt=1;

        String labelWhile=context.newLabel();
        String labelEnd=context.newLabel();

        code.append("PUSHIMM 0").append("\n");
        code.append(paramStr);
        code.append("LINK").append("\n");
        code.append("ADDSP ").append(varCnt).append("\n");


        //str_len start
        code.append("PUSHOFF ").append(symbolTable.get("srcStr")) .append("\n");
        code.append(strLen(context));
        //str_len end
        code.append("DUP").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("len")).append("\n");

        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("MALLOC").append("\n");

        code.append("DUP").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("dstStr")).append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("len")).append("\n");
        code.append("ADD").append("\n");

        //dstStr[len]='\0'
        code.append("DUP").append("\n");
        code.append("PUSHIMM 0").append("\n");
        code.append("STOREIND").append("\n");

        code.append("PUSHIMM 1").append("\n");
        code.append("SUB").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("dst_ptr")).append("\n");

        code.append(labelWhile).append(":\n");
        code.append("PUSHOFF ").append(symbolTable.get("srcStr")).append("\n");
        code.append("PUSHIND").append("\n");
        code.append("ISNIL").append("\n");
        code.append("JUMPC ").append(labelEnd).append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("dst_ptr")).append("\n");
        code.append("DUP").append("\n");
        code.append("PUSHOFF ").append(symbolTable.get("srcStr")).append("\n");
        code.append("PUSHIND").append("\n");
        code.append("STOREIND").append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("SUB").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("dst_ptr")).append("\n");



        code.append("PUSHOFF ").append(symbolTable.get("srcStr")).append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("srcStr")).append("\n");

        code.append("JUMP ").append(labelWhile).append("\n");
        code.append(labelEnd).append(":\n");



        //code.append("PUSHFBR").append("\n");
        //code.append("PUSHIMM 1").append("\n");
        //code.append("ADD").append("\n");
        //code.append("POPSP").append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("dstStr")).append("\n");
        code.append("STOREOFF ").append(-paramCnt-1).append("\n");

        //code.append("PUSHFBR").append("\n");
        //code.append("POPSP").append("\n");
        code.append("ADDSP ").append(-varCnt).append("\n");

        code.append("POPFBR").append("\n");
        code.append("ADDSP ").append(-paramCnt).append("\n");//pop parameters
        return code.toString();
    }

    public static String strConcat(GlobalContext context,String paramStr1,String paramStr2){
        StringBuilder code=new StringBuilder();
        Map<String,Integer> symbolTable=new HashMap<>();

        symbolTable.put("srcStr1",-2);
        symbolTable.put("srcStr2",-1);

        symbolTable.put("dstStr",1);

       // symbolTable.put("dst_ptr",4);
       // symbolTable.put("dst_ptr",4);
        int varCnt=1;
        int paramCnt=2;


        String labelWhile1=context.newLabel();
        String labelEnd1=context.newLabel();
        String labelWhile2=context.newLabel();
        String labelEnd2=context.newLabel();



        code.append("PUSHIMM 0").append("\n");
        code.append(paramStr1);
        code.append(paramStr2);
        code.append("LINK").append("\n");
        code.append("ADDSP ").append(varCnt).append("\n");

        //str_len start
        code.append("PUSHOFF ").append(symbolTable.get("srcStr1")) .append("\n");
        code.append(strLen(context));
        //code.append("STOREOFF ").append(symbolTable.get("len1")).append("\n");
        //str_len end

        //str_len start
        code.append("PUSHOFF ").append(symbolTable.get("srcStr2")) .append("\n");
        code.append(strLen(context));
        //code.append("STOREOFF ").append(symbolTable.get("len2")).append("\n");
        //str_len end

        code.append("ADD").append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("MALLOC").append("\n");

        //save return  dst str
        code.append("DUP").append("\n");
        code.append("STOREOFF ").append(-paramCnt-1).append("\n");

        code.append("STOREOFF ").append(symbolTable.get("dstStr")).append("\n");


        code.append(labelWhile1).append(":\n");
        code.append("PUSHOFF ").append(symbolTable.get("srcStr1")) .append("\n");
        code.append("PUSHIND") .append("\n");
        code.append("ISNIL") .append("\n");
        code.append("JUMPC ").append(labelEnd1).append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("dstStr")).append("\n");
        code.append("DUP").append("\n");
        code.append("PUSHOFF ").append(symbolTable.get("srcStr1")) .append("\n");
        code.append("PUSHIND") .append("\n");
        code.append("STOREIND") .append("\n");
        code.append("PUSHIMM 1") .append("\n");
        code.append("ADD") .append("\n");
        code.append("STOREOFF ").append(symbolTable.get("dstStr")).append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("srcStr1")) .append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("srcStr1")) .append("\n");

        code.append("JUMP ").append(labelWhile1).append("\n");
        code.append(labelEnd1).append(":\n");


        code.append(labelWhile2).append(":\n");
        code.append("PUSHOFF ").append(symbolTable.get("srcStr2")) .append("\n");
        code.append("PUSHIND") .append("\n");
        code.append("ISNIL") .append("\n");
        code.append("JUMPC ").append(labelEnd2).append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("dstStr")).append("\n");
        code.append("DUP").append("\n");
        code.append("PUSHOFF ").append(symbolTable.get("srcStr2")) .append("\n");
        code.append("PUSHIND") .append("\n");
        code.append("STOREIND") .append("\n");
        code.append("PUSHIMM 1") .append("\n");
        code.append("ADD") .append("\n");
        code.append("STOREOFF ").append(symbolTable.get("dstStr")).append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("srcStr2")) .append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("srcStr2")) .append("\n");

        code.append("JUMP ").append(labelWhile2).append("\n");
        code.append(labelEnd2).append(":\n");

        code.append("PUSHOFF ").append(symbolTable.get("dstStr")).append("\n");
        code.append("PUSHIMM 0").append("\n");
        code.append("STOREIND").append("\n");

        code.append("ADDSP ").append(-varCnt).append("\n");

        code.append("POPFBR").append("\n");
        code.append("ADDSP ").append(-paramCnt).append("\n");//pop parameters
        return code.toString();
    }

    public static String strCmp(GlobalContext context,String paramStr1,String paramStr2){
        StringBuilder code=new StringBuilder();
        Map<String,Integer> symbolTable=new HashMap<>();

        symbolTable.put("srcStr1",-2);
        symbolTable.put("srcStr2",-1);


        // symbolTable.put("dst_ptr",4);
        // symbolTable.put("dst_ptr",4);
        int varCnt=0;
        int paramCnt=2;


        String labelWhile=context.newLabel();
        String labelEnd=context.newLabel();
        String labelWhile2=context.newLabel();
        String labelEnd2=context.newLabel();

        code.append("PUSHIMM 0").append("\n");
        code.append(paramStr1);
        code.append(paramStr2);
        code.append("LINK").append("\n");
        code.append("ADDSP ").append(varCnt).append("\n");
        code.append(labelWhile) .append(":\n");

        code.append("PUSHOFF ").append(symbolTable.get("srcStr1")).append("\n");
        code.append("PUSHIND").append("\n");
        code.append("PUSHOFF ").append(symbolTable.get("srcStr2")).append("\n");
        code.append("PUSHIND").append("\n");
        code.append("CMP").append("\n");

        code.append("DUP").append("\n");

        code.append("STOREOFF ").append(-paramCnt-1).append("\n");


        code.append("JUMPC ").append(labelEnd).append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("srcStr1")).append("\n");
        code.append("PUSHIND").append("\n");
        code.append("ISNIL").append("\n");
        code.append("JUMPC ").append(labelEnd).append("\n");


        code.append("PUSHOFF ").append(symbolTable.get("srcStr1")).append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("srcStr1")).append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("srcStr2")).append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("srcStr2")).append("\n");

        code.append("JUMP ").append(labelWhile).append("\n");
        code.append(labelEnd) .append(":\n");


        code.append("ADDSP ").append(-varCnt).append("\n");
        code.append("POPFBR").append("\n");
        code.append("ADDSP ").append(-paramCnt).append("\n");//pop parameters
        return code.toString();

    }
    public static String strRepeat(GlobalContext context,String paramStr,String times){
        StringBuilder code=new StringBuilder();
        Map<String,Integer> symbolTable=new HashMap<>();
        int varCnt=4;
        int paramCnt=2;
        symbolTable.put("srcStr",-2);
        symbolTable.put("times",-1);

        symbolTable.put("dstStr",1);
        symbolTable.put("index",2);
        symbolTable.put("dst_ptr",3);
        symbolTable.put("src_ptr",4);

        String labelWhile1=context.newLabel();
        String labelEnd1=context.newLabel();
        String labelWhile2=context.newLabel();
        String labelEnd2=context.newLabel();
        String labelStart=context.newLabel();
        String labelFinal=context.newLabel();

        code.append("PUSHIMM 0").append("\n");
        code.append(paramStr);
        code.append(times);
        code.append("LINK").append("\n");


/**/
        code.append("PUSHOFF ").append(symbolTable.get("times")) .append("\n");
        code.append("ISPOS").append("\n");
        code.append("JUMPC ").append(labelStart) .append("\n");

        code.append("PUSHIMMSTR \"\"").append("\n");
        code.append("STOREOFF ").append(-paramCnt-1).append("\n");

        code.append("JUMP ").append(labelFinal).append("\n");



        code.append(labelStart).append(":\n");
        code.append("ADDSP ").append(varCnt).append("\n");


        code.append("PUSHOFF ").append(symbolTable.get("srcStr")) .append("\n");
        code.append(strLen(context));

        code.append("PUSHOFF ").append(symbolTable.get("times")) .append("\n");
        code.append("TIMES").append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("MALLOC").append("\n");

        code.append("STOREOFF ").append(symbolTable.get("dstStr")) .append("\n");

//i=0
        code.append("PUSHIMM 0").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("index")) .append("\n");

//ts=s
        /*
        code.append("PUSHOFF ").append(symbolTable.get("srcStr")) .append("\n");
        code.append("STOREOFF ").append(symbolTable.get("src_ptr")) .append("\n");
        */
        code.append("PUSHOFF ").append(symbolTable.get("dstStr")) .append("\n");
        code.append("STOREOFF ").append(symbolTable.get("dst_ptr")) .append("\n");


        code.append(labelWhile1).append(":\n");

        code.append("PUSHOFF ").append(symbolTable.get("index")) .append("\n");
        code.append("PUSHOFF ").append(symbolTable.get("times")) .append("\n");
        code.append("EQUAL").append("\n");
        code.append("JUMPC ").append(labelEnd1).append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("srcStr")) .append("\n");
        code.append("STOREOFF ").append(symbolTable.get("src_ptr")) .append("\n");

        code.append(labelWhile2).append(":\n");


        code.append("PUSHOFF ").append(symbolTable.get("src_ptr")) .append("\n");
        code.append("PUSHIND").append("\n");
        code.append("ISNIL").append("\n");
        code.append("JUMPC ").append(labelEnd2).append("\n");

// *t++=*ts
        code.append("PUSHOFF ").append(symbolTable.get("dst_ptr")) .append("\n");
        code.append("DUP").append("\n");
        code.append("PUSHOFF ").append(symbolTable.get("src_ptr")) .append("\n");
        code.append("PUSHIND").append("\n");
        code.append("STOREIND").append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("dst_ptr")) .append("\n");


//tS++
        code.append("PUSHOFF ").append(symbolTable.get("src_ptr")) .append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("src_ptr")) .append("\n");


        code.append("JUMP ").append(labelWhile2).append("\n");
        code.append(labelEnd2).append(":\n");
//i++
        code.append("PUSHOFF ").append(symbolTable.get("index")) .append("\n");
        code.append("PUSHIMM 1").append("\n");
        code.append("ADD").append("\n");
        code.append("STOREOFF ").append(symbolTable.get("index")) .append("\n");

        code.append("JUMP ").append(labelWhile1).append("\n");
        code.append(labelEnd1).append(":\n");

        code.append("PUSHOFF ").append(symbolTable.get("dst_ptr")) .append("\n");
        code.append("PUSHIMM 0").append("\n");
        code.append("STOREIND").append("\n");

        code.append("PUSHOFF ").append(symbolTable.get("dstStr")) .append("\n");
        code.append("STOREOFF ").append(-paramCnt-1).append("\n");



        code.append("ADDSP ").append(-varCnt).append("\n");
        code.append(labelFinal).append(":\n");
        code.append("POPFBR").append("\n");
        code.append("ADDSP ").append(-paramCnt).append("\n");//pop parameters

        return code.toString();

    }

}
