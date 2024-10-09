
package assignment2;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhangyf2570
 * @date: 2024/9/9 14:37
 * @desc
 */

public class ProductionRule {
    private String leftHandSide;
    private List<Symbol> rightHandSide;

    public ProductionRule(String leftHandSide, List<Symbol> rightHandSide) {
        this.leftHandSide = leftHandSide;
        List<Symbol> arr=new ArrayList<>();
       for(Symbol symbol:rightHandSide){
           arr.add(symbol);
       }
        this.rightHandSide = arr;
    }

    public String getLeftHandSide() {
        return leftHandSide;
    }

    public void setLeftHandSide(String leftHandSide) {
        this.leftHandSide = leftHandSide;
    }

    public List<Symbol> getRightHandSide() {
        return rightHandSide;
    }

    public void setRightHandSide(List<Symbol> rightHandSide) {
        this.rightHandSide = rightHandSide;
    }

}
