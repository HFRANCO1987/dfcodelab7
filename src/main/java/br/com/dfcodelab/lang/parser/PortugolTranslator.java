package br.com.dfcodelab.lang.parser;

import br.com.dfcodelab.lang.ast.*;
import br.com.dfcodelab.lang.types.PortugolType;

import java.util.ArrayList;
import java.util.List;

public class PortugolTranslator extends PortugolParserBaseVisitor<Object> {

    @Override
    public Program visitPrograma(PortugolParser.ProgramaContext ctx) {
        List<VarDecl> vars = new ArrayList<>();
        List<FunctionDecl> functions = new ArrayList<>();

        for (var gv : ctx.globalVarDecl()) {
            vars.add(visitGlobalVarDecl(gv));
        }
        for (var fd : ctx.funcDecl()) {
            functions.add(visitFuncDecl(fd));
        }

        FunctionDecl main = functions.stream()
                .filter(f -> f.name().equals("inicio"))
                .findFirst().orElse(null);

        Block body = main != null ? main.body() : new Block(List.of(), 1);
        if (main != null) {
            functions = new ArrayList<>(functions);
            functions.remove(main);
        }

        return new Program("programa", vars, functions, body, ctx.getStart().getLine());
    }

    @Override
    public VarDecl visitGlobalVarDecl(PortugolParser.GlobalVarDeclContext ctx) {
        PortugolType type = parseType(ctx.tipo());
        List<String> names = new ArrayList<>();
        for (var id : ctx.IDENTIFIER()) {
            names.add(id.getText().toLowerCase());
        }

        if (!ctx.LBRACKET().isEmpty()) {
            List<Integer> dims = new ArrayList<>();
            var exprs = ctx.expr();
            for (var e : exprs) {
                dims.add(evalConstInt(e));
            }
            PortugolType arrType = dims.size() >= 2 ? PortugolType.MATRIZ : PortugolType.VETOR;
            return new VarDecl(names, arrType, type, dims, ctx.getStart().getLine());
        }

        return new VarDecl(names, type, ctx.getStart().getLine());
    }

    @Override
    public FunctionDecl visitFuncDecl(PortugolParser.FuncDeclContext ctx) {
        String name = ctx.IDENTIFIER().getText().toLowerCase();
        PortugolType returnType = null;
        if (ctx.returnType().tipo() != null) {
            returnType = parseType(ctx.returnType().tipo());
        }
        List<FunctionDecl.Parameter> params = new ArrayList<>();
        if (ctx.paramList() != null) {
            for (var pd : ctx.paramList().paramDecl()) {
                PortugolType pType = parseType(pd.tipo());
                boolean byRef = pd.AMP() != null;
                params.add(new FunctionDecl.Parameter(pd.IDENTIFIER().getText().toLowerCase(), pType, byRef));
            }
        }

        List<VarDecl> localVars = new ArrayList<>();
        List<ASTNode> stmts = new ArrayList<>();
        processStmtBlock(ctx.stmtBlock(), localVars, stmts);

        Block body = new Block(stmts, ctx.getStart().getLine());
        return new FunctionDecl(name, params, returnType, localVars, body, ctx.getStart().getLine());
    }

    private void processStmtBlock(PortugolParser.StmtBlockContext ctx, List<VarDecl> vars, List<ASTNode> stmts) {
        if (ctx == null) return;
        for (var child : ctx.children) {
            if (child instanceof PortugolParser.VarDeclContext vdc) {
                vars.add(visitVarDeclLocal(vdc));
            } else if (child instanceof PortugolParser.StatementContext sc) {
                Object node = visit(sc);
                if (node instanceof ASTNode astNode) {
                    stmts.add(astNode);
                }
            }
        }
    }

    public VarDecl visitVarDeclLocal(PortugolParser.VarDeclContext ctx) {
        PortugolType type = parseType(ctx.tipo());
        List<String> names = new ArrayList<>();
        for (var id : ctx.IDENTIFIER()) {
            names.add(id.getText().toLowerCase());
        }

        if (!ctx.LBRACKET().isEmpty()) {
            List<Integer> dims = new ArrayList<>();
            for (var e : ctx.expr()) {
                dims.add(evalConstInt(e));
            }
            PortugolType arrType = dims.size() >= 2 ? PortugolType.MATRIZ : PortugolType.VETOR;
            return new VarDecl(names, arrType, type, dims, ctx.getStart().getLine());
        }

        return new VarDecl(names, type, ctx.getStart().getLine());
    }

    @Override
    public Object visitStatement(PortugolParser.StatementContext ctx) {
        if (ctx.assignStmt() != null) return visit(ctx.assignStmt());
        if (ctx.ifStmt() != null) return visit(ctx.ifStmt());
        if (ctx.forStmt() != null) return visit(ctx.forStmt());
        if (ctx.whileStmt() != null) return visit(ctx.whileStmt());
        if (ctx.doWhileStmt() != null) return visit(ctx.doWhileStmt());
        if (ctx.switchStmt() != null) return visit(ctx.switchStmt());
        if (ctx.writeStmt() != null) return visit(ctx.writeStmt());
        if (ctx.readStmt() != null) return visit(ctx.readStmt());
        if (ctx.returnStmt() != null) return visit(ctx.returnStmt());
        if (ctx.funcCallStmt() != null) return visit(ctx.funcCallStmt());
        if (ctx.clearStmt() != null) {
            return new WriteStatement(List.of(), false, ctx.getStart().getLine());
        }
        return null;
    }

    @Override
    public Assignment visitAssignStmt(PortugolParser.AssignStmtContext ctx) {
        int line = ctx.getStart().getLine();
        var target = ctx.target();
        String varName = target.IDENTIFIER().getText().toLowerCase();
        List<Expression> indices = new ArrayList<>();

        if (!target.LBRACKET().isEmpty()) {
            for (var e : target.expr()) {
                indices.add(visitExprNode(e));
            }
        }

        if (ctx.ASSIGN() != null) {
            Expression value = visitExprNode(ctx.expr());
            return new Assignment(varName, indices, value, line);
        }
        if (ctx.PLUS_ASSIGN() != null) {
            Expression current = indices.isEmpty() ? new VarRef(varName, line) : new ArrayAccess(varName, indices, line);
            Expression value = new BinaryExpr(current, "+", visitExprNode(ctx.expr()), line);
            return new Assignment(varName, indices, value, line);
        }
        if (ctx.MINUS_ASSIGN() != null) {
            Expression current = indices.isEmpty() ? new VarRef(varName, line) : new ArrayAccess(varName, indices, line);
            Expression value = new BinaryExpr(current, "-", visitExprNode(ctx.expr()), line);
            return new Assignment(varName, indices, value, line);
        }
        if (ctx.STAR_ASSIGN() != null) {
            Expression current = indices.isEmpty() ? new VarRef(varName, line) : new ArrayAccess(varName, indices, line);
            Expression value = new BinaryExpr(current, "*", visitExprNode(ctx.expr()), line);
            return new Assignment(varName, indices, value, line);
        }
        if (ctx.SLASH_ASSIGN() != null) {
            Expression current = indices.isEmpty() ? new VarRef(varName, line) : new ArrayAccess(varName, indices, line);
            Expression value = new BinaryExpr(current, "/", visitExprNode(ctx.expr()), line);
            return new Assignment(varName, indices, value, line);
        }
        if (ctx.INCREMENT() != null) {
            Expression current = indices.isEmpty() ? new VarRef(varName, line) : new ArrayAccess(varName, indices, line);
            Expression value = new BinaryExpr(current, "+", new Literal(1L, line), line);
            return new Assignment(varName, indices, value, line);
        }
        if (ctx.DECREMENT() != null) {
            Expression current = indices.isEmpty() ? new VarRef(varName, line) : new ArrayAccess(varName, indices, line);
            Expression value = new BinaryExpr(current, "-", new Literal(1L, line), line);
            return new Assignment(varName, indices, value, line);
        }

        return new Assignment(varName, new Literal(0L, line), line);
    }

    @Override
    public IfStatement visitIfStmt(PortugolParser.IfStmtContext ctx) {
        Expression cond = visitExprNode(ctx.expr());
        List<VarDecl> v1 = new ArrayList<>(), v2 = new ArrayList<>();
        List<ASTNode> s1 = new ArrayList<>(), s2 = new ArrayList<>();
        processStmtBlock(ctx.stmtBlock(0), v1, s1);
        Block thenBlock = new Block(s1, ctx.getStart().getLine());
        Block elseBlock = null;
        if (ctx.stmtBlock().size() > 1) {
            processStmtBlock(ctx.stmtBlock(1), v2, s2);
            elseBlock = new Block(s2, ctx.SENAO().getSymbol().getLine());
        }
        return new IfStatement(cond, thenBlock, elseBlock, ctx.getStart().getLine());
    }

    @Override
    public ForStatement visitForStmt(PortugolParser.ForStmtContext ctx) {
        String var = ctx.forInit().IDENTIFIER() != null ? ctx.forInit().IDENTIFIER().getText().toLowerCase() : "i";
        Expression start = ctx.forInit().expr() != null ? visitExprNode(ctx.forInit().expr()) : new Literal(0L, ctx.getStart().getLine());
        Expression end = visitExprNode(ctx.expr());
        Expression step = new Literal(1L, ctx.getStart().getLine());

        List<VarDecl> v = new ArrayList<>();
        List<ASTNode> s = new ArrayList<>();
        processStmtBlock(ctx.stmtBlock(), v, s);
        Block body = new Block(s, ctx.getStart().getLine());

        return new ForStatement(var, start, end, step, body, ctx.getStart().getLine());
    }

    @Override
    public WhileStatement visitWhileStmt(PortugolParser.WhileStmtContext ctx) {
        Expression cond = visitExprNode(ctx.expr());
        List<VarDecl> v = new ArrayList<>();
        List<ASTNode> s = new ArrayList<>();
        processStmtBlock(ctx.stmtBlock(), v, s);
        return new WhileStatement(cond, new Block(s, ctx.getStart().getLine()), ctx.getStart().getLine());
    }

    @Override
    public RepeatStatement visitDoWhileStmt(PortugolParser.DoWhileStmtContext ctx) {
        List<VarDecl> v = new ArrayList<>();
        List<ASTNode> s = new ArrayList<>();
        processStmtBlock(ctx.stmtBlock(), v, s);
        Expression cond = visitExprNode(ctx.expr());
        return new RepeatStatement(new Block(s, ctx.getStart().getLine()), cond, ctx.getStart().getLine());
    }

    @Override
    public SwitchStatement visitSwitchStmt(PortugolParser.SwitchStmtContext ctx) {
        Expression expr = visitExprNode(ctx.expr());
        List<SwitchStatement.Case> cases = new ArrayList<>();
        for (var cb : ctx.caseBlock()) {
            List<Expression> values = List.of(visitExprNode(cb.expr()));
            List<VarDecl> v = new ArrayList<>();
            List<ASTNode> s = new ArrayList<>();
            processStmtBlock(cb.stmtBlock(), v, s);
            cases.add(new SwitchStatement.Case(values, new Block(s, cb.getStart().getLine()), cb.getStart().getLine()));
        }
        Block defaultBlock = null;
        if (ctx.defaultBlock() != null) {
            List<VarDecl> v = new ArrayList<>();
            List<ASTNode> s = new ArrayList<>();
            processStmtBlock(ctx.defaultBlock().stmtBlock(), v, s);
            defaultBlock = new Block(s, ctx.defaultBlock().getStart().getLine());
        }
        return new SwitchStatement(expr, cases, defaultBlock, ctx.getStart().getLine());
    }

    @Override
    public WriteStatement visitWriteStmt(PortugolParser.WriteStmtContext ctx) {
        List<WriteArgument> args = wrapWriteArgs(visitExprListHelper(ctx.exprList()));
        return new WriteStatement(args, false, ctx.getStart().getLine());
    }

    @Override
    public ReadStatement visitReadStmt(PortugolParser.ReadStmtContext ctx) {
        List<String> vars = new ArrayList<>();
        for (var id : ctx.IDENTIFIER()) {
            vars.add(id.getText().toLowerCase());
        }
        return new ReadStatement(vars, ctx.getStart().getLine());
    }

    @Override
    public ReturnStatement visitReturnStmt(PortugolParser.ReturnStmtContext ctx) {
        Expression value = ctx.expr() != null ? visitExprNode(ctx.expr()) : null;
        return new ReturnStatement(value, ctx.getStart().getLine());
    }

    @Override
    public ASTNode visitFuncCallStmt(PortugolParser.FuncCallStmtContext ctx) {
        String name = ctx.IDENTIFIER().getText().toLowerCase();
        List<Expression> args = ctx.exprList() != null ? visitExprListHelper(ctx.exprList()) : List.of();
        if (name.equals("escreval")) {
            return new WriteStatement(wrapWriteArgs(args), true, ctx.getStart().getLine());
        }
        return new FunctionCall(name, args, ctx.getStart().getLine());
    }

    // Expression visitors

    public Expression visitExprNode(PortugolParser.ExprContext ctx) {
        return visitOrExprNode(ctx.orExpr());
    }

    public Expression visitOrExprNode(PortugolParser.OrExprContext ctx) {
        Expression left = visitAndExprNode(ctx.andExpr(0));
        for (int i = 1; i < ctx.andExpr().size(); i++) {
            left = new BinaryExpr(left, "ou", visitAndExprNode(ctx.andExpr(i)), ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitAndExprNode(PortugolParser.AndExprContext ctx) {
        Expression left = visitNotExprNode(ctx.notExpr(0));
        for (int i = 1; i < ctx.notExpr().size(); i++) {
            left = new BinaryExpr(left, "e", visitNotExprNode(ctx.notExpr(i)), ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitNotExprNode(PortugolParser.NotExprContext ctx) {
        if (ctx.NOT() != null || ctx.NAO() != null) {
            return new UnaryExpr("nao", visitNotExprNode(ctx.notExpr()), ctx.getStart().getLine());
        }
        return visitCompExprNode(ctx.compExpr());
    }

    public Expression visitCompExprNode(PortugolParser.CompExprContext ctx) {
        Expression left = visitAddExprNode(ctx.addExpr(0));
        if (ctx.addExpr().size() > 1) {
            String op = ctx.getChild(1).getText();
            if (op.equals("==")) op = "=";
            Expression right = visitAddExprNode(ctx.addExpr(1));
            return new BinaryExpr(left, op, right, ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitAddExprNode(PortugolParser.AddExprContext ctx) {
        Expression left = visitMulExprNode(ctx.mulExpr(0));
        for (int i = 1; i < ctx.mulExpr().size(); i++) {
            String op = ctx.getChild(2 * i - 1).getText();
            left = new BinaryExpr(left, op, visitMulExprNode(ctx.mulExpr(i)), ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitMulExprNode(PortugolParser.MulExprContext ctx) {
        Expression left = visitPowExprNode(ctx.powExpr(0));
        for (int i = 1; i < ctx.powExpr().size(); i++) {
            String op = ctx.getChild(2 * i - 1).getText();
            left = new BinaryExpr(left, op, visitPowExprNode(ctx.powExpr(i)), ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitPowExprNode(PortugolParser.PowExprContext ctx) {
        Expression left = visitUnaryExprNode(ctx.unaryExpr(0));
        for (int i = 1; i < ctx.unaryExpr().size(); i++) {
            left = new BinaryExpr(left, "^", visitUnaryExprNode(ctx.unaryExpr(i)), ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitUnaryExprNode(PortugolParser.UnaryExprContext ctx) {
        if (ctx.MINUS() != null) return new UnaryExpr("-", visitUnaryExprNode(ctx.unaryExpr()), ctx.getStart().getLine());
        if (ctx.PLUS() != null) return visitUnaryExprNode(ctx.unaryExpr());
        return visitPostfixExprNode(ctx.postfixExpr());
    }

    public Expression visitPostfixExprNode(PortugolParser.PostfixExprContext ctx) {
        return visitPrimaryNode(ctx.primary());
    }

    public Expression visitPrimaryNode(PortugolParser.PrimaryContext ctx) {
        int line = ctx.getStart().getLine();
        if (ctx.INTEGER() != null) return new Literal(Long.parseLong(ctx.INTEGER().getText()), line);
        if (ctx.REAL_NUMBER() != null) return new Literal(Double.parseDouble(ctx.REAL_NUMBER().getText()), line);
        if (ctx.STRING() != null) {
            String s = ctx.STRING().getText();
            return new Literal(s.substring(1, s.length() - 1), line);
        }
        if (ctx.CHAR_LITERAL() != null) {
            String s = ctx.CHAR_LITERAL().getText();
            return new Literal(s.substring(1, s.length() - 1), line);
        }
        if (ctx.VERDADEIRO() != null) return new Literal(true, line);
        if (ctx.FALSO() != null) return new Literal(false, line);

        if (ctx.IDENTIFIER() != null && !ctx.LBRACKET().isEmpty()) {
            String name = ctx.IDENTIFIER().getText().toLowerCase();
            List<Expression> indices = new ArrayList<>();
            for (var e : ctx.expr()) {
                indices.add(visitExprNode(e));
            }
            return new ArrayAccess(name, indices, line);
        }

        if (ctx.IDENTIFIER() != null && ctx.LPAREN() != null) {
            String name = ctx.IDENTIFIER().getText().toLowerCase();
            List<Expression> args = ctx.exprList() != null ? visitExprListHelper(ctx.exprList()) : List.of();
            return new FunctionCall(name, args, line);
        }

        if (ctx.IDENTIFIER() != null) {
            return new VarRef(ctx.IDENTIFIER().getText().toLowerCase(), line);
        }

        if (ctx.expr() != null && !ctx.expr().isEmpty()) {
            return visitExprNode(ctx.expr(0));
        }

        return new Literal(0L, line);
    }

    // Helpers

    private List<Expression> visitExprListHelper(PortugolParser.ExprListContext ctx) {
        List<Expression> exprs = new ArrayList<>();
        for (var e : ctx.expr()) {
            exprs.add(visitExprNode(e));
        }
        return exprs;
    }

    private static List<WriteArgument> wrapWriteArgs(List<Expression> exprs) {
        List<WriteArgument> out = new ArrayList<>(exprs.size());
        for (Expression e : exprs) {
            out.add(WriteArgument.plain(e));
        }
        return out;
    }

    private PortugolType parseType(PortugolParser.TipoContext ctx) {
        if (ctx.TIPO_INTEIRO() != null) return PortugolType.INTEIRO;
        if (ctx.TIPO_REAL() != null) return PortugolType.REAL;
        if (ctx.TIPO_CADEIA() != null) return PortugolType.CARACTERE;
        if (ctx.TIPO_LOGICO() != null) return PortugolType.LOGICO;
        if (ctx.TIPO_CARACTER() != null) return PortugolType.CARACTERE;
        return PortugolType.INTEIRO;
    }

    private int evalConstInt(PortugolParser.ExprContext ctx) {
        try {
            return Integer.parseInt(ctx.getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
