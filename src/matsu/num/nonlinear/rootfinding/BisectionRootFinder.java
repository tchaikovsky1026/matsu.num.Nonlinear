/*
 * Copyright © 2026 Matsuura Y.
 * 
 * This software is released under the MIT License.
 * http://opensource.org/licenses/mit-license.php
 */

/*
 * 2026.12.7
 */
package matsu.num.nonlinear.rootfinding;

import static matsu.num.nonlinear.rootfinding.BracketingRootFinderHelper.*;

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

        // 二分法の実行
        double targetIntervalWidth = initial.targetIntervalWidth;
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
        while (currentUpper - currentLower > targetIntervalWidth
                && !isNarrowInterval(currentLower, currentUpper)) {

            double u_minus_l = currentUpper - currentLower;
            double mid = Double.isFinite(u_minus_l)
                    ? currentLower + 0.5 * u_minus_l
                    : 0.5 * (currentLower + currentUpper);
            assert isNonDecreasingX(currentLower, mid) && isNonDecreasingX(mid, currentUpper);

            double midValue = initial.function.applyAsDouble(mid);
            if (Double.isNaN(midValue)) {
                return Double.NaN;
            }

            if (isOppositeSigns(lowerValue, midValue)) {
                currentUpper = mid;
                upperValue = midValue;
            } else {
                currentLower = mid;
                lowerValue = midValue;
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
