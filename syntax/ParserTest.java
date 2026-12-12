package syntax;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ParserTest {

    @Test
    void testIdentifier() throws SyntaxException {
        Parser parser = new Parser();
        String prg = "wr x";

        System.out.println(parser.parse(prg).toString());
    }

    @Test
    void testAddition() throws SyntaxException {
        Parser parser = new Parser();
        String prg = "wr x + 3";

        System.out.println(parser.parse(prg).toString());
    }

    @Test
    void testParens() throws SyntaxException {
        Parser parser = new Parser();
        String prg = "wr ((x))";

        System.out.println(parser.parse(prg).toString());
    }

    @Test
    void testAddMulPrecedence() throws SyntaxException {
        Parser parser = new Parser();
        String prg = "wr x + 1 / 2";

        System.out.println(parser.parse(prg).toString());
    }

    @Test
    void testSubtractionChain() throws SyntaxException {
        Parser parser = new Parser();
        String prg = "wr 10 - 4 - 3";

        System.out.println(parser.parse(prg).toString());
    }

    @Test
    void testDeclaration() throws SyntaxException {
        Parser parser = new Parser();
        String prg = "var x = 1; var y";

        System.out.println(parser.parse(prg).toString());
    }

    @Test
    void testSyntax_1() {
        Parser parser = new Parser();
        String prg = "wr x * *";

        assertThrows(SyntaxException.class, () -> {
            parser.parse(prg);
        });
    }

    @Test
    void testSyntax_missingOperand() {
        Parser parser = new Parser();
        String prg = "wr x +";

        assertThrows(SyntaxException.class, () -> {
            parser.parse(prg);
        });
    }

    @Test
    void testSyntax_varWithoutId() {
        Parser parser = new Parser();
        String prg = "var = 1";

        assertThrows(SyntaxException.class, () -> {
            parser.parse(prg);
        });
    }
}