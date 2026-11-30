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

import static java.lang.Math.*;

import java.util.function.DoubleUnaryOperator;

/**
 * 二分法により実装された {@link BracketingRootFinder}.
 * 
 * <p>
 * このクラスのインスタンスは, {@link #instance()} メソッドにより得られる. .
 * </p>
 * 
 * @author Matsuura Y.
 */
public final class BisectionRootFinder implements BracketingRootFinder {

    /** このクラスの唯一のシングルトンインスタンス. */
    private static final BisectionRootFinder INSTANCE = new BisectionRootFinder();

    /**
     * このクラスのインスタンスを返す.
     * 
     * @return インスタンス
     */
    public static BisectionRootFinder instance() {
        return INSTANCE;
    }

    /** 非公開のコンストラクタ. */
    private BisectionRootFinder() {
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

        // 二分法の実行
        double lowerValue = initial.valueAtLower;
        double upperValue = initial.valueAtUpper;
        double currentLower = initial.lower;
        double currentUpper = initial.upper;
        if (lowerValue == 0d) {
            return currentLower;
        }
        if (upperValue == 0d) {
            return currentUpper;
        }

        int count = 0;
        while (currentUpper - currentLower > modifiedTargetWidth) {
            double mid = currentLower + (currentUpper - currentLower) * 0.5;
            double midValue = initial.function.applyAsDouble(mid);
            if (midValue == 0d) {
                return mid;
            }
            if (Double.isNaN(midValue)) {
                return Double.NaN;
            }
            if ((lowerValue < 0 && midValue < 0)
                    || (lowerValue > 0 && midValue > 0)) {
                currentLower = mid;
                lowerValue = midValue;
            } else {
                currentUpper = mid;
                upperValue = midValue;
            }

            // 無限ループの検出用
            if (count > 10000) {
                throw new AssertionError("(Bug) loop did not stop");
            }
            count++;
        }

        return currentLower;
    }
}
