/*
 * Copyright © 2026 Matsuura Y.
 * 
 * This software is released under the MIT License.
 * http://opensource.org/licenses/mit-license.php
 */

/*
 * 2026.11.29
 */
package matsu.num.nonlinear.rootfinding.behavior;

import java.util.Objects;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Supplier;

/**
 * Dekker 法のイテレーションでのパラメータ値モニタ.
 * 
 * <p>
 * オリジナルと思われる Dekker アルゴリズムから次を修正している.
 * </p>
 * 
 * <ul>
 * <li>f(b{k}) = f(b{k-1}) となるとき (主に, b{k} = b{k-1}),
 * 線形近似による s の計算は a と b{k} で行う.</li>
 * <li>補正量が少なすぎるときの補正 (delta に係る) において,
 * b{k-1} からマシンイプシロンだけ動かしたところから delta 補正する. <br>
 * (こうしないと, |a - b{k-1}| が小さい場合に delta 補正量が 0 になる.)</li>
 * </ul>
 * 
 * @see <a href="https://en.wikipedia.org/wiki/Brent%27s_method">
 *          https://en.wikipedia.org/wiki/Brent's_method
 * @author Matsuura Y.
 */
final class DekkerSearchIterationMonitor {

    /*
     * ブラケット法としての値の政府の扱いは,
     * 関数 f(x) に対して f(x) >= 0 と f(x) < 0 で場合分けする.
     */

    private final DoubleUnaryOperator func;

    private double a_k;
    private double b_k;
    private double b_km1;

    private double f_a_k;
    private double f_b_k;
    private double f_b_km1;

    /**
     * インスタンスを生成する.
     * 
     * @throws IllegalArgumentException ブラケット法としての初期条件が不正の場合
     */
    private DekkerSearchIterationMonitor(DoubleUnaryOperator func, double lower, double upper) {
        this.func = Objects.requireNonNull(func);

        if (!(Double.isFinite(lower) && Double.isFinite(upper))) {
            throw new IllegalArgumentException("require finite edge");
        }
        if (!isStrictlyIncreasingX(lower, upper)) {
            throw new IllegalArgumentException("require lower < upper");
        }

        double f_lower = f(lower);
        double f_upper = f(upper);
        if (Double.isNaN(f_lower) || Double.isNaN(f_upper)) {
            throw new IllegalArgumentException("require not NaN f(x)");
        }
        if (!isOppositeSigns(f_lower, f_upper)) {
            throw new IllegalArgumentException("require opposite signs");
        }

        a_k = upper;
        b_k = lower;

        f_a_k = f_upper;
        f_b_k = f_lower;
        if (!(Math.abs(f_a_k) > Math.abs(f_b_k))) {
            double temp = a_k;
            a_k = b_k;
            b_k = temp;

            double temp2 = f_a_k;
            f_a_k = f_b_k;
            f_b_k = temp2;
        }

        b_km1 = a_k;
        f_b_km1 = f_a_k;
    }

    /**
     * 繰り返しを1段進める.<br>
     * 合わせて, パラメータ値を標準出力する.
     */
    void increment() {

        System.out.println(
                "[a{k} = %s, b{k} = %s, b{k-1} = %s, |a{k} - b{k}| = %s, |f(b{k})| = %s]"
                        .formatted(a_k, b_k, b_km1, Math.abs(a_k - b_k), Math.abs(f_b_k)));

        // 中点と線形近似による次点候補
        double m = a_k + (b_k - a_k) * 0.5;
        // 線形近似の際, f(b{k}) = f(b{k-1}) の場合は片方をaで代替
        double x1 = b_k;
        double f_x1 = f_b_k;
        double x2;
        double f_x2;
        if (f_b_k == f_b_km1) {
            x2 = a_k;
            f_x2 = f_a_k;
        } else {
            x2 = b_km1;
            f_x2 = f_b_km1;
        }
        double s = x1 - (x1 - x2) / (f_x1 - f_x2) * f_x1;

        System.out.println(
                "[s = %s, m = %s]"
                        .formatted(s, m));

        // 次点の計算
        double next_b;
        if (isNonDecreasingX(a_k, b_k)) {
            if (isStrictlyIncreasingX(m, s) && isNonDecreasingX(s, b_k)) {
                next_b = s;
                System.out.println("accept s");
            } else {
                next_b = m;
                System.out.println("accept m");
            }
        } else {
            if (isNonDecreasingX(b_k, s) && isStrictlyIncreasingX(s, m)) {
                next_b = s;
                System.out.println("accept s");
            } else {
                next_b = m;
                System.out.println("accept m");
            }
        }
        // 更新量が少ない場合は修正を入れる
        double delta = 1E-4;
        if (Math.abs(b_k - next_b) < delta * Math.abs(m - b_k)) {
            double new_b_k = Math.nextAfter(b_k, a_k);
            next_b = new_b_k + delta * (m - new_b_k);
            System.out.println("modify b{k+1} = " + next_b);
        }
        double f_next_b = f(next_b);

        // a{k+1} の判定
        double next_a;
        double f_next_a;
        if (isOppositeSigns(f_a_k, f_next_b)) {
            System.out.println("[b{k+1}, a{k}]");
            next_a = a_k;
            f_next_a = f_a_k;
        } else {
            System.out.println("[b{k}, b{k+1}]");
            next_a = b_k;
            f_next_a = f_b_k;
        }
        assert isOppositeSigns(f_next_a, f_next_b);

        if (!(Math.abs(f_next_a) >= Math.abs(f_next_b))) {
            double temp = next_a;
            next_a = next_b;
            next_b = temp;

            double temp2 = f_next_a;
            f_next_a = f_next_b;
            f_next_b = temp2;

            System.out.println("exchange a{k+1}, b{k+1}");
        } else {
            System.out.println("maintain a{k+1}");
        }
        assert Math.abs(f_next_a) >= Math.abs(f_next_b);

        b_km1 = b_k;
        b_k = next_b;
        a_k = next_a;
        f_b_km1 = f_b_k;
        f_b_k = f_next_b;
        f_a_k = f_next_a;

        System.out.println();
    }

    void printState() {
        System.out.println(
                "[a{k} = %s, b{k} = %s, b{k-1} = %s]"
                        .formatted(a_k, b_k, b_km1));
    }

    /** f(x) */
    private double f(double x) {
        return func.applyAsDouble(x);
    }

    /**
     * f1 と f2 が異符号であるかを判定する. <br>
     * アサーション not NaN.
     */
    private static boolean isOppositeSigns(double f1, double f2) {
        assert !Double.isNaN(f1) : "f = " + f1;
        assert !Double.isNaN(f2) : "f = " + f2;
        return (f1 < 0 && f2 >= 0)
                || (f1 >= 0 && f2 < 0);
    }

    /**
     * x1, x2 が広義昇順であるかを判定する. <br>
     * アサーション finite.
     */
    private static boolean isNonDecreasingX(double x1, double x2) {
        assert Double.isFinite(x1) : "x1 = " + x1;
        assert Double.isFinite(x2) : "x2 = " + x2;
        return x1 <= x2;
    }

    /**
     * x1, x2 が狭義昇順であるかを判定する. <br>
     * アサーション finite.
     */
    private static boolean isStrictlyIncreasingX(double x1, double x2) {
        assert Double.isFinite(x1) : "x1 = " + x1;
        assert Double.isFinite(x2) : "x2 = " + x2;
        return x1 < x2;
    }

    private static String parameterStr(double a, double b_k, double b_km1, double s, double m) {
        return "[a = %s, b{k} = %s, b{k-1} = %s, s = %s, m = %s]"
                .formatted(a, b_k, b_km1, s, m);
    }

    public static void main(String[] args) {
        Exe.SIMPLE_ROOT.exe();
    }

    private static enum Exe {
        SIMPLE_ROOT(() -> new DekkerSearchIterationMonitor(
                x -> (x + 3) * (x - 1) * (x - 1),
                -4.0, 1.0000001)),
        CUBIC_ROOT(() -> new DekkerSearchIterationMonitor(
                x -> Math.pow((x - 1), 3),
                0.0, 1.5));

        private Supplier<DekkerSearchIterationMonitor> monitorSupplier;

        private Exe(Supplier<DekkerSearchIterationMonitor> monitorSupplier) {
            this.monitorSupplier = monitorSupplier;
        }

        void exe() {
            var monitor = monitorSupplier.get();

            int iteration = 20;
            for (int c = 0; c < iteration; c++) {
                monitor.increment();
            }
            monitor.printState();
        }
    }
}
