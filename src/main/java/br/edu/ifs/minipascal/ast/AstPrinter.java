package br.edu.ifs.minipascal.ast;

import br.edu.ifs.minipascal.ast.Ast.*;

/** Representação legível da AST para demonstração no terminal. */
public final class AstPrinter {
    private AstPrinter() { }

    public static String print(Program program) {
        var output = new StringBuilder();
        append(program, output, 0);
        return output.toString();
    }

    private static void append(Node node, StringBuilder output, int depth) {
        String label = switch (node) {
            case Program n -> "Programa " + n.name();
            case Block n -> "Bloco";
            case Declaration n -> "Declaracao " + n.type();
            case Name n -> "Nome " + n.text();
            case Assignment n -> "Atribuicao";
            case Read n -> "Leia";
            case Write n -> "Escreva";
            case Conditional n -> "Se";
            case While n -> "Enquanto";
            case Binary n -> "Binaria " + n.operator();
            case Unary n -> "Unaria " + n.operator();
            case Literal n -> "Literal " + n.type() + " \"" + escape(n.value()) + "\"";
            case Variable n -> "Variavel " + n.name().text();
            default -> throw new IllegalArgumentException("Nó desconhecido: " + node.getClass());
        };
        output.append("  ".repeat(depth)).append(label).append(" [")
                .append(node.position().line()).append(':').append(node.position().column()).append("]\n");
        switch (node) {
            case Program n -> append(n.block(), output, depth + 1);
            case Block n -> {
                n.declarations().forEach(child -> append(child, output, depth + 1));
                n.statements().forEach(child -> append(child, output, depth + 1));
            }
            case Declaration n -> n.names().forEach(child -> append(child, output, depth + 1));
            case Assignment n -> { append(n.target(), output, depth + 1); append(n.value(), output, depth + 1); }
            case Read n -> append(n.target(), output, depth + 1);
            case Write n -> append(n.value(), output, depth + 1);
            case Conditional n -> {
                append(n.condition(), output, depth + 1);
                append(n.thenBranch(), output, depth + 1);
                if (n.elseBranch() != null) {
                    output.append("  ".repeat(depth + 1)).append("Senao\n");
                    append(n.elseBranch(), output, depth + 2);
                }
            }
            case While n -> { append(n.condition(), output, depth + 1); append(n.body(), output, depth + 1); }
            case Binary n -> { append(n.left(), output, depth + 1); append(n.right(), output, depth + 1); }
            case Unary n -> append(n.operand(), output, depth + 1);
            default -> { }
        }
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}
