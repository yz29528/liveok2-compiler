package assignment2;

import edu.utexas.cs.sam.io.Tokenizer;

/**
 * @author zhangyf2570
 * @date: 2024/10/2 17:59
 * @desc
 */
public class TokenPair {
    public String token;
    public Tokenizer.TokenType type;

    public TokenPair(String token, Tokenizer.TokenType type) {
        this.token = token;
        this.type = type;
    }


}
