package eval;

import node.*;
import syntax.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * System tests for the semantic actions of the programming language.
 */
class EvaluationTest {

    private Parser parser;
    private Environment env;

    @BeforeEach
    void setUp() {
        parser = new Parser();
        env = new Environment();
    }

    @Test
    void testAssignment() throws SyntaxException, EvalException {
        assertEquals(1, parser.parse("var x = 1; wr x").eval(env));
    }

    @Test
    void testEvalError() throws SyntaxException {
        Node parseTree = parser.parse("wr x");
        assertThrows(EvalException.class, () -> parseTree.eval(env));
    }

    @Test
    void testAssociation() throws SyntaxException, EvalException {
        assertEquals(3, parser.parse("wr 10 - 4 - 3").eval(env));
    }

    @Test
    void testPrecedence() throws SyntaxException, EvalException {
        assertEquals(3, parser.parse("wr 6 / (10 - 8)").eval(env));
    }

    @Test
    void testNegative() throws SyntaxException, EvalException {
        assertEquals(7, parser.parse("wr 10 + -3").eval(env));
    }

    @Test
    void testNegativeVariable() throws SyntaxException, EvalException {
        assertEquals(-4, parser.parse("var x = 4; wr -x").eval(env));
    }

    @Test
    void testDoubleNegative() throws SyntaxException, EvalException {
        assertEquals(3, parser.parse("wr --3").eval(env));
    }

    @Test
    void testEnvironment() throws SyntaxException, EvalException {
        assertEquals(1, parser.parse("var x = 1; var y = x; wr y").eval(env));
    }

    @Test
    void testReassignment() throws SyntaxException, EvalException {
        assertEquals(2, parser.parse("var x = 1; x = x + 1; wr x").eval(env));
    }

    @Test
    void testMulBeforeAdd() throws SyntaxException, EvalException {
        assertEquals(14, parser.parse("wr 2 + 3 * 4").eval(env));
    }

    @Test
    void testDecimalDivision() throws SyntaxException, EvalException {
        assertEquals(3.5, parser.parse("wr 7 / 2").eval(env));
    }

    @Test
    void testComment() throws SyntaxException, EvalException {
        assertEquals(5, parser.parse("wr 5 // this is ignored").eval(env));
    }

    @Test
    void testTrailingSemicolon() {
        assertThrows(SyntaxException.class, () -> parser.parse("wr 1;"));
    }

    @Test
    void testMissingExpression() {
        assertThrows(SyntaxException.class, () -> parser.parse("var x = ; wr 1"));
    }

    @Test
    void testRd() throws SyntaxException, EvalException {
        System.setIn(new ByteArrayInputStream("4.1\n4.2".getBytes()));
        assertEquals(8.3, parser.parse("var x; var y; rd x; rd y; wr y + x").eval(env));
    }

    @Test
    void testIfThen() throws SyntaxException, EvalException {
        assertEquals(5, parser.parse("var x = 1; if x < 2 then x = 5; wr x").eval(env));
    }

    @Test
    void testIfElse() throws SyntaxException, EvalException {
        assertEquals(9, parser.parse("if 3 > 4 then wr 1 else wr 9").eval(env));
    }

    @Test
    void testIfFalseNoElse() throws SyntaxException, EvalException {
        assertEquals(1, parser.parse("var x = 1; if x > 2 then x = 7; wr x").eval(env));
    }

    @Test
    void testWhile() throws SyntaxException, EvalException {
        assertEquals(10, parser.parse("var i = 0; while i < 10 do i = i + 1; wr i").eval(env));
    }

    @Test
    void testBeginEnd() throws SyntaxException, EvalException {
        String prg = "var x = 0; var i = 1; "
                   + "while i <= 3 do begin x = x + i; i = i + 1 end; wr x";
        assertEquals(6, parser.parse(prg).eval(env));
    }

    @Test
    void testRelops() throws SyntaxException, EvalException {
        assertEquals(1, parser.parse("if 2 <> 3 then wr 1 else wr 0").eval(env));
        assertEquals(1, parser.parse("if 3 == 3 then wr 1 else wr 0").eval(env));
        assertEquals(0, parser.parse("if 3 >= 4 then wr 1 else wr 0").eval(env));
        assertEquals(1, parser.parse("if 3 <= 3 then wr 1 else wr 0").eval(env));
        assertEquals(1, parser.parse("if 3 < 4 then wr 1 else wr 0").eval(env));
        assertEquals(0, parser.parse("if 3 > 4 then wr 1 else wr 0").eval(env));
    }

    @Test
    void testGcd() throws SyntaxException, EvalException {
        System.setIn(new ByteArrayInputStream("25\n15".getBytes()));
        String prg = "var a; var b; rd a; rd b; "
                   + "while a<>b do if a>b then a=a-b else b=b-a; wr a";
        assertEquals(5, parser.parse(prg).eval(env));
    }

    @Test
    void testFibonacci() throws SyntaxException, EvalException {
        System.setIn(new ByteArrayInputStream("10".getBytes()));
        String prg = "var n; rd n; if n <= 2 then wr 1 else begin "
                   + "var a = 1; var b = 1; var i = 3; "
                   + "while i <= n do begin var temp = a; a = a + b; b = temp; i = i + 1 end; "
                   + "wr a end";
        assertEquals(55, parser.parse(prg).eval(env));
    }

    @Test
    void testIfMissingThen() {
        assertThrows(SyntaxException.class, () -> parser.parse("if 1 < 2 wr 1"));
    }

    @Test
    void testMissingRelop() {
        assertThrows(SyntaxException.class, () -> parser.parse("if 1 then wr 1"));
    }

    @Test
    void testUnclosedBegin() {
        assertThrows(SyntaxException.class, () -> parser.parse("begin wr 1"));
    }

    @Test
    void testDeclareThenAssign() throws SyntaxException, EvalException {
        assertEquals(5, parser.parse("var x; x = 5; wr x").eval(env));
    }

    @Test
    void testDeclareWithValue() throws SyntaxException, EvalException {
        assertEquals(3, parser.parse("var x = 3; wr x").eval(env));
    }

    @Test
    void testAssignInInnerScope() throws SyntaxException, EvalException {
        // assignment reaches the outer x
        assertEquals(7, parser.parse("var x = 1; begin x = 7 end; wr x").eval(env));
    }

    @Test
    void testShadowing() throws SyntaxException, EvalException {
        // the inner x is a different variable; the outer x is unchanged
        assertEquals(1, parser.parse("var x = 1; begin var x = 2; wr x end; wr x").eval(env));
    }

    @Test
    void testAssignUndeclared() throws SyntaxException {
        Node tree = parser.parse("x = 1; wr x");
        assertThrows(EvalException.class, () -> tree.eval(env));
    }

    @Test
    void testRedeclare() throws SyntaxException {
        Node tree = parser.parse("var x = 1; var x = 2");
        assertThrows(EvalException.class, () -> tree.eval(env));
    }

    @Test
    void testScopeEnds() throws SyntaxException {
        Node tree = parser.parse("begin var y = 1 end; wr y");
        assertThrows(EvalException.class, () -> tree.eval(env));
    }

    @Test
    void testRdUndeclared() throws SyntaxException {
        System.setIn(new ByteArrayInputStream("4".getBytes()));
        Node tree = parser.parse("rd x; wr x");
        assertThrows(EvalException.class, () -> tree.eval(env));
    }

    @Test
    void testRdDeclared() throws SyntaxException, EvalException {
        System.setIn(new ByteArrayInputStream("4".getBytes()));
        assertEquals(4, parser.parse("var x; rd x; wr x").eval(env));
    }
}