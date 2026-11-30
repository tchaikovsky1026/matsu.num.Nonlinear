/*
 * Copyright © 2026 Matsuura Y.
 * 
 * This software is released under the MIT License.
 * http://opensource.org/licenses/mit-license.php
 */

/*
 * 2026.11.30
 */
package matsu.num.nonlinear.rootfinding;

import static java.lang.Double.*;
import static java.lang.Double.max;
import static java.lang.Math.*;

import java.util.function.DoubleUnaryOperator;

/**
 * Dekker 法をベースとする {@link BracketingRootFinder}.
 * 
 * <p>
 * このクラスのインスタンスは, {@link #instance()} メソッドにより得られる. .
 * </p>
 * 
 * @author Matsuura Y.
 */
public final class DekkerBasedRootFinder implements BracketingRootFinder {

    /** このクラスの唯一のシングルトンインスタンス. */
    private static final DekkerBasedRootFinder INSTANCE = new DekkerBasedRootFinder();

    /**
     * このクラスのインスタンスを返す.
     * 
     * @return インスタンス
     */
    public static DekkerBasedRootFinder instance() {
        return INSTANCE;
    }

    /** 非公開のコンストラクタ. */
    private DekkerBasedRootFinder() {
        super();
    }

    /**
     * @throws IllegalArgumentException {@inheritDoc}
     * @throws NullPointerException {@inheritDoc}
     */
    @Override
    public double solve(DoubleUnaryOperator function,
            double lower, double upper, double targetIntervalWidth) {

        // バリデーション済みと区別するため, 実行メソッドを分離した
        var initial = new BracketingRootFinderInitialization(function, lower, upper, targetIntervalWidth);
        return solveInner(initial);
    }

    /**
     * {@link #solve(DoubleUnaryOperator, double, double, double)}
     * の内部から呼ばれる. <br>
     * このメソッド内部からは例外をスローしない.
     */
    private double solveInner(BracketingRootFinderInitialization initial) {
        // targetWidth は丸めの影響が無い値に修正する
        double modifiedTargetWidth = max(
                initial.targetIntervalWidth,
                1E-15 * max(abs(initial.lower), abs(initial.upper)));

        double a_k = initial.lower;
        double b_k = initial.upper;
        double f_a_k = initial.valueAtLower;
        double f_b_k = initial.valueAtUpper;
        if (abs(f_a_k) < abs(f_b_k)) {
            double temp1 = a_k;
            a_k = b_k;
            b_k = temp1;

            double temp2 = f_a_k;
            f_a_k = f_b_k;
            f_b_k = temp2;
        }
        if (f_a_k == 0d) {
            return a_k;
        }
        if (f_b_k == 0d) {
            return b_k;
        }

        double b_km1 = a_k;
        double f_b_km1 = f_a_k;

        int count = 0;
        while (abs(a_k - b_k) > modifiedTargetWidth) {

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
            if (!isFinite(s)) {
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

                // 更新量が少ない場合は修正を入れる
                if (abs(b_k - s) < delta * abs(b_k - m)) {
                    s = Math.nextAfter(b_k, m);
                    s = s + delta * (m - s);
                }

                double f_s = initial.function.applyAsDouble(s);
                if (isNaN(f_s)) {
                    return Double.NaN;
                }
                if (isOppositeSigns(f_b_k, f_s)) {
                    next_b = s;
                    f_next_b = f_s;
                    next_a = b_k;
                    f_next_a = f_b_k;
                } else {
                    double f_m = initial.function.applyAsDouble(m);
                    if (isNaN(f_m)) {
                        return Double.NaN;
                    }
                    if (isOppositeSigns(f_s, f_m)) {
                        next_b = s;
                        f_next_b = f_s;
                        next_a = m;
                        f_next_a = f_m;
                    } else {
                        next_b = m;
                        f_next_b = f_m;
                        next_a = a_k;
                        f_next_a = f_a_k;
                    }
                }
            } else {
                next_b = m;
                f_next_b = initial.function.applyAsDouble(next_b);
                if (isNaN(f_next_b)) {
                    return Double.NaN;
                }

                if (isOppositeSigns(f_a_k, f_next_b)) {
                    next_a = a_k;
                    f_next_a = f_a_k;
                } else {
                    next_a = b_k;
                    f_next_a = f_b_k;
                }
            }
            assert isOppositeSigns(f_next_a, f_next_b);

            if (!(abs(f_next_a) >= abs(f_next_b))) {
                double temp = next_a;
                next_a = next_b;
                next_b = temp;

                double temp2 = f_next_a;
                f_next_a = f_next_b;
                f_next_b = temp2;
            }
            assert abs(f_next_a) >= abs(f_next_b);

            b_km1 = b_k;
            b_k = next_b;
            a_k = next_a;
            f_b_km1 = f_b_k;
            f_b_k = f_next_b;
            f_a_k = f_next_a;

            // 無限ループの検出用
            if (count > 10000) {
                throw new AssertionError("(Bug) loop did not stop");
            }
            count++;
        }

        return b_k;
    }

    /**
     * f1 と f2 が異符号であるかを判定する. <br>
     * アサーション not NaN.
     */
    private static boolean isOppositeSigns(double f1, double f2) {
        assert !isNaN(f1) : "f = " + f1;
        assert !isNaN(f2) : "f = " + f2;
        return (f1 < 0 && f2 >= 0)
                || (f1 >= 0 && f2 < 0);
    }

    /**
     * x1, x2 が広義昇順であるかを判定する. <br>
     * アサーション finite.
     */
    private static boolean isNonDecreasingX(double x1, double x2) {
        assert isFinite(x1) : "x1 = " + x1;
        assert isFinite(x2) : "x2 = " + x2;
        return x1 <= x2;
    }

    /**
     * x1, x2 が狭義昇順であるかを判定する. <br>
     * アサーション finite.
     */
    private static boolean isStrictlyIncreasingX(double x1, double x2) {
        assert isFinite(x1) : "x1 = " + x1;
        assert isFinite(x2) : "x2 = " + x2;
        return x1 < x2;
    }
}
