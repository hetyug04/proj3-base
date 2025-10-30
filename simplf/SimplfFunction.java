package simplf;
 
import java.util.ArrayList;
import java.util.List;

class SimplfFunction implements SimplfCallable {
    private final Stmt.Function declaration;
    private final List<Token> lambdaParams;
    private final Expr lambdaBody;
    private final boolean isLambda;
    private Environment closure;

    SimplfFunction(Stmt.Function declaration, Environment closure) {
        this.declaration = declaration;
        this.closure = closure;
        this.lambdaParams = null;
        this.lambdaBody = null;
        this.isLambda = false;
    }

    SimplfFunction(List<Token> params, Expr body, Environment closure) {
        this.declaration = null;
        this.lambdaParams = params;
        this.lambdaBody = body;
        this.closure = closure;
        this.isLambda = true;
    }

    public void setClosure(Environment environment) {
        this.closure = environment;
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> args) {
        Environment environment = new Environment(closure);
        
        if (isLambda) {
            for (int i = 0; i < lambdaParams.size(); i++) {
                environment.define(lambdaParams.get(i), 
                                 lambdaParams.get(i).lexeme, 
                                 args.get(i));
            }
            
            Environment previous = interpreter.environment;
            try {
                interpreter.environment = environment;
                return interpreter.evaluate(lambdaBody);
            } finally {
                interpreter.environment = previous;
            }
        } else {
            for (int i = 0; i < declaration.params.size(); i++) {
                environment.define(declaration.params.get(i), 
                                 declaration.params.get(i).lexeme, 
                                 args.get(i));
            }
            
            Object result = null;
            Environment previous = interpreter.environment;
            try {
                interpreter.environment = environment;
                for (Stmt stmt : declaration.body) {
                    result = interpreter.execute(stmt);
                }
            } finally {
                interpreter.environment = previous;
            }
            
            return result;
        }
    }

    @Override
    public String toString() {
        if (isLambda) {
            return "<fn lambda>";
        }
        return "<fn " + declaration.name.lexeme + ">";
    }

}