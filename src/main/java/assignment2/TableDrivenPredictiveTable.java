package assignment2;

import java.util.*;

/**
 * @author zhangyf2570
 * @date: 2024/9/9 14:24
 * @desc
 */
public class TableDrivenPredictiveTable {

    private static List<ProductionRule> productionRules=ProductionRulesFactory.build();
    private String fileName;
    private static Set<String> nonTerminals=new HashSet<>();
    private static Set<Symbol> terminals=new HashSet<>();
    private static Set<String> nullableSet=new HashSet<>();

    public static Map<String,Symbol> tokenMap=new HashMap<>();
    private static Map<String,Set<Symbol>> firstSet=new HashMap<>();
    private static Map<String,Set<Symbol>> followSet=new HashMap<>();

    public static Map<String,Map<String,ProductionRule>> predictiveParsingTable=new HashMap<>();
    /*
 1.用集合R表示可空非终结符集合，初始状态集合R为空

  2.遍历所有产生式，若存在A->w,w为空，则将A加入Q集合中

  3.若有产生式A->x1x2x3x4... x1，x2，x3，x4都在集合Q中，则把A加入到A中 4.重复步骤3,直至集合Q不再变化
 可以用拓扑排序解决此问题。方便起见不用了。
  */


    private static boolean nullable(List<Symbol> arr){

        if(arr.size()==1&& (new Symbol("empty", SymbolType.EMPTY).equals(arr.get(0)))) {
            return true;
        }
        for(Symbol symbol:arr){
        if(symbol.getType()!= SymbolType.NONTERMINAL
                || !nullableSet.contains(symbol.getValue())){
            return false;
        }
        }
        return true;
    }
    private static Set<Symbol> first(List<Symbol> arr) {
        Set<Symbol> set=new HashSet<>();
        for(Symbol symbol:arr){
            if(symbol.getType()== SymbolType.NONTERMINAL){

                set.addAll(firstSet.get(symbol.getValue()));

            }else{
                set.add(symbol);
            }
            if(symbol.getType()!= SymbolType.NONTERMINAL || !nullableSet.contains(symbol.getValue()))
                break;
        }
        return set;
    }

    private static void initNullableSet(){
        for(ProductionRule rule:productionRules){
            if(rule.getRightHandSide().size()==1
                    &&rule.getRightHandSide().get(0).getType()== SymbolType.EMPTY
            ) {
                nullableSet.add(rule.getLeftHandSide());
            }
        }
        int lastSetSize=0;
        do {
            lastSetSize=nullableSet.size();
            for (ProductionRule rule : productionRules) {
              if(nullable(rule.getRightHandSide())){
                  nullableSet.add(rule.getLeftHandSide());
              }
            }
        }while(lastSetSize<nullableSet.size());
    }

    private static boolean mergreNonEmptyElements(Set<Symbol> set,Set<Symbol> newSet){
        Symbol empty=new Symbol("empty", SymbolType.EMPTY);
        boolean updateFlag=false;
        for(Symbol symbol:newSet){
            if(!empty.equals(symbol)&&!set.contains(symbol)){
                set.add(symbol);
                updateFlag=true;
            }
        }
        return updateFlag;
    }
    /*
    todo: 对于 X -> ... 这条产生式而言，
           【1】若右边第一个符号是终结符或 ε  ，则直接将其加入 First（X）
             【2】若右边第一个符号是非终结符，则将其 First 集的的非 ε  元素加入 First（X）
               【3】若右边第一个符号是非终结符而且紧随其后的是很多个非终结符，这个时候就要注意是否有 ε  。
                  【3.1】若第 i 个非终结符的 First 集有 ε  ，则可将第 i+1 个非终结符去除 ε  的 First 集加入 First（X）。
                   [3.2】若所有的非终结符都能够推导出 ε ，则将  ε  也加入到 First（X）

     */
    private static void initFirstSet(){
        //【1】若右边第一个符号是终结符或 ε  ，则直接将其加入 First（X）
        for (ProductionRule rule : productionRules) {
           if(rule.getRightHandSide().get(0).getType()!= SymbolType.NONTERMINAL){
               firstSet.get(rule.getLeftHandSide()).add(rule.getRightHandSide().get(0));
           }
        }
        boolean updateFlag=false;
        int totalSize=0;
        do {
            updateFlag=false;
            totalSize=0;
            for(Set<Symbol> set:firstSet.values()){
                totalSize+=set.size();
            }//System.out.println("totalSize " +totalSize +"\n");

            for (ProductionRule rule:productionRules) {
               //todo: 【2】若右边第一个符号是非终结符，则将其 First 集的的非 ε  元素加入 First（X）
                //todo: 3若右边第一个符号是非终结符而且紧随其后的是很多个非终结符，这个时候就要注意是否有 ε  。
                // todo: 3.1若第 i 个非终结符的 First 集有 ε  ，则可将第 i+1 个非终结符去除 ε  的 First 集加入 First（X）
                // todo: 3.2 若所有的非终结符都能够推导出 ε ，则将  ε  也加入到 First（X）
                List<Symbol> arr=rule.getRightHandSide();

                for(int i = 0; i<arr.size() && arr.get(i).getType() == SymbolType.NONTERMINAL; i++) {

                        updateFlag =
                                mergreNonEmptyElements(
                                firstSet.get(rule.getLeftHandSide()),
                                firstSet.get(arr.get(i).getValue())) || updateFlag;

                    if(!nullableSet.contains(arr.get(i))){
                     break;
                    }
                    if(i==arr.size()-1){
                        firstSet.get(rule.getLeftHandSide()).add(new Symbol("empty", SymbolType.EMPTY));
                    }
                }
            }
        } while(updateFlag);
    }



     /*
    todo:
    FOLLOW集求法：1.先把#放在开始符号（第一个非终结符）的FOLLOW集中
    2.若A->αBβ是个产生式，那么把FIRST（β）（除了ε）放在FOLLOW（B）中。
    3.若A->αB或A->αBβ（ε∈FIRST（β）），
    那么把FOLLOW（A）加入到FOLLOW（B）中。
    这里的αBβ中的α和β形式很自由，可以是一个终结符或者非终结符，也可以是多个，甚至是空字也是可以的，
    比如A->aCBd，这里你可以把α看成aC，β看成d，也可以把α看成a，β看成Bd。
      */
    private static void initFollowSet() {
        followSet.get("Program").add(new Symbol("$", SymbolType.END));
        boolean updateFlag=false;
        do {
            updateFlag=false;
            for (ProductionRule rule:productionRules) {
                List<Symbol> arr=rule.getRightHandSide();
                for(int i=0;i<arr.size();i++) {
                    if (arr.get(i).getType() == SymbolType.NONTERMINAL) {

                       // if("Actuals".equals(arr.get(i).getValue())&&first(arr.subList(i+1,arr.size())).contains(new Symbol("(", SymbolType.RESERVED_WORD))){
                       //     System.out.println("reminder    __________ \n");
                       // }

                        updateFlag = mergreNonEmptyElements(
                                followSet.get(arr.get(i).getValue()),
                                first(arr.subList(i+1,arr.size()))
                        )||updateFlag  ;
                      // todo: 若A→αB或A→αBβ,且β ⇒ ∗ \stackrel{*}\Rightarrow ⇒∗ε（即ε∈FIRST(β)），
                        //
                        if (i == arr.size() - 1 || nullable(arr.subList(i+1,arr.size())) ) {
                           //todo:则将 FOLLOW(A)加入FOLLOW(B)中（此处 α 可以为空）。
                            //if("Actuals".equals(arr.get(i).getValue())&&followSet.get(rule.getLeftHandSide()).contains(new Symbol("(", SymbolType.RESERVED_WORD))){
                              //  System.out.println("reminder    __________ \n");
                           // }




                            updateFlag =  mergreNonEmptyElements(
                                    followSet.get(arr.get(i).getValue()),
                                    followSet.get(rule.getLeftHandSide())
                            )||updateFlag ;
                        }

                    }
                }
            }
        } while(updateFlag);


    }

    private static void putPredictiveParsingTable(String nonTerminal,String token,ProductionRule rule) {
        predictiveParsingTable.get(nonTerminal).put(token,rule);
    }
    public static ProductionRule getPredictiveParsingTable(String nonTerminal,String token) {


        return predictiveParsingTable.get(nonTerminal).get(token);
    }

    private static void initPredictiveParsingTable() {
        int totalSize=0;
        for(ProductionRule rule:productionRules){
            List<Symbol> arr=rule.getRightHandSide();
            Set<Symbol> selectSet=new HashSet<>();
            if(nullable(arr)){
                selectSet.addAll(first(arr));
                mergreNonEmptyElements(selectSet,followSet.get(rule.getLeftHandSide()));
            }else{
                selectSet.addAll(first(arr));
            }
            String nonTerminal=rule.getLeftHandSide();


            totalSize+=selectSet.size();
            for(Symbol symbol:selectSet){
                String token= symbol.getValue();
                /**/
                if(getPredictiveParsingTable(nonTerminal,token)!=null) {
                    //System.out.println("______________\n");
                    //System.out.println("repeat_ " + nonTerminal + "____" + token + "\n");
                    String str=nonTerminal+"->";
                    for(Symbol s:getPredictiveParsingTable(nonTerminal,token).getRightHandSide()){

                        str+="   "+s.getValue();
                    }
                    //System.out.println(str);
                    str=nonTerminal+"->";
                    for(Symbol s:rule.getRightHandSide())
                        str+="   "+s.getValue();
                    //System.out.println(str+ "\n");
                    //System.out.println("______________\n");
                }


                putPredictiveParsingTable(nonTerminal,token,rule);
            }
        }
        //System.out.println("initPredictiveParsingTable totalSize " +totalSize +"\n");
    }
    private static void initTokenMap() {
        for(Symbol sb:terminals) {
            tokenMap.put(sb.getValue(),sb);
        }
        tokenMap.remove("empty");
        tokenMap.remove("STRING_VAL");
        tokenMap.remove("IDENTIFIER_VAL");
        tokenMap.remove("NUM_VAL");
        tokenMap.remove("=");
    }
    public static void build(){
            for(ProductionRule rule:productionRules){
                nonTerminals.add(rule.getLeftHandSide());
                for(Symbol sb:rule.getRightHandSide())
                    if(sb.getType()!= SymbolType.NONTERMINAL)
                terminals.add(sb);
            }

        initTokenMap();

            initNullableSet();


            /*
            for each A do {
         FIRST[A] = FOLLOW[A] = { };
        }
        */
           for(String nonTerminal:nonTerminals){
               firstSet.put(nonTerminal,new HashSet<Symbol>());
               followSet.put(nonTerminal,new HashSet<Symbol>());
               predictiveParsingTable.put(nonTerminal,new HashMap<String,ProductionRule>());
          }

        initFirstSet();
           //print();
        initFollowSet();
        int totalSize=0;
        for(Set<Symbol> set:followSet.values()){
            totalSize+=set.size();
        }
        //System.out.println("followSet totalSize " +totalSize +"\n");
        initPredictiveParsingTable();


    }
    public static void print() {

        //System.out.println("_____________terminals__________________________\n");
        for(Symbol s:terminals){
            System.out.println(s.getValue()+"   \n");
        }



        //System.out.println("_____________nullset__________________________\n");
        String string="nullset: ";
        for(String s:nullableSet)
            string+=" "+s;
        //System.out.println(string);

        //System.out.println("_____________first__________________________\n");
        for(String t:firstSet.keySet()) {
            Set<Symbol> set = firstSet.get(t);
            String str=t+": ";
            for(Symbol s: set){
                str+=s.getValue() +"   ";
            }
            str+="\n";
            System.out.println(str);
        }
       // System.out.println("_____________follow__________________________\n");
       for(String t:followSet.keySet()) {

           Set<Symbol> set = followSet.get(t);
           String str=t+": ";
           for(Symbol s: set){
               str+=s.getValue() +"   ";
           }
           str+="\n";
           //System.out.println(str);
       }
        }


}
