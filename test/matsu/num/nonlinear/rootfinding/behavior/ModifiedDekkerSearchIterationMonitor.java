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
 * 修正した Dekker 法のイテレーションでのパラメータ値モニタ.
 * 
 * <p>
 * オリジナルと思われる Dekker アルゴリズムから次を修正している.
 * </p>
 * 
 * <ul>
 * <li>Dekker 法の範囲での修正 ( {@link DekkerSearchIterationMonitor} と同様)</li>
 * <ul>
 * <li>f(b{k}) = f(b{k-1}) となるとき (主に, b{k} = b{k-1}),
 * 線形近似による s の計算は a と b{k} で行う.</li>
 * <li>補正量が少なすぎるときの補正 (delta に係る) において,
 * b{k-1} からマシンイプシロンだけ動かしたところから delta 補正する. <br>
 * (こうしないと, |a - b{k-1}| が小さい場合に delta 補正量が 0 になる.)</li>
 * </ul>
 * 
 * <li>修正法でのオリジナルの部分</li>
 * <ul>
 * <li>s を採用し, f(b{k+1}) と f(b{k}) が同符号の場合 (これは, a{k+1} = a{k} となるような場合),
 * f(m) を評価して, a{k+1} または b{k+1} を m に置き換える.</li>
 * <li>上記は, a</li>
 * </ul>
 * </ul>
 * 
 * @see <a href="https://en.wikipedia.org/wiki/Brent%27s_method">
 *          https://en.wikipedia.org/wiki/Brent's_method
 * @author Matsuura Y.
 */
final class ModifiedDekkerSearchIterationMonitor {

    /*
     * ブラケット法としての値の政府の扱いは,
     * 関数 f(x) に対して f(x) >= 0 と f(x) < 0 で場合分けする.
     * 
     * 大小判定用:
     * isNonDecreasingX, isStrictlyIncreasingX: x の値が昇順かを判定する.
     * isOppositeSigns: f の値が異符号を判定する.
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
    private ModifiedDekkerSearchIterationMonitor(
            DoubleUnaryOperator func, double lower, double upper) {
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

        if (Math.abs(f_lower) <= Math.abs(f_upper)) {
            a_k = upper;
            b_k = lower;
            f_a_k = f_upper;
            f_b_k = f_lower;
        } else {
            a_k = lower;
            b_k = upper;
            f_a_k = f_lower;
            f_b_k = f_upper;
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
        if (!Double.isFinite(s)) {
            s = m;
        }

        // 次点の計算, 更新量が少なすぎる場合は修正を入れる
        double next_a;
        double next_b;
        double f_next_a;
        double f_next_b;
        double delta = 1E-4;

        boolean acceptS = isNonDecreasingX(a_k, b_k)
                ? isStrictlyIncreasingX(m, s) && isNonDecreasingX(s, b_k)
                : isNonDecreasingX(b_k, s) && isStrictlyIncreasingX(s, m);

        if (acceptS) {
            System.out.println("valid s");

            // 更新量が少ない場合は修正を入れる
            if (Math.abs(b_k - s) < delta * Math.abs(b_k - m)) {
                s = Math.nextAfter(b_k, m);
                s = s + delta * (m - s);
                System.out.println(" modify s = " + s);
            }

            double f_s = f(s);
            if (Double.isNaN(f_s)) {
                throw new IllegalArgumentException("NaN f(x)");
            }
            if (isOppositeSigns(f_b_k, f_s)) {
                System.out.println("(b{k+1}, a{k+1}) = (s, a{k})");
                next_b = s;
                f_next_b = f_s;
                next_a = b_k;
                f_next_a = f_b_k;
            } else {
                double f_m = f(m);
                if (Double.isNaN(f_m)) {
                    throw new IllegalArgumentException("NaN f(x)");
                }
                if (isOppositeSigns(f_s, f_m)) {
                    System.out.println("(b{k+1}, a{k+1}) = (s, m)");
                    next_b = s;
                    f_next_b = f_s;
                    next_a = m;
                    f_next_a = f_m;
                } else {
                    System.out.println("(b{k+1}, a{k+1}) = (m, a{k})");
                    next_b = m;
                    f_next_b = f_m;
                    next_a = a_k;
                    f_next_a = f_a_k;
                }
            }
        } else {
            System.out.println("b{k+1} = m (invalid s)");
            next_b = m;
            f_next_b = f(next_b);
            if (Double.isNaN(f_next_b)) {
                throw new IllegalArgumentException("NaN f(x)");
            }

            if (isOppositeSigns(f_a_k, f_next_b)) {
                System.out.println("(b{k+1}, a{k+1}) = (m, a{k})");
                next_a = a_k;
                f_next_a = f_a_k;
            } else {
                System.out.println("(b{k+1}, a{k+1}) = (m, b{k})");
                next_a = b_k;
                f_next_a = f_b_k;
            }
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
        SIMPLE_ROOT(() -> new ModifiedDekkerSearchIterationMonitor(
                x -> (x + 3) * (x - 1) * (x - 1),
                -4.0, 1.0000001)),
        CUBIC_ROOT(() -> new ModifiedDekkerSearchIterationMonitor(
                x -> Math.pow((x - 1), 3),
                0.0, 1.5));

        private Supplier<ModifiedDekkerSearchIterationMonitor> monitorSupplier;

        private Exe(Supplier<ModifiedDekkerSearchIterationMonitor> monitorSupplier) {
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
