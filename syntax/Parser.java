package syntax;

import node.*;

/**
 * A recursive descent parser
 */
public class Parser {

    private Lexer lexer;
    private Token lookahead;

    /**
     * Parse an input program and return a Node that is the root of the
     * resulting parse tree.
     *
     * @param program String to be scanned and parsed
     * @return the Root Node of a parse tree
     * @throws SyntaxException - If there is a syntax error
     */
    public Node parse(String program) throws SyntaxException {
        lexer = new Lexer(program);
        lookahead = lexer.next(); //"prime the pump"
        Block block = parseBlock();
        match("EOF");
        return block;
    }

    /**
     * Parses a Block nonterminal: stmt ';' block | stmt
     */
    private Block parseBlock() throws SyntaxException {
        Stmt stmt = parseStmt();

        if (lookahead.equalType(";")) {
            match(";");
            Block block = parseBlock();
            return new Block(lexer.getPosition(), stmt, block);
        } 
        else {
            return new Block(lexer.getPosition(), stmt);
        }
    }

    /**
     * Parses a Stmt nonterminal: assn | decl | rd | wr | if | while | begin
     */
    private Stmt parseStmt() throws SyntaxException {
        if (lookahead.equalType("id")) {
            return parseAssn();
        } 
        else if (lookahead.equalType("var")) {
            return parseDecl();
        } 
        else if (lookahead.equalType("rd")) {
            return parseRd();
        } 
        else if (lookahead.equalType("if")) {
            return parseIf();
        } 
        else if (lookahead.equalType("while")) {
            return parseWhile();
        } 
        else if (lookahead.equalType("begin")) {
            return parseBegin();
        } 
        else {
            return parseWr();   // match("wr") throws if this isn't a wr
        }
    }

    /**
     * Parses an Assn nonterminal: id '=' expr
     */
    private Assn parseAssn() throws SyntaxException {
        Token id = lookahead;
        match("id");
        match("=");
        Expr expr = parseExpr();
        return new Assn(lexer.getPosition(), id, expr);
    }

    /**
     * Parses a Decl nonterminal: 'var' id | 'var' id '=' expr
     */
    private Decl parseDecl() throws SyntaxException {
        match("var");
        Token id = lookahead;
        match("id");

        if (lookahead.equalType("=")) {
            match("=");
            Expr expr = parseExpr();
            return new Decl(lexer.getPosition(), id, expr);
        } 
        else {
            return new Decl(lexer.getPosition(), id);
        }
    }

    /**
     * Parses a Wr statement: 'wr' expr
     */
    private Wr parseWr() throws SyntaxException {
        match("wr");
        Expr expr = parseExpr();
        return new Wr(lexer.getPosition(), expr);
    }

    /**
     * Parses an Rd statement: 'rd' id
     */
    private Rd parseRd() throws SyntaxException {
        match("rd");
        Token id = lookahead;
        match("id");
        return new Rd(lexer.getPosition(), id);
    }

    /**
     * Parses an If statement: 'if' boolexpr 'then' stmt ['else' stmt]
     */
    private If parseIf() throws SyntaxException {
        match("if");
        BoolExpr cond = parseBoolExpr();
        match("then");
        Stmt thenStmt = parseStmt();

        if (lookahead.equalType("else")) {
            match("else");
            Stmt elseStmt = parseStmt();
            return new If(lexer.getPosition(), cond, thenStmt, elseStmt);
        } 
        else {
            return new If(lexer.getPosition(), cond, thenStmt);
        }
    }

    /**
     * Parses a While statement: 'while' boolexpr 'do' stmt
     */
    private While parseWhile() throws SyntaxException {
        match("while");
        BoolExpr cond = parseBoolExpr();
        match("do");
        Stmt body = parseStmt();
        return new While(lexer.getPosition(), cond, body);
    }

    /**
     * Parses a Begin statement: 'begin' block 'end'
     */
    private Begin parseBegin() throws SyntaxException {
        match("begin");
        Block block = parseBlock();
        match("end");
        return new Begin(lexer.getPosition(), block);
    }

    /**
     * Parses a BoolExpr nonterminal: expr relop expr
     */
    private BoolExpr parseBoolExpr() throws SyntaxException {
        Expr left = parseExpr();
        Relop relop = parseRelop();
        Expr right = parseExpr();
        return new BoolExpr(lexer.getPosition(), left, relop, right);
    }

    /**
     * Parses an Expr nonterminal: term addop expr | term
     */
    private Expr parseExpr() throws SyntaxException {

        Term term = parseTerm();
        Addop addop = parseAddop();

        if (addop == null) {
            return new Expr(term);
        } 
        else {
            Expr expr = parseExpr();
            expr.append(new Expr(term, addop, null));
            return expr;
        }
    }

    /**
     * Parses a Term nonterminal: fact mulop term | fact
     */
    private Term parseTerm() throws SyntaxException {

        Fact fact = parseFact();
        Mulop mulop = parseMulop();

        if (mulop == null) {
            return new Term(fact);
        } 
         {
            Term term = parseTerm();
            term.append(new Term(fact, mulop, null));
            return term;
        }
    }

    /**
     * Parses a Fact nonterminal: id | num | '(' expr ')' | '-' fact
     */
    private Fact parseFact() throws SyntaxException {

        Token current = lookahead;

        if (current.equalType(new Token("id"))) {
            match("id");
            return new FactId(lexer.getPosition(), current);

        } 
        else if (current.equalType(new Token("num"))) {
            match("num");
            return new FactNum(lexer.getPosition(), current);

        } 
        else if (current.equalType(new Token("-"))) {
            match("-");
            Fact fact = parseFact();
            return new FactNeg(lexer.getPosition(), fact);

        } 
        else {
            match("(");
            Expr expr = parseExpr();
            match(")");
            return new FactExpr(lexer.getPosition(), expr);
        }
    }

    /**
     * Parses an Addop nonterminal and returns it.
     * @return a Node that represent an addop, or null if there is none
     */
    private Addop parseAddop() throws SyntaxException {
        Token addop = lookahead;
        if (addop.equalType("+")) {
            match("+");
            return new Addop(lexer.getPosition(), addop);

        } 
        else if (addop.equalType("-")) {
            match("-");
            return new Addop(lexer.getPosition(), addop);

        } 
        else {
            return null;
        }
    }

    /**
     * Parses a Mulop nonterminal and returns it.
     * @return a Node that represents a mulop, or null if there is none
     */
    private Mulop parseMulop() throws SyntaxException {
        Token mulop = lookahead;
        if (mulop.equalType("*")) {
            match("*");
            return new Mulop(lexer.getPosition(), mulop);

        } 
        else if (mulop.equalType("/")) {
            match("/");
            return new Mulop(lexer.getPosition(), mulop);

        } 
        else {
            return null;
        }
    }

    /**
     * Parses a Relop nonterminal: < | <= | > | >= | <> | ==
     * @throws SyntaxException if the current token is not a relational operator
     */
    private Relop parseRelop() throws SyntaxException {
        Token relop = lookahead;
        if (relop.equalType("<") || relop.equalType("<=")
                || relop.equalType(">") || relop.equalType(">=")
                || relop.equalType("<>") || relop.equalType("==")) {
            match(relop.getLexeme());
            return new Relop(lexer.getPosition(), relop);
        } 
        else {
            throw new SyntaxException(lexer.getPosition(), new Token("relop"), lookahead);
        }
    }

    private void match(String s) throws SyntaxException {
        if (lookahead.equalType(s)) {
            lookahead = lexer.next();
        } 
        else {
            throw new SyntaxException(lexer.getPosition(), new Token(s), lookahead);
        }
    }
}