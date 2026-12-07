package ac2026.day07;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.microsoft.z3.Context;
import com.microsoft.z3.Model;
import com.microsoft.z3.RealExpr;
import com.microsoft.z3.Solver;
import com.microsoft.z3.Status;

import ac2026.Base;

public class Day7b extends Base {
    private static final String SHOVEL = "SHOVEL";
    private static final String X = "X";
    private static final Pattern PRECISE_PATTERN = Pattern.compile("^(\\w+) is at (\\d+),(\\d+)");
    private static final Pattern RELATIVE_PATTERN = Pattern.compile("^(\\w+) is ([\\+\\-]?\\d+),([\\+\\-]?\\d+) from (\\w+)");
    private static final Pattern BETWEEN_PATTERN = Pattern.compile("^(\\w+) is between (\\w+) and (\\w+)");

    @Override
    public void solve() throws IOException {
        List<String> items = readLines("day07/7.txt");

        try (Context ctx = new Context()) {
            Solver s = ctx.mkSolver();
            Map<String, RealExpr[]> points = new HashMap<>();

            for ( String item : items ){
                Matcher matcher = PRECISE_PATTERN.matcher(item);
                if (matcher.find()) {
                    String name = matcher.group(1);
                    int x = Integer.parseInt(matcher.group(2));
                    int y = Integer.parseInt(matcher.group(3));
                    RealExpr[] p = point(ctx, points, name);
                    s.add(ctx.mkEq(p[0], ctx.mkReal(x)));
                    s.add(ctx.mkEq(p[1], ctx.mkReal(y)));
                    continue;
                }
                matcher = RELATIVE_PATTERN.matcher(item);
                if (matcher.find()) {
                    String name = matcher.group(1);
                    int dx = Integer.parseInt(matcher.group(2));
                    int dy = Integer.parseInt(matcher.group(3));
                    String ref = matcher.group(4);
                    RealExpr[] p = point(ctx, points, name);
                    RealExpr[] r = point(ctx, points, ref);
                    s.add(ctx.mkEq(p[0], ctx.mkAdd(r[0], ctx.mkReal(dx))));
                    s.add(ctx.mkEq(p[1], ctx.mkAdd(r[1], ctx.mkReal(dy))));
                    continue;
                }

                matcher = BETWEEN_PATTERN.matcher(item);
                if (matcher.find()) {
                    String name = matcher.group(1);
                    String a = matcher.group(2);
                    String b = matcher.group(3);
                    RealExpr[] p = point(ctx, points, name);
                    RealExpr[] pa = point(ctx, points, a);
                    RealExpr[] pb = point(ctx, points, b);
                    s.add(ctx.mkEq(p[0], ctx.mkDiv(ctx.mkAdd(pa[0], pb[0]), ctx.mkReal(2))));
                    s.add(ctx.mkEq(p[1], ctx.mkDiv(ctx.mkAdd(pa[1], pb[1]), ctx.mkReal(2))));
                }
            }

            if (s.check() != Status.SATISFIABLE) {
                throw new IllegalStateException("No solution found");
            }

            Model m = s.getModel();
            System.out.println("Part 1: " + formatPoint(m, point(ctx, points, "SHOVEL")));
            System.out.println("Part 2: " + formatPoint(m, point(ctx, points, "X")));
        }
    }

    private static RealExpr[] point(Context ctx, Map<String, RealExpr[]> points, String name) {
        return points.computeIfAbsent(name, k -> new RealExpr[] {
            ctx.mkRealConst(k + "_x"),
            ctx.mkRealConst(k + "_y")
        });
    }

    private static String formatPoint(Model m, RealExpr[] p) {
        return m.eval(p[0], true) + "," + m.eval(p[1], true);
    }

    public static void main(String[] args) throws IOException {
        new Day7b().solve();
    }
}
