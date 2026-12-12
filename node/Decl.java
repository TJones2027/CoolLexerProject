package node;

import eval.Environment;
import eval.EvalException;
import syntax.*;

public class Decl extends Stmt {

    protected Token id;
    protected Expr expr;

    public Decl(int position, Token id, Expr expr) {
        this.position = position;
        this.id = id;
        this.expr = expr;
    }

    public Decl(int position, Token id) {
        this(position, id, null);
    }

    @Override
    public double eval(Environment env) throws EvalException {
        double value = (expr == null) ? 0.0 : expr.eval(env);
        return env.declare(position, id.getLexeme(), value);
    }
}