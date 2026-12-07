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

import java.util.function.DoubleUnaryOperator;

/**
 * {@link BracketingRootFinder#solve(DoubleUnaryOperator, double, double, double)}
 * の引数チェック等の開始に関するヘルパ.
 * 
 * @author Matsuura Y.
 */
final class BracketingRootFinderInitialization {

    /** 1変数関数. */
    final DoubleUnaryOperator function;

    /** 探索区間の下限. */
    final double lower;
    /** 探索区間の上限. */
    final double upper;
    /** lower での値. */
    final double valueAtLower;
    /** upper での値. */
    final double valueAtUpper;
    /** 目標となる解の区間幅. */
    final double targetIntervalWidth;

    /**
     * {@link BracketingRootFinder#solve}
     * の開始に係る評価を行い, インスタンスを生成する.
     * 
     * <p>
     * {@link BracketingRootFinder#solve}
     * と同じ引数を持ち, バリデーションを実施する. <br>
     * すなわち, このメソッドが通れば引数は正当なものであると認められる. <br>
     * その条件は, 次である.
     * </p>
     * 
     * <ul>
     * <li>lower, upper が共に有限で, {@literal lower <= upper}</li>
     * <li>f(lower) と f(upper) のどちらかが 0, またはそれらが異符号
     * (inf は許容, NaN は非許容)</li>
     * <li>targetIntervalWidth が0以上の有限値</li>
     * </ul>
     * 
     * @param function 1変数関数, 端点での関数値の制約を満たさなければならない
     * @param lower 探索区間の下限, 有限でなければならない
     * @param upper 探索区間の上限, 有限であり, {@code lower} 以上でなければならない
     * @param targetIntervalWidth 目標となる解の区間幅, 0以上の有限値でなければならない
     * @throws IllegalArgumentException
     *             {@code lower}, {@code upper},
     *             {@code targetIntervalWidth} が不正な場合,
     *             探索区間の端での関数値が不正な場合
     * @throws NullPointerException 引数に null を含む場合
     */
    BracketingRootFinderInitialization(
            DoubleUnaryOperator function,
            double lower, double upper, double targetIntervalWidth) {

        this.function = function;
        this.lower = lower;
        this.upper = upper;
        this.targetIntervalWidth = targetIntervalWidth;

        this.valueAtLower = function.applyAsDouble(lower);
        this.valueAtUpper = function.applyAsDouble(upper);

        validate();
    }

    /**
     * 値のバリデート.
     * コンストラクタの最後で呼ばれる.
     */
    private void validate() {
        validateSettingsHelper(lower, upper, targetIntervalWidth);

        if (Double.isNaN(valueAtLower) || Double.isNaN(valueAtUpper)) {
            throw new IllegalArgumentException(
                    "Invalid edge values: (valueAtlower, valueAtUpper) = (%s, %s)"
                            .formatted(valueAtLower, valueAtUpper));
        }
        if (valueAtLower == 0d || valueAtUpper == 0d) {
            return;
        }
        if ((valueAtLower > 0d && valueAtUpper > 0d)
                || (valueAtLower < 0d && valueAtUpper < 0d)) {
            throw new IllegalArgumentException(
                    "Invalid edge values: (valueAtLower, valueAtUpper) = (%s, %s)"
                            .formatted(valueAtLower, valueAtUpper));
        }
    }

    /**
     * このクラスのコンストラクタで検証される条件のうち,
     * 関数値以外の検証を行う. <br>
     * テスト用にクラス外に公開されているが, プロダクトコードから直接読んではいけない.
     * 
     * @param lower 探索区間の下限, 有限でなければならない
     * @param upper 探索区間の上限, 有限であり, {@code lower} 以上でなければならない
     * @param targetIntervalWidth 目標となる解の区間幅, 0以上の有限値でなければならない
     * @throws IllegalArgumentException
     *             {@code lower}, {@code upper},
     *             {@code targetIntervalWidth} が不正な場合
     * @deprecated クラス外から直接呼んではいけない
     */
    @Deprecated
    static void validateSettingsHelper(double lower, double upper, double targetIntervalWidth) {
        if (!Double.isFinite(lower) || !Double.isFinite(upper) || !(lower <= upper)) {

            throw new IllegalArgumentException("Invalid interval");
        }

        if (!Double.isFinite(targetIntervalWidth) || !(targetIntervalWidth >= 0.0)) {
            throw new IllegalArgumentException("Invalid target interval width");
        }
    }
}
