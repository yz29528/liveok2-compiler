package assignment2;

/**
 * @author zhangyf2570
 * @date: 2024/9/9 15:40
 * @desc
 */
public class Symbol {
    private String value;
    private SymbolType type= SymbolType.NONTERMINAL;

    public Symbol(String value) {
        this.value = value;
    }

    public Symbol(String value, SymbolType type) {
        this.value = value;
        this.type = type;
    }

    public SymbolType getType() {
        return type;
    }

    public void setType(SymbolType type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public int hashCode(){


        return type.hashCode()+(value.hashCode());
    }
    @Override
    public boolean equals(Object symbol) {
        return this.value.equals(((Symbol)symbol).getValue())&&
                this.type.equals(((Symbol)symbol).getType());
    }
}
