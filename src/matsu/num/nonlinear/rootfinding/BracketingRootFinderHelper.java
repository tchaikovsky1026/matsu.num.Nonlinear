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
}
