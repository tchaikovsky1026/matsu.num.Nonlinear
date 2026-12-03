/*
 * Copyright © 2026 Matsuura Y.
 * 
 * This software is released under the MIT License.
 * http://opensource.org/licenses/mit-license.php
 */

/*
 * 2026.12.3
 */
package matsu.num.nonlinear.rootfinding;

/**
 * テスト用の {@link BracketingRootFinder} ヘルパ. <br>
 * パッケージプライベートなプロダクトコードをテストように公開する.
 * 
 * @author Matsuura Y.
 */
public final class BracketingRootFinderHelperForTesting {

    private BracketingRootFinderHelperForTesting() {
        // インスタンス化不可
        throw new AssertionError();
    }

    /**
     * {@link BracketingRootFinderHelper#isOppositeSigns(double, double)}
     * への転送.
     * 
     * <p>
     * {@link BracketingRootFinder} の文脈で,
     * 2個の関数値が異符号かどうかを判定する. <br>
     * 特に, 0 に関して厳しく判定する.
     * </p>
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
    public static boolean isOppositeSigns(double f1, double f2) {
        return BracketingRootFinderHelper.isOppositeSigns(f1, f2);
    }

    /**
     * {@link BracketingRootFinderHelper#isNonDecreasingX(double, double)}
     * への転送.
     * 
     * <p>
     * {@link BracketingRootFinder} の文脈で,
     * 有限な2個の x の値が広義昇順かどうかを判定する. <br>
     * 特に, 0 に関して, 0d と -0d を区別する.
     * </p>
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
    public static boolean isNonDecreasingX(double x1, double x2) {
        return BracketingRootFinderHelper.isNonDecreasingX(x1, x2);
    }

    /**
     * {@link BracketingRootFinderHelper#isStrictlyIncreasingX(double, double)}
     * への転送.
     * 
     * <p>
     * {@link BracketingRootFinder} の文脈で,
     * 有限な2個の x の値が狭義昇順かどうかを判定する. <br>
     * 特に, 0 に関して, 0d と -0d を区別する.
     * </p>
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
    public static boolean isStrictlyIncreasingX(double x1, double x2) {
        return BracketingRootFinderHelper.isStrictlyIncreasingX(x1, x2);
    }
}
