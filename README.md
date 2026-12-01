# LiveOak-2 to SaM Compiler

**English** | [简体中文](README_CN.md)

A **LiveOak-2 (LO-2)** to **SaM (Stack Machine)** assembly compiler written in Java 11. Built on top of the UT Austin SIMPL (Summer 2022) LiveOak-2 compiler test framework (`lo2-to-sam-tester`), this project implements token integration, table-driven LL(1) predictive parsing, abstract syntax tree (AST) construction, static semantic checking, and stack-frame / heap-backed SaM code generation, bundled with `SaM-2.6.3.jar` and 100 JUnit 5 test cases.

---

## Key Features

- **Table-Driven LL(1) Predictive Parsing**:
  - `ProductionRulesFactory` transforms the LiveOak-2 EBNF grammar by eliminating `*`, `+`, and `?` closures and left-factoring expressions, method calls, and variable references into LL(1)-compatible production rules.
  - `TableDrivenPredictiveTable` computes `Nullable`, `FIRST`, `FOLLOW`, and `SELECT` sets via fixed-point iteration to construct the LL(1) predictive parsing table dynamically.
  - `TableDrivenParser` drives stack-based predictive parsing, records the leftmost derivation (`leftmostDerivation`), and builds the concrete parse tree (`ParseTreeNode`).
- **AST Construction & Two-Pass Method Registration**:
  - Reduces the concrete parse tree into a typed AST hierarchy (`AbstractSyntaxTreeNode`).
  - `ProgramNode` registers all method signatures into `GlobalContext.methodTable` before generating method bodies, supporting **forward method calls** and **recursion**.
- **Static Syntax & Semantic Validation**:
  - Detects and reports compile-time errors including: parameters declared on `main`, missing trailing `return` statement in a method body, calls to undefined methods, argument count/type mismatches, return type mismatches, invalid binary operand types, invalid identifiers, and mismatched parentheses/braces.
- **Short-Circuit Boolean Evaluation & Control Flow**:
  - Implements **short-circuit evaluation** for logical AND (`&`) and OR (`|`) by passing `labelTrue` / `labelFalse` jump targets through boolean expressions.
  - Supports `if (...) { ... } else { ... }`, `while (...) { ... }`, `break;`, and ternary conditional expressions `(cond ? expr1 : expr2)`.
- **Heap-Based String Runtime Library (`StrUtils`)**:
  - Uses SaM heap instructions (`MALLOC`, `PUSHIMMSTR`, `PUSHIND`, `STOREIND`, `CMP`, `ISNIL`, etc.) to implement null-terminated (`\0`) string operations: length calculation (`strLen`), reversal (`~`), concatenation (`+`), repetition (`*`, returning `""` when `times <= 0`), and lexicographical comparisons (`<`, `>`, `=`).

---

## Compilation Pipeline & Architecture

### Overall Pipeline

```mermaid
flowchart LR
    A["LiveOak-2 Source (.lo)"] --> B["Lexical Analysis (SamTokenizer)"]
    B --> C["LL(1) Predictive Parsing (TableDrivenPredictiveTable / TableDrivenParser)"]
    C --> D["Concrete Parse Tree (ParseTreeNode)"]
    D --> E["Abstract Syntax Tree (AST)"]
    E --> F["Semantic Check & Code Generation (GlobalContext / AST / StrUtils)"]
    F --> G["SaM Assembly (.sam)"]
```

### Stage Responsibilities

1. **Lexical Analysis**: `LiveOak2Compiler` uses `SamTokenizer` from `SaM-2.6.3.jar` (with `TokenizerOptions.PROCESS_STRINGS`) to tokenize `.lo` source files into `INTEGER`, `STRING`, `WORD`, and `OPERATOR` tokens while skipping comments.
2. **Table-Driven LL(1) Predictive Parsing**:
   - `TableDrivenPredictiveTable.build()` builds `predictiveParsingTable` from `ProductionRulesFactory` using automatically computed `Nullable`, `FIRST`, `FOLLOW`, and `SELECT` sets.
   - `TableDrivenParser.parseToken()` performs stack-driven parsing, populates `leftmostDerivation` and `tokenQueue`, and constructs the `ParseTreeNode` tree.
3. **AST Reduction & Context Management**: `TableDrivenParser.parseProgram()` walks the concrete parse tree to produce `ProgramNode`, `MethodDeclNode`, `BlockNode`, and statement/expression AST nodes, enforcing that every method block ends with a `ReturnNode`.
4. **Semantic Validation & SaM Code Generation**: `GlobalContext` and `MethodContext` maintain the global method table, local/parameter symbol tables (`FBR`-relative offsets and types), and unique label generation while emitting SaM assembly during AST traversal.

### SaM Calling Convention & Stack Frame Layout

`ProgramNode` emits a uniform bootstrap sequence at the top of the generated assembly; upon termination (`STOP`), `main`'s return value resides at stack address `0`:

```sam
PUSHIMM 0
LINK
JSR main
POPFBR
STOP
```

Across `CallNode` (caller) and `MethodDeclNode` (callee), stack slots relative to the Frame Base Register (`FBR`) are laid out as follows:

| Offset Relative to `FBR` | Slot Content | Description |
| :--- | :--- | :--- |
| `FBR - (n + 1)` | Return Value Slot | Reserved by caller via `PUSHIMM 0`; written by callee at `<methodName>End` via `STOREOFF -(n + 1)` |
| `FBR - n` ~ `FBR - 1` | Arguments / Formals (`n` slots) | Pushed in order by caller; formal `i` (`0 <= i < n`) maps to offset `i - n`; popped by caller via `ADDSP -n` |
| `FBR + 0` | Saved `FBR` | Pushed by `LINK` before `JSR`, restored by caller via `POPFBR` |
| `FBR + 1` | Return Address | Pushed automatically by `JSR`, consumed by callee's `JUMPIND` |
| `FBR + 2` ~ `FBR + c + 1` | Local Variables (`c` slots) | Allocated on entry via `ADDSP c` and reclaimed on exit via `ADDSP -c` |

---

## LiveOak-2 Language Overview

### Data Types

LiveOak-2 supports three primitive types:
- `int`: Signed integer
- `bool`: Boolean value (`true` = `1`, `false` = `0`)
- `String`: Heap-allocated, null-terminated (`\0`) string (the stack holds the heap pointer)

### Core EBNF Grammar

The grammar rules encoded in `ProductionRulesFactory.java` correspond to the following EBNF specification:

```ebnf
Program    ::= (MethodDecl)*
MethodDecl ::= Type MethodName "(" (Formals)? ")" "{" Body "}"
Body       ::= (VarDecl)* Block
Formals    ::= Type Identifier ("," Type Identifier)*
VarDecl    ::= Type Identifier ("," Identifier)* ";"
Block      ::= "{" (Stmt)+ "}"
Stmt       ::= "return" Expr ";"
             | "if" "(" Expr ")" Block "else" Block
             | "while" "(" Expr ")" Block
             | "break" ";"
             | Var "=" Expr ";"
             | ";"
Expr       ::= MethodName "(" (Actuals)? ")"
             | Var
             | Literal
             | "(" Unop Expr ")"
             | "(" Expr Binop Expr ")"
             | "(" Expr "?" Expr ":" Expr ")"
             | "(" Expr ")"
Actuals    ::= Expr ("," Expr)*
Type       ::= "int" | "bool" | "String"
```

> **Syntax Notes**:
> 1. All unary, binary, and ternary expressions **must be wrapped in parentheses `(...)`**, e.g., `(a + b)`, `(~a)`, `(!(a = 0))`, `(cond ? e1 : e2)`.
> 2. A method body must enclose its statements in an inner block `{ ... }` after any local variable declarations, and its final statement must be `return`.
> 3. Every `if` statement requires an `else` block (an empty branch may be written as `{ ; }`).
> 4. The `main` method must take zero parameters.

### Operators & Semantics

| Category | Operator | Operand Types | Return Type | Semantics |
| :--- | :--- | :--- | :--- | :--- |
| Arithmetic | `+`, `-`, `*`, `/`, `%` | `(int, int)` | `int` | Addition, subtraction, multiplication, division, modulo |
| Integer Comparison | `<`, `>`, `=` | `(int, int)` | `bool` | Less-than, greater-than, **equality** (single `=`) |
| Integer Negation | `~` | `int` | `int` | Arithmetic negation (multiplies by `-1`) |
| Boolean Logic | `&`, `|` | `(bool, bool)` | `bool` | Short-circuit logical AND, logical OR |
| Boolean Negation | `!` | `bool` | `bool` | Logical NOT |
| String Concatenation | `+` | `(String, String)` | `String` | Allocates and returns a concatenated heap string |
| String Repetition | `*` | `(String, int)` | `String` | Repeats the string `n` times; returns `""` if `n <= 0` |
| String Reversal | `~` | `String` | `String` | Allocates and returns a reversed heap string |
| String Comparison | `<`, `>`, `=` | `(String, String)` | `bool` | Lexicographical comparison |
| Ternary Conditional | `?:` | `(bool, T, T)` | `T` | Evaluates condition and yields the selected branch |

### Code Example

Recursive factorial example from [test_30.lo](src/test/resources/LO-2/ValidPrograms/test_30.lo):

```java
int main() {
    {
        return fact(5);
    }
}

int fact(int a) {
    int b;
    {
        if ((a = 0)) {
            b = 1;
        } else {
            b = (a * fact((a - 1)));
        }
        return b;
    }
}
```

---

## Project Structure

```text
liveok2-compiler/
├── build.gradle                                      # Gradle build config (Java 11, SaM dependency, fat JAR)
├── settings.gradle                                   # Project name config (rootProject.name = 'compiler')
├── gradlew / gradlew.bat                             # Gradle 7.1 wrapper scripts
├── SaM-2.6.3.jar                                     # SaM VM, assembler, and tokenizer library
├── README.md                                         # English documentation
├── README_CN.md                                      # Simplified Chinese documentation
└── src/
    ├── main/java/assignment2/
    │   ├── LiveOak2Compiler.java                     # Compiler CLI & compiler() entry point
    │   ├── ProductionRulesFactory.java               # LL(1) grammar production rule factory
    │   ├── ProductionRule.java                       # Production rule model
    │   ├── Symbol.java                               # Grammar symbol (nonterminal / terminal / ε / $)
    │   ├── SymbolType.java                           # Symbol type enum
    │   ├── TokenPair.java                            # Token wrapper
    │   ├── TableDrivenPredictiveTable.java           # Nullable/FIRST/FOLLOW & LL(1) table builder
    │   ├── TableDrivenParser.java                    # LL(1) stack parser, parse tree & AST builder
    │   ├── ParseTreeNode.java                        # Concrete parse tree node
    │   ├── StrUtils.java                             # SaM heap-based string runtime code generator
    │   ├── context/
    │   │   ├── GlobalContext.java                    # Global method table, label counter & error reporter
    │   │   └── MethodContext.java                    # Method context & local symbol table
    │   └── ast/
    │       ├── AbstractSyntaxTreeNode.java           # Common AST node interface
    │       ├── ProgramNode.java                      # Program root & main bootstrap generator
    │       ├── BlockNode.java                        # Statement block node
    │       ├── TypeNode.java                         # Type node
    │       ├── decl/
    │       │   ├── MethodDeclNode.java               # Method declaration & stack frame management
    │       │   ├── Formal.java                       # Formal parameter definition
    │       │   ├── VarDecl.java                      # Local variable declaration
    │       │   └── Varible.java                      # Symbol table entry (FBR offset & type)
    │       ├── expr/
    │       │   ├── BinopNode.java                    # Binary operations & short-circuit boolean codegen
    │       │   ├── UnopNode.java                     # Unary operations (~, !)
    │       │   ├── TernaryNode.java                  # Ternary conditional (?:)
    │       │   ├── CallNode.java                     # Method invocation & argument validation
    │       │   └── VarNode.java                      # Variable reference
    │       ├── literal/
    │       │   ├── IntNode.java                      # Integer literal
    │       │   ├── BoolNode.java                     # Boolean literal
    │       │   ├── StringNode.java                   # String literal
    │       │   └── IdentifierNode.java               # Identifier node
    │       └── stmt/
    │           ├── AssignNode.java                   # Assignment statement
    │           ├── IfElseNode.java                   # if-else statement
    │           ├── WhileNode.java                    # while loop statement
    │           ├── BreakNode.java                    # break statement
    │           └── ReturnNode.java                   # return statement & return-type check
    └── test/
        ├── java/assignment2/
        │   ├── LiveOak2CompilerTest.java             # 100 JUnit 5 end-to-end test cases
        │   └── SamTestRunner.java                    # SaM assembler & VM test harness (5s timeout)
        └── resources/LO-2/
            ├── ValidPrograms/                        # 70 valid programs (test_30.lo ~ test_99.lo)
            └── InvalidPrograms/                      # 30 invalid programs (test_0.lo ~ test_29.lo)
```

---

## Quick Start

### Prerequisites

- **JDK 11 or later**: `build.gradle` targets `JavaVersion.VERSION_11`.
- **Gradle**: Use the included Gradle Wrapper (Gradle 7.1, recommended) or a system Gradle installation (see the [Gradle Installation Guide](https://gradle.org/install/)).

### Building the Executable JAR

`build.gradle` packages the compiler along with `SaM-2.6.3.jar` into a standalone executable JAR at `build/libs/compiler.jar` with `Main-Class: assignment2.LiveOak2Compiler`.

- **Linux / macOS**:
  ```sh
  ./gradlew build
  ```
- **Windows (PowerShell / CMD)**:
  ```powershell
  .\gradlew.bat build
  ```
- **Using system Gradle**:
  ```sh
  gradle build
  ```

To build the JAR without running tests, append `-x test`:
```sh
./gradlew build -x test
```

### Compiling LiveOak-2 Source Files

Run the compiled JAR with input `.lo` and output `.sam` file paths:

```sh
java -jar build/libs/compiler.jar <input.lo> <output.sam>
```

Example:
```sh
java -jar build/libs/compiler.jar src/test/resources/LO-2/ValidPrograms/test_30.lo output.sam
```

### Running Generated SaM Assembly

1. **SaM Graphical Simulator (`SamUI`)**:
   The included `SaM-2.6.3.jar` specifies `Main-Class: edu.utexas.cs.sam.ui.SamUI`, allowing you to launch the UI and load/step through `.sam` assembly files:
   ```sh
   java -jar SaM-2.6.3.jar
   ```
2. **Programmatic Execution & Assertions**:
   Use [SamTestRunner.java](src/test/java/assignment2/SamTestRunner.java) in tests to assemble, run, and inspect stack/heap results automatically.

---

## Testing

The project includes a JUnit 5 (`org.junit.jupiter` 5.8.2) test suite with **100 test cases** in [LiveOak2CompilerTest.java](src/test/java/assignment2/LiveOak2CompilerTest.java).

### Running Tests

Run tests directly in any Gradle-compatible IDE or from the command line:

- **Linux / macOS**:
  ```sh
  ./gradlew test
  ```
- **Windows (PowerShell / CMD)**:
  ```powershell
  .\gradlew.bat test
  ```
- **Using system Gradle**:
  ```sh
  gradle test
  ```

### Test Suite Coverage

- **Valid Programs (70 cases: `ValidPrograms/test_30.lo` ~ `test_99.lo`)**:
  - Compiled to SaM assembly and executed in the SaM VM via `SamTestRunner` (with a 5-second execution timeout per case).
  - Covers recursive factorial, binary search on monotonic functions, GCD, prime counting, binary number summation, pseudo-random number generation, nested calls, short-circuit boolean logic, `while`/`break` loops, ternary expressions, and string concatenation/repetition/reversal/comparison.
- **Invalid Programs (30 cases: `InvalidPrograms/test_0.lo` ~ `test_29.lo`)**:
  - Asserts that compilation throws `Error` and prints `Failed to compile <file_path>` to `stderr`.
  - Covers missing `return` statements, parameters on `main`, missing method return types, undefined/case-mismatched method calls, argument count/type mismatches, return type mismatches, invalid operators, missing operands, and unbalanced parentheses/braces.
