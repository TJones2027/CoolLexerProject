package eval;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * A referencing environment: a stack of scope maps. The top of the
 * stack is the current scope; the bottom is the program's outermost scope.
 */
public class Environment {

    private Deque<Map<String, Double>> scopes = new ArrayDeque<>();

    public Environment() {
        scopes.push(new HashMap<>());
    }

    // Creates a new scope
    public void enterScope() {
        scopes.push(new HashMap<>());
    }

    // Destroys the current scope
    public void exitScope() {
        scopes.pop();
    }

    /**
     * Declares a variable in the current scope only.
     * @throws EvalException if it is already declared in the current scope
     */
    public double declare(int pos, String var, double val) throws EvalException {
        Map<String, Double> current = scopes.peek();
        if (current.containsKey(var)) {
            throw new EvalException(pos, "variable already declared: " + var);
        }
        current.put(var, val);
        return val;
    }

    /**
     * Assigns to the nearest scope that declares the variable.
     * @throws EvalException if no scope declares it
     */
    public double assign(int pos, String var, double val) throws EvalException {
        for (Map<String, Double> scope : scopes) {   // iterates top to bottom
            if (scope.containsKey(var)) {
                scope.put(var, val);
                return val;
            }
        }
        throw new EvalException(pos, "undeclared variable: " + var);
    }

    /**
     * Looks up the nearest declaration of the variable.
     * @throws EvalException if no scope declares it
     */
    public double get(int pos, String var) throws EvalException {
        for (Map<String, Double> scope : scopes) {
            if (scope.containsKey(var)) {
                return scope.get(var);
            }
        }
        throw new EvalException(pos, "undeclared variable: " + var);
    }
}