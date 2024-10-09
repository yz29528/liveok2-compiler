package assignment2.ast.decl;

/**
 * @author zhangyf2570
 * @date: 2024/9/29 15:08
 * @desc
 */
public class Varible {
    public int offset;
    public String type;

    public Varible(int offset, String type) {
        this.offset = offset;
        this.type = type;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }


}
