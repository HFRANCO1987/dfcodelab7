package br.com.dfcodelab.lang.parser;

import br.com.dfcodelab.lang.ast.*;
import br.com.dfcodelab.lang.types.PortugolType;

import java.util.ArrayList;
import java.util.List;

public class VisuAlgTranslator extends VisuAlgParserBaseVisitor<Object> {

    @Override
    public Program visitPrograma(VisuAlgParser.ProgramaContext ctx) {
        String name = ctx.STRING().getText().replace("\"", "");
        List<VarDecl> vars = new ArrayList<>();
        List<FunctionDecl> functions = new ArrayList<>();

        if (ctx.varBlock() != null) {
            for (var vd : ctx.varBlock().varDecl()) {
                vars.add(visitVarDecl(vd));
            }
        }

        if (ctx.subPrograms() != null) {
            for (var fd : ctx.subPrograms().functionDecl()) {
                functions.add(visitFunctionDecl(fd));
            }
            for (var pd : ctx.subPrograms().procedureDecl()) {
                functions.add(visitProcedureDecl(pd));
            }
        }

        Block body = visitCommandBlock(ctx.commandBlock());
        return new Program(name, vars, functions, body, ctx.getStart().getLine());
    }

    @Override
    public VarDecl visitVarDecl(VisuAlgParser.VarDeclContext ctx) {
        List<String> names = new ArrayList<>();
        for (var id : ctx.IDENTIFIER()) {
            names.add(id.getText().toLowerCase());
        }

        if (ctx.tipo().vectorType() != null) {
            var vt = ctx.tipo().vectorType();
            PortugolType elemType = parseBaseType(vt.tipoBase());
            List<Integer> dims = new ArrayList<>();
            var exprs = vt.expr();
            int start1 = evalConstInt(exprs.get(0));
            int end1 = evalConstInt(exprs.get(1));
            dims.add(end1 - start1 + 1);
            if (exprs.size() >= 4) {
                int start2 = evalConstInt(exprs.get(2));
                int end2 = evalConstInt(exprs.get(3));
                dims.add(end2 - start2 + 1);
            }
            PortugolType type = dims.size() == 2 ? PortugolType.MATRIZ : PortugolType.VETOR;
            return new VarDecl(names, type, elemType, dims, ctx.getStart().getLine());
        }

        PortugolType type = parseType(ctx.tipo());
        return new VarDecl(names, type, ctx.getStart().getLine());
    }

    @Override
    public FunctionDecl visitFunctionDecl(VisuAlgParser.FunctionDeclContext ctx) {
        String name = ctx.IDENTIFIER().getText().toLowerCase();
        List<FunctionDecl.Parameter> params = new ArrayList<>();
        if (ctx.paramList() != null) {
            params = visitParamList(ctx.paramList());
        }
        PortugolType returnType = parseBaseType(ctx.tipoBase());
        List<VarDecl> localVars = new ArrayList<>();
        if (ctx.varBlock() != null) {
            for (var vd : ctx.varBlock().varDecl()) {
                localVars.add(visitVarDecl(vd));
            }
        }
        Block body = visitCommandBlock(ctx.commandBlock());
        return new FunctionDecl(name, params, returnType, localVars, body, ctx.getStart().getLine());
    }

    @Override
    public FunctionDecl visitProcedureDecl(VisuAlgParser.ProcedureDeclContext ctx) {
        String name = ctx.IDENTIFIER().getText().toLowerCase();
        List<FunctionDecl.Parameter> params = new ArrayList<>();
        if (ctx.paramList() != null) {
            params = visitParamList(ctx.paramList());
        }
        List<VarDecl> localVars = new ArrayList<>();
        if (ctx.varBlock() != null) {
            for (var vd : ctx.varBlock().varDecl()) {
                localVars.add(visitVarDecl(vd));
            }
        }
        Block body = visitCommandBlock(ctx.commandBlock());
        return new FunctionDecl(name, params, null, localVars, body, ctx.getStart().getLine());
    }

    @SuppressWarnings("unchecked")
    public List<FunctionDecl.Parameter> visitParamList(VisuAlgParser.ParamListContext ctx) {
        List<FunctionDecl.Parameter> params = new ArrayList<>();
        for (var pd : ctx.paramDecl()) {
            boolean byRef = pd.VAR() != null;
            PortugolType type = parseType(pd.tipo());
            for (var id : pd.IDENTIFIER()) {
                params.add(new FunctionDecl.Parameter(id.getText().toLowerCase(), type, byRef));
            }
        }
        return params;
    }

    @Override
    public Block visitCommandBlock(VisuAlgParser.CommandBlockContext ctx) {
        List<ASTNode> stmts = new ArrayList<>();
        for (var cmd : ctx.command()) {
            Object node = visit(cmd);
            if (node instanceof ASTNode astNode) {
                stmts.add(astNode);
            }
        }
        return new Block(stmts, ctx.getStart() != null ? ctx.getStart().getLine() : 0);
    }

    @Override
    public Object visitCommand(VisuAlgParser.CommandContext ctx) {
        if (ctx.assignment() != null) return visit(ctx.assignment());
        if (ctx.ifCmd() != null) return visit(ctx.ifCmd());
        if (ctx.forCmd() != null) return visit(ctx.forCmd());
        if (ctx.whileCmd() != null) return visit(ctx.whileCmd());
        if (ctx.repeatCmd() != null) return visit(ctx.repeatCmd());
        if (ctx.switchCmd() != null) return visit(ctx.switchCmd());
        if (ctx.writeCmd() != null) return visit(ctx.writeCmd());
        if (ctx.writelnCmd() != null) return visit(ctx.writelnCmd());
        if (ctx.readCmd() != null) return visit(ctx.readCmd());
        if (ctx.returnCmd() != null) return visit(ctx.returnCmd());
        if (ctx.funcCallCmd() != null) return visit(ctx.funcCallCmd());
        if (ctx.clearCmd() != null) {
            return new WriteStatement(List.of(), false, ctx.getStart().getLine());
        }
        return null;
    }

    @Override
    public Assignment visitAssignment(VisuAlgParser.AssignmentContext ctx) {
        int line = ctx.getStart().getLine();
        Expression value = visitExpr(ctx.expr());

        if (ctx.arrayAccess() != null) {
            String name = ctx.arrayAccess().IDENTIFIER().getText().toLowerCase();
            List<Expression> indices = new ArrayList<>();
            for (var e : ctx.arrayAccess().expr()) {
                indices.add(visitExpr(e));
            }
            return new Assignment(name, indices, value, line);
        }

        String name = ctx.IDENTIFIER().getText().toLowerCase();
        return new Assignment(name, value, line);
    }

    @Override
    public IfStatement visitIfCmd(VisuAlgParser.IfCmdContext ctx) {
        Expression cond = visitExpr(ctx.expr());
        Block thenBlock = visitCommandBlock(ctx.commandBlock(0));
        Block elseBlock = ctx.commandBlock().size() > 1 ? visitCommandBlock(ctx.commandBlock(1)) : null;
        return new IfStatement(cond, thenBlock, elseBlock, ctx.getStart().getLine());
    }

    @Override
    public ForStatement visitForCmd(VisuAlgParser.ForCmdContext ctx) {
        String var = ctx.IDENTIFIER().getText().toLowerCase();
        Expression start = visitExpr(ctx.expr(0));
        Expression end = visitExpr(ctx.expr(1));
        Expression step = ctx.expr().size() > 2 ? visitExpr(ctx.expr(2)) : new Literal(1L, ctx.getStart().getLine());
        Block body = visitCommandBlock(ctx.commandBlock());
        return new ForStatement(var, start, end, step, body, ctx.getStart().getLine());
    }

    @Override
    public WhileStatement visitWhileCmd(VisuAlgParser.WhileCmdContext ctx) {
        Expression cond = visitExpr(ctx.expr());
        Block body = visitCommandBlock(ctx.commandBlock());
        return new WhileStatement(cond, body, ctx.getStart().getLine());
    }

    @Override
    public RepeatStatement visitRepeatCmd(VisuAlgParser.RepeatCmdContext ctx) {
        Block body = visitCommandBlock(ctx.commandBlock());
        Expression cond = visitExpr(ctx.expr());
        return new RepeatStatement(body, cond, ctx.getStart().getLine());
    }

    @Override
    public SwitchStatement visitSwitchCmd(VisuAlgParser.SwitchCmdContext ctx) {
        Expression expr = visitExpr(ctx.expr());
        List<SwitchStatement.Case> cases = new ArrayList<>();
        for (var cb : ctx.caseBlock()) {
            List<Expression> values = new ArrayList<>();
            for (var e : cb.expr()) {
                values.add(visitExpr(e));
            }
            Block body = visitCommandBlock(cb.commandBlock());
            cases.add(new SwitchStatement.Case(values, body, cb.getStart().getLine()));
        }
        Block defaultBlock = null;
        if (ctx.outroCase() != null) {
            defaultBlock = visitCommandBlock(ctx.outroCase().commandBlock());
        }
        return new SwitchStatement(expr, cases, defaultBlock, ctx.getStart().getLine());
    }

    @Override
    public WriteStatement visitWriteCmd(VisuAlgParser.WriteCmdContext ctx) {
        return new WriteStatement(visitWriteArgs(ctx.writeExprList()), false, ctx.getStart().getLine());
    }

    @Override
    public WriteStatement visitWritelnCmd(VisuAlgParser.WritelnCmdContext ctx) {
        return new WriteStatement(visitWriteArgs(ctx.writeExprList()), true, ctx.getStart().getLine());
    }

    private List<WriteArgument> visitWriteArgs(VisuAlgParser.WriteExprListContext ctx) {
        List<WriteArgument> out = new ArrayList<>();
        for (var wa : ctx.writeArg()) {
            out.add(visitWriteArgNode(wa));
        }
        return out;
    }

    private WriteArgument visitWriteArgNode(VisuAlgParser.WriteArgContext ctx) {
        Expression ex = visitExpr(ctx.expr());
        if (ctx.formatSpec() == null) {
            return WriteArgument.plain(ex);
        }
        var ints = ctx.formatSpec().INTEGER();
        int w = Integer.parseInt(ints.get(0).getText());
        Integer dec = ints.size() > 1 ? Integer.parseInt(ints.get(1).getText()) : null;
        return new WriteArgument(ex, w, dec);
    }

    @Override
    public ReadStatement visitReadCmd(VisuAlgParser.ReadCmdContext ctx) {
        List<String> vars = new ArrayList<>();
        for (var id : ctx.IDENTIFIER()) {
            vars.add(id.getText().toLowerCase());
        }
        return new ReadStatement(vars, ctx.getStart().getLine());
    }

    @Override
    public ReturnStatement visitReturnCmd(VisuAlgParser.ReturnCmdContext ctx) {
        Expression value = visitExpr(ctx.expr());
        return new ReturnStatement(value, ctx.getStart().getLine());
    }

    @Override
    public ASTNode visitFuncCallCmd(VisuAlgParser.FuncCallCmdContext ctx) {
        String name = ctx.IDENTIFIER().getText().toLowerCase();
        List<Expression> args = ctx.exprList() != null ? visitExprListHelper(ctx.exprList()) : List.of();
        return new FunctionCall(name, args, ctx.getStart().getLine());
    }

    // Expression visitors

    public Expression visitExpr(VisuAlgParser.ExprContext ctx) {
        return visitOrExpr(ctx.orExpr());
    }

    public Expression visitOrExpr(VisuAlgParser.OrExprContext ctx) {
        Expression left = visitAndExpr(ctx.andExpr(0));
        for (int i = 1; i < ctx.andExpr().size(); i++) {
            Expression right = visitAndExpr(ctx.andExpr(i));
            left = new BinaryExpr(left, "ou", right, ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitAndExpr(VisuAlgParser.AndExprContext ctx) {
        Expression left = visitNotExpr(ctx.notExpr(0));
        for (int i = 1; i < ctx.notExpr().size(); i++) {
            Expression right = visitNotExpr(ctx.notExpr(i));
            left = new BinaryExpr(left, "e", right, ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitNotExpr(VisuAlgParser.NotExprContext ctx) {
        if (ctx.NAO() != null) {
            Expression operand = visitNotExpr(ctx.notExpr());
            return new UnaryExpr("nao", operand, ctx.getStart().getLine());
        }
        return visitCompExpr(ctx.compExpr());
    }

    public Expression visitCompExpr(VisuAlgParser.CompExprContext ctx) {
        Expression left = visitAddExpr(ctx.addExpr(0));
        if (ctx.addExpr().size() > 1) {
            String op = ctx.getChild(1).getText();
            Expression right = visitAddExpr(ctx.addExpr(1));
            return new BinaryExpr(left, op, right, ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitAddExpr(VisuAlgParser.AddExprContext ctx) {
        Expression left = visitMulExpr(ctx.mulExpr(0));
        for (int i = 1; i < ctx.mulExpr().size(); i++) {
            String op = ctx.getChild(2 * i - 1).getText();
            Expression right = visitMulExpr(ctx.mulExpr(i));
            left = new BinaryExpr(left, op, right, ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitMulExpr(VisuAlgParser.MulExprContext ctx) {
        Expression left = visitPowExpr(ctx.powExpr(0));
        for (int i = 1; i < ctx.powExpr().size(); i++) {
            String op = ctx.getChild(2 * i - 1).getText().toLowerCase();
            Expression right = visitPowExpr(ctx.powExpr(i));
            left = new BinaryExpr(left, op, right, ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitPowExpr(VisuAlgParser.PowExprContext ctx) {
        Expression left = visitUnaryExpr(ctx.unaryExpr(0));
        for (int i = 1; i < ctx.unaryExpr().size(); i++) {
            Expression right = visitUnaryExpr(ctx.unaryExpr(i));
            left = new BinaryExpr(left, "^", right, ctx.getStart().getLine());
        }
        return left;
    }

    public Expression visitUnaryExpr(VisuAlgParser.UnaryExprContext ctx) {
        if (ctx.MINUS() != null) {
            return new UnaryExpr("-", visitUnaryExpr(ctx.unaryExpr()), ctx.getStart().getLine());
        }
        if (ctx.PLUS() != null) {
            return visitUnaryExpr(ctx.unaryExpr());
        }
        return visitPrimary(ctx.primary());
    }

    public Expression visitPrimary(VisuAlgParser.PrimaryContext ctx) {
        int line = ctx.getStart().getLine();
        if (ctx.INTEGER() != null) return new Literal(Long.parseLong(ctx.INTEGER().getText()), line);
        if (ctx.REAL_NUMBER() != null) return new Literal(Double.parseDouble(ctx.REAL_NUMBER().getText()), line);
        if (ctx.STRING() != null) {
            String s = ctx.STRING().getText();
            return new Literal(s.substring(1, s.length() - 1), line);
        }
        if (ctx.VERDADEIRO() != null) return new Literal(true, line);
        if (ctx.FALSO() != null) return new Literal(false, line);
        if (ctx.arrayAccess() != null) {
            String name = ctx.arrayAccess().IDENTIFIER().getText().toLowerCase();
            List<Expression> indices = new ArrayList<>();
            for (var e : ctx.arrayAccess().expr()) {
                indices.add(visitExpr(e));
            }
            return new ArrayAccess(name, indices, line);
        }
        if (ctx.funcCall() != null) {
            String name = ctx.funcCall().IDENTIFIER().getText().toLowerCase();
            List<Expression> args = ctx.funcCall().exprList() != null
                    ? visitExprListHelper(ctx.funcCall().exprList()) : List.of();
            return new FunctionCall(name, args, line);
        }
        if (ctx.IDENTIFIER() != null) return new VarRef(ctx.IDENTIFIER().getText().toLowerCase(), line);
        if (ctx.expr() != null) return visitExpr(ctx.expr());
        return new Literal(0L, line);
    }

    // Helpers

    private List<Expression> visitExprListHelper(VisuAlgParser.ExprListContext ctx) {
        List<Expression> exprs = new ArrayList<>();
        for (var e : ctx.expr()) {
            exprs.add(visitExpr(e));
        }
        return exprs;
    }

    private PortugolType parseType(VisuAlgParser.TipoContext ctx) {
        if (ctx.TIPO_INTEIRO() != null) return PortugolType.INTEIRO;
        if (ctx.TIPO_REAL() != null) return PortugolType.REAL;
        if (ctx.TIPO_CARACTERE() != null) return PortugolType.CARACTERE;
        if (ctx.TIPO_LOGICO() != null) return PortugolType.LOGICO;
        if (ctx.vectorType() != null) return PortugolType.VETOR;
        return PortugolType.INTEIRO;
    }

    private PortugolType parseBaseType(VisuAlgParser.TipoBaseContext ctx) {
        if (ctx.TIPO_INTEIRO() != null) return PortugolType.INTEIRO;
        if (ctx.TIPO_REAL() != null) return PortugolType.REAL;
        if (ctx.TIPO_CARACTERE() != null) return PortugolType.CARACTERE;
        if (ctx.TIPO_LOGICO() != null) return PortugolType.LOGICO;
        return PortugolType.INTEIRO;
    }

    private int evalConstInt(VisuAlgParser.ExprContext ctx) {
        try {
            return Integer.parseInt(ctx.getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
