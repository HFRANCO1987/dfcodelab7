package br.com.dfcodelab.lang.interpreter;

import br.com.dfcodelab.lang.types.PortugolValue;

import java.util.List;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.HashMap;
import java.util.Map;

public class BuiltinFunctions {

    private static final Random random = new Random();

    private static final Map<String, BiFunction<List<PortugolValue>, IOHandler, PortugolValue>> functions = new HashMap<>();

    static {
        functions.put("abs", (args, io) -> {
            double v = args.get(0).toNumeric();
            return v == (long) v ? PortugolValue.ofInteiro((long) Math.abs(v)) : PortugolValue.ofReal(Math.abs(v));
        });

        functions.put("raiz", (args, io) ->
                PortugolValue.ofReal(Math.sqrt(args.get(0).toNumeric())));

        functions.put("pot", (args, io) ->
                PortugolValue.ofReal(Math.pow(args.get(0).toNumeric(), args.get(1).toNumeric())));

        functions.put("arred", (args, io) ->
                PortugolValue.ofInteiro(Math.round(args.get(0).toNumeric())));

        functions.put("trunc", (args, io) ->
                PortugolValue.ofInteiro((long) args.get(0).toNumeric()));

        functions.put("compr", (args, io) ->
                PortugolValue.ofInteiro(args.get(0).asCaractere().length()));

        functions.put("copia", (args, io) -> {
            String s = args.get(0).asCaractere();
            int start = (int) args.get(1).asInteiro() - 1;
            int len = (int) args.get(2).asInteiro();
            int end = Math.min(start + len, s.length());
            return PortugolValue.ofCaractere(s.substring(Math.max(0, start), end));
        });

        functions.put("pos", (args, io) -> {
            String sub = args.get(0).asCaractere();
            String str = args.get(1).asCaractere();
            return PortugolValue.ofInteiro(str.indexOf(sub) + 1);
        });

        functions.put("maiusc", (args, io) ->
                PortugolValue.ofCaractere(args.get(0).asCaractere().toUpperCase()));

        functions.put("minusc", (args, io) ->
                PortugolValue.ofCaractere(args.get(0).asCaractere().toLowerCase()));

        functions.put("aleatorio", (args, io) -> {
            if (args.isEmpty()) return PortugolValue.ofReal(random.nextDouble());
            if (args.size() == 1) return PortugolValue.ofInteiro(random.nextLong((long) args.get(0).toNumeric()));
            long min = args.get(0).asInteiro();
            long max = args.get(1).asInteiro();
            return PortugolValue.ofInteiro(min + random.nextLong(max - min + 1));
        });

        functions.put("intparareal", (args, io) ->
                PortugolValue.ofReal((double) args.get(0).asInteiro()));

        functions.put("realparaint", (args, io) ->
                PortugolValue.ofInteiro((long) args.get(0).asReal()));

        functions.put("intparachar", (args, io) ->
                PortugolValue.ofCaractere(String.valueOf((char) args.get(0).asInteiro())));

        functions.put("caracpnum", (args, io) -> {
            try {
                String s = args.get(0).asCaractere().trim();
                if (s.contains(".")) return PortugolValue.ofReal(Double.parseDouble(s));
                return PortugolValue.ofInteiro(Long.parseLong(s));
            } catch (NumberFormatException e) {
                return PortugolValue.ofInteiro(0);
            }
        });

        functions.put("numpcarac", (args, io) ->
                PortugolValue.ofCaractere(args.get(0).toString()));
    }

    public static boolean isBuiltin(String name) {
        return functions.containsKey(name.toLowerCase());
    }

    public static PortugolValue call(String name, List<PortugolValue> args, IOHandler io) {
        var fn = functions.get(name.toLowerCase());
        if (fn == null) throw new RuntimeException("Funcao nao encontrada: " + name);
        return fn.apply(args, io);
    }
}
