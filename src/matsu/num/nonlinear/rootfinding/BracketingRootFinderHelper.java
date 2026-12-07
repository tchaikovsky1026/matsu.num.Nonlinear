/*
 * Copyright © 2026 Matsuura Y.
 * 
 * This software is released under the MIT License.
 * http://opensource.org/licenses/mit-license.php
 */

/*
 * 2026.12.5
 */
package matsu.num.nonlinear.rootfinding;

import static java.lang.Double.*;

/**
 * {@link BracketingRootFinder} の実装を補助するヘルパ.
 * 
 * @author Matsuura Y.
 */
final class BracketingRootFinderHelper {

    private BracketingRootFinderHelper() {
        // インスタンス化不可
        throw new AssertionError();
    }

    /**
     * {@link BracketingRootFinder} の文脈で,
     * 2個の関数値が異符号かどうかを判定する. <br>
     * 特に, 0 に関して厳しく判定する.
     * 
     * <p>
     * ここでの符号とは, 次の意味である. <br>
     * 符号が正とは, {@code +0d}, 正の数, 正の無限大である. <br>
     * 符号が負とは, {@code -0d}, 負の数, 負の無限大である. <br>
     * NaN はどちらにも属さない.
     * </p>
     * 
     * <p>
     * NaN を渡してはいけない. <br>
     * {@code assert} による不完全なチェックであるので, 呼び出し元が責任を持つこと.
     * </p>
     * 
     * @param f1 f1
     * @param f2 f2
     * @return 異符号なら true
     */
    static boolean isOppositeSigns(double f1, double f2) {
        assert !isNaN(f1) : "f1 = " + f1;
        assert !isNaN(f2) : "f2 = " + f2;

        boolean f1IsNegative = Double.compare(f1, -0d) <= 0;
        boolean f2IsNegative = Double.compare(f2, -0d) <= 0;

        return f1IsNegative ^ f2IsNegative;
    }

    /**
     * {@link BracketingRootFinder} の文脈で,
     * 有限な2個の x の値が広義昇順かどうかを判定する. <br>
     * 特に, 0 に関して, 0d と -0d を区別する.
     * 
     * <p>
     * NaN, inf を渡してはいけない. <br>
     * {@code assert} による不完全なチェックであるので, 呼び出し元が責任を持つこと.
     * </p>
     * 
     * @param x1 s1
     * @param x2 x2
     * @return 広義昇順なら true
     */
    static boolean isNonDecreasingX(double x1, double x2) {
        assert isFinite(x1) : "x1 = " + x1;
        assert isFinite(x2) : "x2 = " + x2;
        return Double.compare(x1, x2) <= 0;
    }

    /**
     * {@link BracketingRootFinder} の文脈で,
     * 有限な2個の x の値が狭義昇順かどうかを判定する. <br>
     * 特に, 0 に関して, 0d と -0d を区別する.
     * 
     * <p>
     * NaN, inf を渡してはいけない. <br>
     * {@code assert} による不完全なチェックであるので, 呼び出し元が責任を持つこと.
     * </p>
     * 
     * @param x1 s1
     * @param x2 x2
     * @return 狭義昇順なら true
     */
    static boolean isStrictlyIncreasingX(double x1, double x2) {
        assert isFinite(x1) : "x1 = " + x1;
        assert isFinite(x2) : "x2 = " + x2;
        return Double.compare(x1, x2) < 0;
    }

    /**
     * {@link BracketingRootFinder} の文脈で,
     * 与えた区間が十分に狭いかどうか (ブラケット法を終了してよいか) を判定する.
     * 
     * <p>
     * NaN, inf を渡してはいけない. <br>
     * {@code assert} による不完全なチェックであるので, 呼び出し元が責任を持つこと.
     * </p>
     * 
     * @param oneEdge 区間の片端
     * @param otherEdge 区間の片端
     * @return 十分に狭い区間なら true
     */
    static boolean isNarrowInterval(double oneEdge, double otherEdge) {
        assert isFinite(oneEdge) : "oneEdge = " + oneEdge;
        assert isFinite(otherEdge) : "otherEdge = " + otherEdge;

        return Math.abs(oneEdge - otherEdge) <= Double.MIN_NORMAL +
                4d * Math.ulp(
                        Math.max(Math.abs(oneEdge), Math.abs(otherEdge)));
    }
}
